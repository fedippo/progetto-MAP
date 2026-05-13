package connection;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Gestore della connessione client-server per l'applicazione QT Miner.
 * Implementa il pattern Singleton per garantire una singola istanza di connessione
 * nell'applicazione. Gestisce tutte le comunicazioni con il server tramite socket TCP
 * e protocollo basato su oggetti serializzati.
 * @see Socket
 * @see ObjectOutputStream
 * @see ObjectInputStream
 */
public class Connector {

    /**
     * Istanza singleton del connector
     */
    private static Connector instance = null;

    /**
     * Stream di output per l'invio di oggetti al server.
     */
    private ObjectOutputStream out;

    /**
     * Stream di input per la ricezione di oggetti dal server.
     */
    private ObjectInputStream in;

    /**
     * Socket TCP per la comunicazione con il server.
     */
    private Socket socket;

    /**
     * Restituisce l'unica istanza del Connector.
     *
     * @return l'istanza singleton di Connector
     */
    public static Connector getInstance() {
        return instance;
    }

    /**
     * Inizializza la connessione con il server.
     *
     * @param ip l'indirizzo IP del server
     * @param port la porta del server
     * @throws IOException se si verifica un errore di I/O durante la connessione
     */
    public static void initConnection(String ip, int port) throws IOException {
        if (instance == null) {
            instance = new Connector(ip, port);
        }
    }

    /**
     * Costruttore privato per il pattern Singleton.
     *
     * @param ip l'indirizzo IP del server
     * @param port la porta del server
     * @throws IOException se si verifica un errore di I/O durante la connessione
     */
    private Connector(String ip, int port) throws IOException {
        InetAddress address = InetAddress.getByName(ip);
        socket = new Socket(address, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    /**
     * Richiede al server la lista dei file di cluster disponibili.
     *
     * @return una stringa contenente la lista dei file separati da virgola
     * @throws IOException se si verifica un errore di I/O
     * @throws ClassNotFoundException se la classe dell'oggetto ricevuto non è trovata
     * @throws ServerException se il server restituisce un errore
     */
    public String showListOfFile() throws IOException, ClassNotFoundException, ServerException {
        out.writeObject(4);
        String result = (String) in.readObject();
        if(result.equals("OK")) {
            String ListFile = (String) in.readObject();
            return ListFile;
        }else throw new ServerException(result);
    }

    /**
     * Carica i cluster da un file salvato sul server.
     *
     * @param FileName il nome del file da caricare
     * @return una stringa contenente i dati dei cluster
     * @throws ServerException se il server restituisce un errore
     * @throws IOException se si verifica un errore di I/O
     * @throws ClassNotFoundException se la classe dell'oggetto ricevuto non è trovata
     */
    public String learningFromFile(String FileName) throws ServerException, IOException, ClassNotFoundException {
        out.writeObject(3);
        out.writeObject(FileName);

        String result = (String) in.readObject();
        if (result.equals("OK"))
            return (String) in.readObject();
        else throw new ServerException(result);
    }

    /**
     * Carica i dati da una tabella del database sul server.
     *
     * @param tabName il nome della tabella del database
     * @return una stringa in formato CSV contenente i dati della tabella
     * @throws ServerException se il server restituisce un errore
     * @throws IOException se si verifica un errore di I/O
     * @throws ClassNotFoundException se la classe dell'oggetto ricevuto non è trovata
     */
    public String storeTableFromDb(String tabName) throws ServerException, IOException, ClassNotFoundException {
        out.writeObject(0);
        out.writeObject(tabName);
        String result = (String) in.readObject();
        if (!result.equals("OK"))
            throw new ServerException(result);
        String data = (String) in.readObject();
        return data;
    }

    /**
     * Riceve i dati clusterizzati dopo aver inviato il raggio al server.
     *
     * @param radius il raggio da utilizzare per l'algoritmo di clustering
     * @return una stringa formattata contenente i risultati del clustering
     * @throws ServerException se il server restituisce un errore
     * @throws IOException se si verifica un errore di I/O
     * @throws ClassNotFoundException se la classe dell'oggetto ricevuto non è trovata
     */
    public String learningFromDbTable(double radius) throws ServerException, IOException, ClassNotFoundException {
        out.writeObject(1);
        String cluster;
        out.writeObject(radius);
        String result = (String) in.readObject();

        if (result.equals("OK")) {
            cluster = "Numero di Cluster:" + in.readObject() + "\n";
            cluster += (String) in.readObject();
            return cluster;

        } else throw new ServerException(result);
    }

    /**
     * Salva i risultati del clustering su file sul server.
     *
     * @param fileName il nome del file su cui salvare i cluster
     * @throws ServerException se il server restituisce un errore
     * @throws IOException se si verifica un errore di I/O
     * @throws ClassNotFoundException se la classe dell'oggetto ricevuto non è trovata
     */
    public void storeClusterInFile(String fileName) throws ServerException, IOException, ClassNotFoundException {
        out.writeObject(2);
        out.writeObject(fileName);

        String result = (String) in.readObject();
        if (!result.equals("OK"))
            throw new ServerException(result);
    }
    /**
     * Chiude la connessione con il server.
     * Chiude in modo sicuro tutti gli stream e il socket.
     */
    public void close() {
        try { if (in != null) in.close(); } catch (IOException ignored) {}
        try { if (out != null) out.close(); } catch (IOException ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }
}

