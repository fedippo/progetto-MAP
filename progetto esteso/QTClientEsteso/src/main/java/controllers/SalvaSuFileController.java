package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import connection.Connector;
import utility.*;

/**
 * Controller per la finestra modale di salvataggio dei cluster su file.
 * Questa classe gestisce l'interfaccia utente che permette all'utente di specificare
 * un nome file e inviare al server la richiesta di serializzazione dei cluster
 * calcolati nell'ultima sessione.
 */
public class SalvaSuFileController {

    /**
     * Campo di testo dove l'utente inserisce il nome del file (senza estensione).
     */
    @FXML private TextField fileNameField;

    /**
     * Pulsante per confermare l'operazione di salvataggio.
     */
    @FXML private Button ButtonSalva;

    /**
     * Pulsante per chiudere la finestra modale e annullare l'operazione.
     */
    @FXML private Button ButtonAnnulla;

    /**
     * Istanza del Connector per la comunicazione con il server.
     */
    private final Connector client = Connector.getInstance();

    /**
     * Inizializza il controller impostando gli effetti grafici sui pulsanti.
     * Utilizza {@link ButtonColor} per configurare i colori e le dimensioni
     * dei bottoni "Salva" e "Annulla" al passaggio del mouse.
     */
    @FXML
    private void initialize() {
        ButtonColor.configuraHover(ButtonSalva, "#4CAF50", "#388E3C", 5, 120, 35);
        ButtonColor.configuraHover(ButtonAnnulla, "#9E9E9E", "#757575", 5, 150, 35);
    }

    /**
     * Gestisce l'azione di salvataggio dei dati.
     * Legge il nome del file dal campo di testo, effettua una validazione di base
     * (verifica che non sia vuoto) e richiama il metodo del server per la
     * persistenza dei dati. In caso di successo o errore, mostra un {@link ShowAlert}.
     * Al termine dell'operazione, la finestra viene chiusa.
     * @param event L'evento generato dal click sul pulsante Salva.
     */
    @FXML
    private void handleSalva(ActionEvent event){
        String fileName = fileNameField.getText().trim();

        if (fileName.isEmpty()) {
            ShowAlert.show("Errore", "Campo vuoto", "Inserisci un nome file.", Alert.AlertType.WARNING);
            return;
        }

        try{
            client.storeClusterInFile(fileName);
            ShowAlert.show("Successo", "File Salvato",
                    "I cluster sono stati salvati correttamente sul server nel file " + fileName,
                    Alert.AlertType.INFORMATION);

        }catch (Exception e){
            ShowAlert.show("Errore", "Errore nel salvataggio", e.getMessage(), Alert.AlertType.ERROR);
        }
        handleAnnulla(event);
    }

    /**
     * Gestisce la chiusura della finestra modale.
     * Recupera lo Stage corrente tramite la sorgente dell'evento e lo chiude.
     * @param event L'evento generato dal click sul pulsante Annulla.
     */
    @FXML
    private void handleAnnulla(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}