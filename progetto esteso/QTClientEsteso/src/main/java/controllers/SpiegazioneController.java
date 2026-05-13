package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import utility.*;

/**
 * Controller per la schermata informativa dell'applicazione QTMining.
 * Gestisce la visualizzazione dei dettagli teorici sull'algoritmo QT e
 * il ritorno alla schermata precedente.
 */
public class SpiegazioneController {

    /**
     * Bottone per chiudere la spiegazione e tornare alla vista precedente.
     */
    @FXML private Button buttonClose;

    /**
     * Metodo di inizializzazione chiamato automaticamente da JavaFX.
     * Configura gli effetti visivi iniziali per il bottone di chiusura.
     */
    @FXML
    private void initialize() {
        ButtonColor.configuraHover(buttonClose, "#9E9E9E", "#757575", 5, 150, 40);
    }


    /**
     * Gestisce la chiusura della finestra informativa e torna al menu principale
     * @param event l'evento del click sul bottone
     */
    @FXML
    private void handleHoCapito(ActionEvent event) {ChangeScene.change(event, "/menu.fxml");}
}