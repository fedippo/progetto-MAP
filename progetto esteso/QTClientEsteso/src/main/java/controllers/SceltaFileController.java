package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import Cluster.ClusterData;
import connection.Connector;
import utility.*;

/**
 * Controller per la schermata di selezione e visualizzazione di cluster da file.
 * Gestisce il caricamento della lista dei file disponibili dal server, la selezione
 * di un file e la visualizzazione dei cluster in esso contenuti in formato card.
 * @see ChoiceBox
 */
public class SceltaFileController {

    /**
     * ChoiceBox per la selezione del file da caricare.
     */
    @FXML private ChoiceBox<String> fileChoiceBox;

    /**
     * Contenitore VBox per la visualizzazione dei cluster.
     */
    @FXML private VBox clusterContainer;

    /**
     * pulsante per tornare al menu principale
     */
    @FXML private Button buttonTornaMenu;

    /**
     * Istanza del Connector per la comunicazione con il server.
     */
    private final Connector client = Connector.getInstance();

    /**
     * Metodo di inizializzazione chiamato automaticamente da JavaFX.
     * Recupera la lista dei file disponibili dal server e imposta un listener
     * per il caricamento automatico dei cluster quando viene selezionato un file.
     */
    @FXML
    private void initialize() {

        fileChoiceBox.setPrefWidth(250);
        fileChoiceBox.setMaxWidth(250);

        fileChoiceBox.setOnMouseClicked(e -> {fileChoiceBox.requestFocus();});

        ButtonColor.configuraHover(buttonTornaMenu, "#9E9E9E", "#757575", 5, 150, 35);
        clusterContainer.setSpacing(15);
        clusterContainer.setPadding(new Insets(10));

        try {
            String nomiFile = client.showListOfFile();
            if (nomiFile != null && !nomiFile.isEmpty()) {
                String pulita = nomiFile.replace("[", "").replace("]", "");
                String[] elementi = pulita.split(",\\s*");
                fileChoiceBox.getItems().clear();
                fileChoiceBox.getItems().addAll(elementi);
            }
        } catch (Exception e) {
            ShowAlert.show("Errore", "Inizializzazione fallita", "Impossibile recuperare la lista dei file.", Alert.AlertType.ERROR);
        }

        fileChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) loadCluster(newVal);
        });
    }

    /**
     * Carica automaticamente i cluster dal file selezionato.
     * Richiede al server i dati del file selezionato, parsa la risposta
     * e visualizza i cluster.
     * @param fileSelezionato il nome del file selezionato nella ChoiceBox
     */
    private void loadCluster(String fileSelezionato) {
        clusterContainer.getChildren().clear();
        try {
            String clusterString = client.learningFromFile(fileSelezionato);
            if (clusterString != null && !clusterString.isEmpty()) {
                ObservableList<ClusterData> results = parseSimpleCentroidString(clusterString);
                displayResults(results);
            }
        } catch (Exception e) {
            ShowAlert.show("Errore", "Caricamento fallito", "Errore nel file: " + fileSelezionato, Alert.AlertType.ERROR);
        }
    }

    /**
     * Visualizza i centroidi seguendo lo stile "Card" del ClusterController.
     * @param results la lista di cluster da visualizzare
     */
    private void displayResults(ObservableList<ClusterData> results) {
        clusterContainer.getChildren().clear();

        if (results.isEmpty()) {
            clusterContainer.getChildren().add(new Label("Nessun dato trovato nel file."));
            return;
        }

        for (ClusterData data : results) {
            VBox card = new VBox(10);
            card.setStyle("-fx-background-color: white; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #dee2e6; " +
                    "-fx-border-radius: 10; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 10, 0, 0, 4);");
            card.setPadding(new Insets(15));

            HBox header = new HBox();
            header.setAlignment(Pos.CENTER_LEFT);

            Label idLabel = new Label("CLUSTER #" + data.getClusterNumber());
            idLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1976D2; -fx-font-size: 14px;");

            header.getChildren().add(idLabel);

            VBox content = new VBox(5);
            Label labelInfo = new Label("Centroide:");
            labelInfo.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

            Label centroidValue = new Label("(" + data.getCentroid() + ")");
            centroidValue.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
            centroidValue.setWrapText(true);

            content.getChildren().addAll(labelInfo, centroidValue);
            card.getChildren().addAll(header, new Separator(), content);

            clusterContainer.getChildren().add(card);
        }
    }

    /**
     * Parsa una stringa contenente solo centroidi.
     * Utilizza un'espressione regolare per estrarre il numero del cluster
     * e i valori del centroide dal formato "numero:Centroid=(valori)".
     * @param clusterString la stringa contenente i centroidi
     * @return una lista osservabile di oggetti ClusterData
     * @see Pattern
     * @see Matcher
     */
    private ObservableList<ClusterData> parseSimpleCentroidString(String clusterString) {
        ObservableList<ClusterData> clusters = FXCollections.observableArrayList();
        Pattern pattern = Pattern.compile("(\\d+):Centroid=\\((.*)\\)");
        String[] lines = clusterString.split("\n");

        for (String line : lines) {
            Matcher matcher = pattern.matcher(line.trim());
            if (matcher.find()) {
                clusters.add(new ClusterData(
                        Integer.parseInt(matcher.group(1)),
                        matcher.group(2).trim(),
                        0.0,
                        FXCollections.observableArrayList()
                ));
            }
        }
        return clusters;
    }

    /**
     * Reindirizza alla schermata principale del menu.
     * @param event l'evento del click sul bottone "Torna al Menu"
     */
    @FXML
    private void handleTornaMenu(ActionEvent event) {
        ChangeScene.change(event, "/menu.fxml");
    }
}