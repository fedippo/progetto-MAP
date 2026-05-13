package server;

import data.Data;
import database.DatabaseConnectionException;
import database.EmptySetException;
import database.NoValueException;
import mining.ClusteringRadiusException;
import data.EmptyDatasetException;
import mining.QTMiner;
import java.io.*;
import java.net.Socket;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * La classe ServerOneClient gestisce la comunicazione con un singolo client connesso.
 * Estende Thread per gestire più client contemporaneamente.
 * Implementa tutti i comandi richiesti dal protocollo di comunicazione.
 * @see QTMiner
 * @see Data
 */
public class ServerOneClient extends Thread {

    /**
     * Socket per la comunicazione con il client.
     */
    private final Socket socket;

    /**
     * Stream di input per ricevere oggetti dal client.
     */
    private final ObjectInputStream in;

    /**
     * Stream di output per inviare oggetti al client.
     */
    private final ObjectOutputStream out;

    /**
     * Istanza di QTMiner per eseguire algoritmi di clustering.
     * Viene inizializzata quando viene eseguito il clustering o quando
     * viene caricato un ClusterSet da file.
     */
    private QTMiner kmeans;

    /**
     * Dataset caricato dal database.
     * Viene inizializzato quando il client carica una tabella.
     */
    private Data data;

    /**
     * Costruttore della classe ServerOneClient.
     * Inizializza gli stream di input/output e avvia il thread.
     *
     * @param s La socket per la comunicazione con il client.
     * @throws IOException Se si verifica un errore di I/O durante l'inizializzazione degli stream.
     */
    public ServerOneClient(Socket s) throws IOException {
        this.socket = s;

        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.in = new ObjectInputStream(socket.getInputStream());

        start();
    }

    /**
     * Metodo principale del thread che gestisce la comunicazione con il client.
     * Rimane in attesa di comandi dal client e li processa in un ciclo infinito.
     * In caso di errore di I/O o di classe non trovata, il thread termina
     * chiudendo gli stream e la socket.
     */
    @Override
    public void run() {
        try {
            while (true) {
                Object codeObject = in.readObject();
                if (!(codeObject instanceof Integer)) {continue;}

                int code = (Integer) codeObject;

                switch (code) {
                    case 0:
                        storeTableFromDb();
                        break;
                    case 1:
                        learningFromDbTable();
                        break;
                    case 2:
                        storeClusterInFile();
                        break;
                    case 3:
                        learningFromFile();
                        break;
                    case 4:
                        showListOfFile();
                        break;
                    default:
                        out.writeObject("KO: Comando sconosciuto");
                }
            }
        }catch (IOException | ClassNotFoundException e){
            System.err.println("Errore di comunicazione : " + e.getMessage());
        }finally {
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.err.println("Errore chiusura socket.");
            }
        }
    }

    /**
     * Gestisce il comando 0: carica un dataset dal database.
     * Il client invia il nome di una tabella, il server la carica e restituisce
     * una rappresentazione testuale del dataset.
     * @throws IOException Se si verifica un errore di I/O durante la comunicazione.
     * @throws ClassNotFoundException Se la classe dell'oggetto deserializzato non è presente nel classpath.
     * @see Data
     */
    private void storeTableFromDb() throws IOException, ClassNotFoundException{
        String tabName = (String) in.readObject();
        try {
            data = new Data(tabName);
            out.writeObject("OK");
            out.writeObject(data.toString());
        } catch ( NoValueException | DatabaseConnectionException | SQLException |
                  EmptySetException | EmptyDatasetException e) {
            out.writeObject("KO: " + e.getMessage());
        }
    }

    /**
     * Gestisce il comando 1: esegue il clustering sul dataset caricato.
     * Il client invia un valore di raggio, il server esegue l'algoritmo QT
     * e restituisce il numero di cluster e la loro rappresentazione.
     * @see QTMiner
     * @see QTMiner#compute(Data)
     * @throws IOException Se si verifica un errore di I/O durante la comunicazione.
     * @throws ClassNotFoundException Se il valore del raggio ricevuto non è un Double valido.
     */
    private void learningFromDbTable() throws IOException, ClassNotFoundException{
        double r = (Double) in.readObject();
        if (data == null) {
            out.writeObject("KO: Data not loaded");
            return;
        }
        try {
            this.kmeans = new QTMiner(r);
            int compute = kmeans.compute(data);
            String cluster = kmeans.getC().toString(data);

            out.writeObject("OK");
            out.writeObject(compute);
            out.writeObject(cluster);
        }catch (ClusteringRadiusException e){
            out.writeObject("KO: " + e.getMessage());
        }
    }

    /**
     * Gestisce il comando 2: salva i risultati del clustering su file.
     * Il client invia un nome file, il server salva lo stato del clustering
     * (oggetto ClusterSet) in formato serializzato nel file specificato.
     * @throws IOException Se si verifica un errore di I/O durante il salvataggio.
     * @throws ClassNotFoundException Se la classe dell'oggetto deserializzato non è presente nel classpath.
     * @see QTMiner#salva(String)
     */
    private void storeClusterInFile() throws IOException, ClassNotFoundException {
        String FileName = (String) in.readObject();
        if (kmeans == null) {
            out.writeObject("KO: Nessun clustering eseguito");
            return;
        }
        try {
            kmeans.salva(FileName);
            out.writeObject("OK");
        }catch (Exception e){
            out.writeObject("KO: " + e.getMessage());
        }
    }

    /**
     * Gestisce il comando 3: carica risultati di clustering da file.
     * Il client invia un nome file, il server carica il ClusterSet serializzato
     * dal file specificato e restituisce la rappresentazione sintetica dei cluster.
     * @throws IOException Se si verifica un errore di I/O durante il caricamento.
     * @throws ClassNotFoundException Se la classe dell'oggetto deserializzato non è presente nel classpath.
     * @see QTMiner#QTMiner(String)
     */
    private void learningFromFile() throws IOException, ClassNotFoundException {
        String FileName = (String) in.readObject();
        try {
            this.kmeans = new QTMiner(FileName);
            String cluster = kmeans.getC().toString();

            out.writeObject("OK");
            out.writeObject(cluster);
        }catch (Exception e){
            out.writeObject("KO: " + e.getMessage());
        }
    }

    /**
     * Gestisce il comando 4: mostra l'elenco dei file di clustering salvati.
     * Restituisce al client l'elenco di tutti i file presenti nella directory "saves/".
     * @throws IOException Se si verifica un errore di I/O durante l'accesso al filesystem.
     */
    private void showListOfFile() throws IOException{
        File folder = new File("saves");

        if (!folder.exists()) {
            folder.mkdirs();
        }
            String[] files = folder.list();
            if(files == null || files.length == 0){
                out.writeObject("KO: Non ci sono file di salvataggio sul server");
            }else {
                out.writeObject("OK");
                out.writeObject(Arrays.toString(files));
            }
    }
}
