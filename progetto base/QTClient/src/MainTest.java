import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;

import keyboardinput.Keyboard;


/**
 * La classe MainTest rappresenta il Client dell'applicazione di Data Mining
 * basata sull'algoritmo QTMiner.
 * È responsabile della connessione con il server (MultiServer) tramite socket,
 * della gestione del menu delle operazioni e della gestione del protocollo
 * di comunicazione per lo scambio di oggetti serializzati.
 * @see Keyboard
 * @see ServerException
 */
public class MainTest {

    /**
     * Stream di output utilizzato per inviare oggetti (richieste, parametri) al server.
     */
    private ObjectOutputStream out;

    /**
     * Stream di input utilizzato per ricevere oggetti (risposte, risultati) dal server.
     */
    private ObjectInputStream in;

    /**
     * Costruttore della classe MainTest.
     * Inizializza la connessione con il server all'indirizzo IP e porta specificati
     * e configura gli stream ObjectOutputStream e ObjectInputStream per la comunicazione.
     *
     * @param ip   L'indirizzo IP del server a cui connettersi.
     * @param port La porta del server a cui connettersi.
     * @throws IOException Se si verifica un errore I/O durante la creazione del socket o degli stream.
     */
    public MainTest(String ip, int port) throws IOException {
        InetAddress addr = InetAddress.getByName(ip); //ip
        System.out.println("addr = " + addr);
        Socket socket = new Socket(addr, port); //Port
        System.out.println(socket);

        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    /**
     * Visualizza un menu all'utente e legge la scelta dell'operazione da eseguire.
     * Le opzioni sono: (1) Carica cluster da file o (2) Carica dati dal database.
     *
     * @return La scelta dell'utente (1 o 2).
     */
    private int menu() {
        int answer;

        do {
            System.out.println("(1) Carica cluster da file");
            System.out.println("(2) Carica dati da database");
            System.out.print("(1/2):");
            answer = Keyboard.readInt();
            if (answer < 1 || answer > 2) {System.out.println("Scelta non valida!");}
        }
        while (answer <= 0 || answer > 2);
        return answer;

    }
    
    /**
     * Implementa l'operazione di lettura di cluster precedentemente salvati su file.
     * Invia il codice operativo (3) e il nome del file al server.
     * Il client attende la ricezione della rappresentazione sintetica dei cluster sotto forma di stringa.
     *
     * @return La stringa contenente la rappresentazione sintetica dei centroidi dei cluster caricati dal file.
     * @throws SocketException Se si verifica un errore durante la comunicazione socket.
     * @throws ServerException Se il server risponde con un messaggio di errore ('KO').
     * @throws IOException Se si verifica un errore I/O.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non è trovata.
     */
    private String learningFromFile() throws SocketException, ServerException, IOException, ClassNotFoundException {
        out.writeObject(3);

        System.out.print("Nome file:");
        String FileName = Keyboard.readString();
        out.writeObject(FileName);

        String result = (String) in.readObject();
        if (result.equals("OK"))
            return (String) in.readObject();
        else throw new ServerException(result);

    }

    /**
     * Implementa l'operazione di caricamento di una tabella dal database nel server.
     * Invia il codice operativo (0) e il nome della tabella al server.
     * Il client attende una conferma ('OK') o un messaggio di errore.
     * In caso di risposta positiva, stampa a video la rappresentazione testuale del dataset ricevuto dal server.
     *
     * @throws SocketException Se si verifica un errore durante la comunicazione socket.
     * @throws ServerException Se il server risponde con un messaggio di errore ('KO').
     * @throws IOException Se si verifica un errore I/O.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non è trovata.
     */
    private void storeTableFromDb() throws SocketException, ServerException, IOException, ClassNotFoundException {
        out.writeObject(0);
        System.out.print("Nome tabella:");
        String tabName = Keyboard.readString();
        out.writeObject(tabName);
        String result = (String) in.readObject();
        if (!result.equals("OK")) {
            throw new ServerException(result);
        }
        System.out.print(in.readObject());
    }

    /**
     * Implementa l'operazione di esecuzione del clustering sui dati precedentemente caricati
     * dal database nel server. Invia il codice operativo (1) e il raggio R al server.
     * Attende come risposta l'OK, il numero di cluster trovati e il set di cluster finale.
     * Il raggio viene acquisito da tastiera e validato: deve essere un valore positivo (> 0).
     *
     * @return La stringa che rappresenta il set di cluster risultante.
     * @throws SocketException Se si verifica un errore durante la comunicazione socket.
     * @throws ServerException Se il server risponde con un messaggio di errore ('KO').
     * @throws IOException Se si verifica un errore I/O.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non è trovata.
     */
    private String learningFromDbTable() throws SocketException, ServerException, IOException, ClassNotFoundException {
        out.writeObject(1);
        double r;
        do {
            System.out.print("Raggio:");
            r = Keyboard.readDouble();
            if(r<=0) System.out.println("Raggio non valido (deve essere > 0)");
        } while (r <= 0 || Double.isNaN(r));
        out.writeObject(r);
        String result = (String) in.readObject();
        if (result.equals("OK")) {
            System.out.println("Numero di cluster: " + in.readObject());
            return (String) in.readObject();
        } else throw new ServerException(result);


    }

    /**
     * Implementa l'operazione di salvataggio dell'ultimo set di cluster calcolato in un file
     * sul lato server. Chiede all'utente conferma per il salvataggio e, in caso affermativo,
     * acquisisce il nome del file e invia il codice operativo (2) e il nome del file al server.
     *
     * @throws SocketException Se si verifica un errore durante la comunicazione socket.
     * @throws ServerException Se il server risponde con un messaggio di errore ('KO').
     * @throws IOException Se si verifica un errore I/O.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non è trovata.
     */
    private void storeClusterInFile() throws SocketException, ServerException, IOException, ClassNotFoundException {

        char answer;
        do {
            System.out.println("Vuoi salvare i cluster su file? (y/n)");
            answer = Keyboard.readChar();
            if (answer == 'n') return;
        }while (answer != 'y');
        out.writeObject(2);

        System.out.print("Nome file:");
        out.writeObject(Keyboard.readString());

        String result = (String) in.readObject();
        if (!result.equals("OK"))
            throw new ServerException(result);
        System.out.println("Cluster salvati con successo!");

    }

    /**
     * Metodo principale (entry point) dell'applicazione client.
     * Gestisce gli argomenti della riga di comando (IP e Porta), inizializza la connessione
     * e gestisce il ciclo principale delle operazioni del menu, comprese le relative eccezioni.
     *
     * @param args Argomenti della riga di comando: args[0] è l'IP del server, args[1] è la Porta.
     */
    public static void main(String[] args) {
        String ip = args[0];
        int port = Integer.parseInt(args[1]);
        MainTest main = null;
        try {
            main = new MainTest(ip, port);
        } catch (IOException e) {
            System.err.println("Impossibile connettersi al server " + ip + ":" + port);
            System.out.println(e);
            return;
        }


        do {
            int menuAnswer = main.menu();
            switch (menuAnswer) {

                case 1:
                    try {
                        String kmeans = main.learningFromFile();
                        System.out.println(kmeans);
                    } catch (SocketException e) {
                        System.out.println(e);
                        return;
                    } catch (FileNotFoundException e) {
                        System.out.println(e);
                        return;
                    } catch (IOException e) {
                        System.out.println(e);
                        return;
                    } catch (ClassNotFoundException e) {
                        System.out.println(e);
                        return;
                    } catch (ServerException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 2: // learning from db
                    while (true) {
                        try {
                            main.storeTableFromDb();
                            break; //esce fuori dal while
                        } catch (SocketException e) {
                            System.out.println(e);
                            return;
                        } catch (FileNotFoundException e) {
                            System.out.println(e);
                            return;
                        } catch (IOException e) {
                            System.out.println(e);
                            return;
                        } catch (ClassNotFoundException e) {
                            System.out.println(e);
                            return;
                        } catch (ServerException e) {
                            System.out.println(e.getMessage());
                        }
                    } //end while [viene fuori dal while con un db (in alternativa il programma termina)

                    char answer = 'y';//itera per learning al variare di k
                    do {
                        try {
                            String clusterSet = main.learningFromDbTable();
                            System.out.println(clusterSet);

                            main.storeClusterInFile();

                        } catch (SocketException e) {
                            System.out.println(e);
                            return;
                        } catch (FileNotFoundException e) {
                            System.out.println(e);
                            return;
                        } catch (ClassNotFoundException e) {
                            System.out.println(e);
                            return;
                        } catch (IOException e) {
                            System.out.println(e);
                            return;
                        } catch (ServerException e) {
                            System.out.println(e.getMessage());
                        }
                        do {
                            System.out.print("Vuoi ripetere?(y/n)");
                            answer = Keyboard.readChar();
                        }while (answer != 'y' && answer != 'n');
                    } while (Character.toLowerCase(answer) == 'y');
                    break; //fine case 2
                default:
                    System.out.println("scelta non valida!");
            }
            char choice = ' ';
            do {
                System.out.print("vuoi scegliere una nuova opzione dal menu?(y/n)");
                choice = Keyboard.readChar();
                if (choice == 'n')
                    return;
            }while(choice != 'y');
        }while (true);
    }
}



