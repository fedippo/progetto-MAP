package controllers;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import Cluster.*;
import connection.*;
import utility.*;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller per la schermata di clustering.
 * Gestisce l'esecuzione dell'algoritmo di clustering, la visualizzazione dei risultati
 * in formato "card" stilizzato e la navigazione alle altre schermate.
 * @see ClusterData
 * @see ClusterExample
 */
public class ClusterController {

    /**
     * Campo di testo per l'inserimento del raggio di clustering.
     */
    @FXML private TextField radiusField;

    /**
     * Contenitore VBox per la visualizzazione dei cluster.
     */
    @FXML private VBox clusterContainer;

    /**
     * Pulsante per eseguire il cluster dei dati utilizzando il raggio inserito nel textfield
     */
    @FXML private Button ButtonEsegui;

    /**
     * Pulsante per aprire la finestra popup per salvare i cluster su un file sul server
     */
    @FXML private Button ButtonSalva;

    /**
     * Pulsante per tornare alla finestra del database in cui visualizzare i dati
     */
    @FXML private Button ButtonTorna;

    /**
     * Istanza del Connector per la comunicazione con il server.
     */
    private final Connector client = Connector.getInstance();

    private static final Pattern C_PATTERN = Pattern.compile("(\\d+):Centroid=\\((.*)\\)");
    private static final Pattern E_PATTERN = Pattern.compile("\\[(.*)\\] dist=(\\d+\\.?\\d*)");
    private static final Pattern A_PATTERN = Pattern.compile("AvgDistance=(\\d+\\.?\\d*)");

    /**
     * Inzializza la finestra impostando i colori dei pulsanti e il funzionamento delle animazioni dei pulsanti
     */
    @FXML
    private void initialize() {
        // Hover Blu (Esegui)
        ButtonColor.configuraHover(ButtonEsegui, "#1976D2", "#1565C0", 3, 120, 30);
        // Hover Verde (Salva)
        ButtonColor.configuraHover(ButtonSalva, "#4CAF50", "#388E3C", 5, 120, 35);
        // Hover Grigio (Torna indietro)
        ButtonColor.configuraHover(ButtonTorna, "#9E9E9E", "#757575", 5, 150, 35);
    }

    /**
     * Esegue l'algoritmo di clustering con il raggio specificato.
     * Recupera il raggio dal campo di testo, invia la richiesta al server,
     * parsa la risposta e visualizza i cluster in formato card stilizzato.
     * @param event l'evento del click sul bottone "Esegui Clustering"
     */
    @FXML
    private void clustering(ActionEvent event) {
        clusterContainer.getChildren().clear();
        clusterContainer.setSpacing(20);

        try {
            double radius = Double.parseDouble(radiusField.getText());
            if (radius <= 0) throw new IllegalArgumentException("Il raggio deve essere > 0");

            String response = client.learningFromDbTable(radius);
            ObservableList<ClusterData> results = parseClusterString(response);

            if (results.isEmpty()) {
                clusterContainer.getChildren().add(new Label("Nessun cluster trovato."));
                return;
            }

            for (ClusterData data : results) {
                clusterContainer.getChildren().add(createStyledClusterCard(data));
            }
        } catch (NumberFormatException e) {
            ShowAlert.show("Errore", "Raggio non valido", "Inserisci un numero valido.", Alert.AlertType.ERROR);
        } catch (IllegalArgumentException e) {
            ShowAlert.show("Errore", "Raggio non valido", e.getMessage(), Alert.AlertType.ERROR);
        } catch (ServerException e) {
            ShowAlert.show("Errore Server", "Attenzione", e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            ShowAlert.show("Errore", "Errore di comunicazione", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Crea una card stilizzata per visualizzare un cluster.
     * Genera un componente VBox con stile CSS che include:
     * <ul>
     *   <li>Intestazione con numero cluster e centroide</li>
     *   <li>Tabella degli esempi con distanze</li>
     *   <li>Footer con distanza media</li>
     * </ul>
     * @param cluster i dati del cluster da visualizzare
     * @return un VBox stilizzato che rappresenta il cluster
     * @see ClusterData
     * @see TableView
     */
    private VBox createStyledClusterCard(ClusterData cluster) {
        //Contenitore principale della "Card"
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 10; " +
                "-fx-border-color: #dee2e6; " +
                "-fx-border-radius: 10; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        card.setPadding(new Insets(15));

        //Intestazione: Titolo e Centroide
        Label titleLabel = new Label("CLUSTER #" + cluster.getClusterNumber());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1976D2; -fx-font-size: 16px;");

        Label centroidLabel = new Label("Centroide: (" + cluster.getCentroid() + ")");
        centroidLabel.setStyle("-fx-text-fill: #6c757d; -fx-font-style: italic;");

        //Tabella Esempi
        TableView<ClusterExample> table = new TableView<>(cluster.getExamples());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        int rowCount = cluster.getExamples().size();
        double fixedHeight = (rowCount * 25) + 28;
        table.setPrefHeight(fixedHeight);
        table.setMinHeight(fixedHeight);
        table.setMaxHeight(fixedHeight);

        TableColumn<ClusterExample, String> dataCol = new TableColumn<>("Esempio");
        dataCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getExampleString()));

        TableColumn<ClusterExample, Number> distCol = new TableColumn<>("Distanza");
        distCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getDistance()));
        distCol.setPrefWidth(100);
        distCol.setMaxWidth(120);

        table.getColumns().addAll(dataCol, distCol);

        //Distanza Media
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_RIGHT);
        Label avgLabel = new Label("Distanza Media: " + cluster.getAvgDistance());
        avgLabel.setStyle("-fx-background-color: #E3F2FD; -fx-text-fill: #1565C0; " +
                "-fx-padding: 5 10; -fx-background-radius: 5; -fx-font-weight: bold;");
        footer.getChildren().add(avgLabel);

