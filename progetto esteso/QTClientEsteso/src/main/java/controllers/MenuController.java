package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import utility.*;

/**
 * Controller per la gestione del menu principale dell'applicazione.
 * Si occupa di inizializzare l'interfaccia grafica del menu, applicare gli stili
 * ai pulsanti e gestire la navigazione verso le diverse sezioni del software.
 */
public class MenuController {

    /** Pulsante per accedere alla visualizzazione dei dati dal database. */
    @FXML private Button buttonLoadData;

    /** Pulsante per accedere alla selezione dei file di cluster salvati. */
    @FXML private Button buttonLoadCluster;

    /** Pulsante per visualizzare la guida informativa sull'algoritmo. */
    @FXML private Button buttonInfo;

    /**
     * Inizializza il controller dopo che il file FXML è stato caricato.
     * Configura l'aspetto visivo e gli effetti di hover per i pulsanti del menù
     * utilizzando l'utility {@link ButtonColor}.
     */
    @FXML
    private void initialize() {

        ButtonColor.configuraHover(buttonLoadData, "#1976D2", "#1565C0", 5, 150, 40);
        ButtonColor.configuraHover(buttonLoadCluster, "#64B5F6", "#42A5F5", 5, 150, 40);
        ButtonColor.configuraHover(buttonInfo, "#90CAF9", "#64B5F6", 5, 150, 40);
    }

    /**
     * Gestisce l'evento di pressione sul pulsante "Visualizza Dati".
     * Reindirizza l'utente alla schermata di gestione del database.
     * @param event l'evento ActionEvent generato dal click.
     */
    @FXML
    private void handleCaricaDati(ActionEvent event) {
        ChangeScene.change(event, "/visualizzaDati.fxml");
    }

    /**
     * Gestisce l'evento di pressione sul pulsante "Scelta File".
     * Reindirizza l'utente alla schermata di caricamento dei cluster da file.
     * @param event l'evento ActionEvent generato dal click.
     */
    @FXML
    private void handleCaricaCluster(ActionEvent event) {
        ChangeScene.change(event, "/sceltaFile.fxml");
    }

    /**
     * Gestisce l'evento di pressione sul pulsante informativo.
     * Reindirizza l'utente alla schermata di spiegazione teorica dell'algoritmo.
     * @param event l'evento ActionEvent generato dal click.
     */
    @FXML
    private void handleComeFunziona(ActionEvent event) {
        ChangeScene.change(event, "/spiegazione.fxml");
    }

}