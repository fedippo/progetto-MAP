/**
 * Eccezione lanciata dal client quando il server risponde con un messaggio di errore ('KO').
 * Estende Exception, rendendola una eccezione controllata (checked exception).
 */
public class ServerException extends Exception {

    /**
     * Costruttore che crea una ServerException con un messaggio di dettaglio.
     * @param message Il messaggio di dettaglio (String) per l'eccezione.
     */
    public ServerException(String message) {
        super(message);
    }

    /**
     * Costruttore di default. Crea una ServerException senza messaggio di dettaglio.
     */
    public ServerException(){}
}