        card.getChildren().addAll(titleLabel, centroidLabel, new Separator(), table, footer);
        return card;
    }

    /**
     * Esegue il parsing della stringa di risposta del server per estrarre i dati dei cluster.
     * @param clusterString la stringa di risposta del server
     * @return una lista osservabile di oggetti ClusterData
     * @see Pattern
     * @see Matcher
     */
    private ObservableList<ClusterData> parseClusterString(String clusterString) {
        ObservableList<ClusterData> clusters = FXCollections.observableArrayList();
        if (clusterString == null || clusterString.isBlank()) return clusters;

        String[] lines = clusterString.split("\n");
        ClusterData current = null;
        ObservableList<ClusterExample> examples = null;

        for (String line : lines) {
            line = line.trim();
            Matcher mC = C_PATTERN.matcher(line);
            Matcher mE = E_PATTERN.matcher(line);
            Matcher mA = A_PATTERN.matcher(line);

            if (mC.find()) {
                examples = FXCollections.observableArrayList();
                current = new ClusterData(Integer.parseInt(mC.group(1)), mC.group(2), -1, examples);
            } else if (mE.find() && examples != null) {
                examples.add(new ClusterExample(mE.group(1), Double.parseDouble(mE.group(2))));
            } else if (mA.find() && current != null) {
                clusters.add(new ClusterData(current.getClusterNumber(), current.getCentroid(), Double.parseDouble(mA.group(1)), examples));
                current = null;
            }
        }
        return clusters;
    }

    /**
     * Reindirizza alla schermata principale del menu.
     * @param event l'evento del click sul bottone
     */
    @FXML
    private void handleTornaMenu(ActionEvent event) {
        ChangeScene.change(event, "/menu.fxml");
    }

    /**
     * Apre la finestra modale per il salvataggio dei cluster su file.
     * @param event l'evento del click sul bottone "Salva su file"
     * @see SalvaSuFileController
     */
    @FXML
    private void handleSalvaSuFile(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/SalvaSuFile.fxml"));
            Stage popup = new Stage();
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.initOwner(((Node) event.getSource()).getScene().getWindow());
            popup.setScene(new Scene(loader.load()));
            popup.setTitle("Salva Risultati");
            popup.setResizable(false);
            popup.showAndWait();
        } catch (IOException e) {
            ShowAlert.show("Errore", "Impossibile aprire il salvataggio", e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}