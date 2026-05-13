package utility;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Classe di utilità per la gestione della navigazione tra le diverse schermate (scene)
 * dell'applicazione JavaFX.
 * La classe fornisce metodi statici per caricare file FXML e sostituire il contenuto
 * della finestra corrente, preservando le dimensioni della finestra per garantire
 * una transizione fluida.
 */
public class ChangeScene {

    /**
     * Costruttore privato per impedire l'istanziazione della classe.
     * Questa è una classe di utilità con soli metodi statici.
     */
    private ChangeScene() {}

    /**
     * Metodo di supporto privato per gestire il cambio di scena.
     * Carica il nuovo file FXML e imposta la nuova scena mantenendo le dimensioni
     * correnti della finestra per una transizione fluida.
     * @param event l'evento che ha scatenato il cambio scena (utilizzato per ottenere lo Stage).
     * @param fxmlFileName il percorso del file FXML da caricare.
     */
    public static void change(ActionEvent event, String fxmlFileName) {
        try {
            Parent root = FXMLLoader.load(ChangeScene.class.getResource(fxmlFileName));
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            double currentWidth = currentStage.getWidth();
            double currentHeight = currentStage.getHeight();

            currentStage.setScene(new Scene(root));
            currentStage.setWidth(currentWidth);
            currentStage.setHeight(currentHeight);
            currentStage.setResizable(true);

        } catch (IOException e) {
            ShowAlert.show("Errore di Navigazione", "Impossibile aprire la schermata.",
                    "File: " + fxmlFileName, Alert.AlertType.ERROR);
        }
    }
}
