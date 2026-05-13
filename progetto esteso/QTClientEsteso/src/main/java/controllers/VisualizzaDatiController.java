package controllers;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import connection.*;
import utility.*;

/**
 * Controller per la schermata di visualizzazione dei dati dal database.
 * Gestisce il caricamento di tabelle dal database server e la loro visualizzazione
 * in una TableView. Fornisce inoltre la funzionalità di passaggio alla schermata
 * di clustering.
 * @see TableView
 */
public class VisualizzaDatiController {

    /** Campo di testo per l'inserimento del nome della tabella SQL da interrogare. */
    @FXML private TextField tableNameField;

    /** Tabella per la visualizzazione dinamica dei record estratti. */
    @FXML private TableView<ObservableList<String>> dataTable;

    /** Pulsante per avviare il caricamento della tabella. */
    @FXML private Button ButtonCarica;

    /** Pulsante per passare alla fase di clustering. */
    @FXML private Button ButtonCluster;

    /** Pulsante per ritornare al menu principale. */
    @FXML private Button ButtonIndietro;

    /** Istanza del connettore per la comunicazione socket con il server. */
    private final Connector client = Connector.getInstance();

    /** Stato interno che conferma l'avvenuto caricamento dei dati. */
    private boolean loaded = false;

    /**
     * Inizializza il controller configurando gli effetti visivi dei pulsanti.
     * Viene invocato automaticamente dal caricamento del file FXML.
     */
    @FXML
    private void initialize() {
        ButtonColor.configuraHover(ButtonCarica, "#1976D2", "#1565C0", 3, 80, 30);
        ButtonColor.configuraHover(ButtonCluster, "#4CAF50", "#388E3C", 5, 120, 35);
        ButtonColor.configuraHover(ButtonIndietro, "#9E9E9E", "#757575", 5, 150, 35);
    }

    /**
     * Gestisce il click sul bottone "Carica" per caricare i dati da una tabella.
     * Recupera il nome della tabella dal campo di testo, richiede i dati al server
     * e popola la TableView con i risultati.
     * @param event l'evento del click sul bottone
     */
    @FXML
    private void handleLoadTable(ActionEvent event) {
        String tableName = tableNameField.getText().trim();

        if (tableName.isEmpty()) {
            ShowAlert.show("Errore", "Nome Tabella Mancante", "Inserisci il nome della tabella del database da caricare.", Alert.AlertType.WARNING);
            return;
        }

        try {
            String csvData = client.storeTableFromDb(tableName);
            populateTableView(csvData);

            loaded = true;
            ShowAlert.show("Successo", "Dati Caricati", "I dati dalla tabella '" + tableName + "' sono stati caricati con successo.", Alert.AlertType.INFORMATION);

        } catch (ServerException e) {
            ShowAlert.show("Errore Server", "Caricamento Fallito", "Il server ha restituito un errore: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            ShowAlert.show("Errore di Comunicazione", "Fallimento I/O", "Impossibile comunicare con il server: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Popola la TableView con i dati in formato CSV.
     * Esegue il parsing sulla stringa CSV, crea colonne dinamiche in base agli header e
     * aggiunge le righe di dati. Gestisce automaticamente il dimensionamento
     * delle colonne.
     * @param csvString i dati in formato CSV ricevuti dal server
     * @see TableColumn
     */
    private void populateTableView(String csvString) {
        if (csvString == null || csvString.trim().isEmpty()) {
            dataTable.getItems().clear();
            dataTable.getColumns().clear();
            ShowAlert.show("Informazione", "Nessun dato",
                    "La tabella è vuota o non contiene dati.", Alert.AlertType.INFORMATION);
            return;
        }

        dataTable.getColumns().clear();
        dataTable.getItems().clear();

        String[] lines = csvString.split("\n");

        if (lines.length < 2) {
            ShowAlert.show("Informazione", "Dati insufficienti",
                    "La tabella contiene solo l'header o è vuota.", Alert.AlertType.INFORMATION);
            return;
        }

        //Estrazione degli Header
        String[] headers = lines[0].split(",");

        //Creazione dinamica delle Colonne
        for (int i = 0; i < headers.length; i++) {
            final int colIndex = i;
            TableColumn<ObservableList<String>, String> column = new TableColumn<>(headers[i]);

            column.setCellValueFactory(cellData -> {
                ObservableList<String> row = cellData.getValue();
                if (colIndex < row.size()) {
                    return new ReadOnlyStringWrapper(row.get(colIndex));
                }
                return new ReadOnlyStringWrapper("");
            });

            column.setResizable(true);

            column.setMinWidth(100);

            dataTable.getColumns().add(column);
        }

        //Inserimento dei Dati
        ObservableList<ObservableList<String>> allData = FXCollections.observableArrayList();

        for (int i = 1; i < lines.length; i++) {
            String lineWithoutIndex = lines[i].replaceFirst("^\\d+:", "");
            String[] values = lineWithoutIndex.split(",");
            ObservableList<String> row = FXCollections.observableArrayList(values);
            allData.add(row);
        }

        dataTable.setItems(allData);
    }

    /**
     * Gestisce il click sul bottone "Clusterizza".
     * Verifica che i dati siano stati caricati, poi reindirizza alla schermata
     * di clustering.
     * @param event l'evento del click sul bottone
     */
    @FXML
    private void handleClusterizza(ActionEvent event) {
        if(!loaded){
            ShowAlert.show("Errore dati", "Dati non caricati", "Devi prima caricare un database.", Alert.AlertType.ERROR);
            return;
        }
        ChangeScene.change(event, "/cluster.fxml");
    }

    /**
     * Gestisce il click sul bottone "Torna indietro".
     * Reindirizza alla schermata principale del menu.
     * @param event l'evento del click sul bottone
     */
    @FXML
    private void handleTornaIndietro(ActionEvent event) {
        ChangeScene.change(event, "/menu.fxml");
    }
}