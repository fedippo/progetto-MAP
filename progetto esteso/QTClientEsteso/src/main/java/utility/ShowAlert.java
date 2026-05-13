package utility;

import javafx.scene.control.Alert;

/**
 * Classe per la creazione e visualizzazione di alert all'utente.
 * Fornisce un'interfaccia semplificata per mostrare messaggi di vario tipo
 * (errore, informazione, avviso) all'utente.
 * @see Alert
 */
public class ShowAlert {

    /**
     * Costruttore privato per impedire l'istanziazione della classe.
     * Questa è una classe di utilità con soli metodi statici.
     */
    private ShowAlert() {}

    /**
     * Crea e mostra immediatamente un alert.
     * Il metodo è bloccante e attende la chiusura dell'alert da parte dell'utente.
     * @param title il titolo della finestra di alert
     * @param header l'intestazione del messaggio
     * @param content il contenuto principale del messaggio
     * @param type il tipo di alert (ERROR, WARNING, INFORMATION, ecc.)
     * @see Alert.AlertType
     */
    public static void show(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}