package connection;

/**
 * Eccezione personalizzata per errori provenienti dal server.
 * Viene lanciata quando il server restituisce una risposta diversa da "OK"
 * durante le operazioni di comunicazione.
 * @see Exception
 */
public class ServerException extends Exception {

    /**
     * Crea una nuova ServerException con un messaggio specifico.
     * @param message il messaggio di errore ricevuto dal server
     */
    public ServerException(String message) {
        super(message);
    }

    /**
     * Crea una nuova ServerException senza messaggio.
     */
    public ServerException(){}
}
