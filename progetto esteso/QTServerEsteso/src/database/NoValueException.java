package database;

/**
 * Eccezione specifica lanciata da una classe di accesso al database
 * quando una query SQL di aggregazione restituisce NULL
 * perchè non ci sono valori su cui aggregare
 * Estende Exception, rendendola una eccezione controllata (checked exception).
 */
public class NoValueException extends Exception {

    /**
     * Costruttore che crea una NoValueException con un messaggio di dettaglio.
     * @param message Il messaggio di dettaglio (String) per l'eccezione.
     */
    public NoValueException(String message) {
        super(message);
    }

    /**
     * Costruttore di default. Crea una NoValueException senza messaggio di dettaglio.
     */
    public NoValueException(){}
}
