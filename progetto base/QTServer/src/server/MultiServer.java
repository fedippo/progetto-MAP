package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * La classe MultiServer implementa un server multithread che accetta connessioni da più client.
 * Ogni client viene gestito da un'istanza di ServerOneClient in un thread separato.
 * @see ServerOneClient
 */
public class MultiServer {

    /**
     * Porta sulla quale il server rimane in ascolto per le connessioni in entrata.
     */
    private final int PORT;

    /**
     * Metodo main che avvia il server sulla porta specificata.
     * Questo metodo è il punto di ingresso dell'applicazione server.
     *
     * @param args Argomenti da riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        new MultiServer(8080);
    }

    /**
     * Costruttore della classe MultiServer.
     * Inizializza la porta e avvia l'esecuzione del server.
     *
     * @param port La porta su cui il server rimarrà in ascolto
     */
    public MultiServer(int port){
        this.PORT = port;
        run();
    }

    /**
     * Metodo principale che implementa la logica del server multithread.
     * Crea un ServerSocket, si mette in attesa di connessioni e per ogni nuova connessione
     * crea un thread ServerOneClient dedicato.
     */
    private void run() {
        ServerSocket serverSocket = null;
        try {
            // Istanzia la ServerSocket in attesa sulla porta
            serverSocket = new ServerSocket(PORT);
            System.out.println("Server avviato sulla porta " + PORT);

            while (true) {
                // Pone in attesa di richieste di connessione
                Socket socket = serverSocket.accept();
                System.out.println("Nuovo client connesso: " + socket.getInetAddress());

                try {
                    // Ad ogni nuova richiesta istanzia ServerOneClient
                    new ServerOneClient(socket);
                } catch (IOException e) {
                    System.err.println("Errore nell'inizializzazione del client: " + e.getMessage());
                    socket.close(); // Chiude la socket se il thread non può partire
                }
            }
        } catch (IOException e) {
            System.err.println("Errore nel server: " + e.getMessage());
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (IOException e) {
                System.err.println("Errore nella chiusura del server: " + e.getMessage());
            }
        }
    }

}
