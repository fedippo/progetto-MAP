package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

import connection.Connector;
import utility.*;

/**
 * Classe principale dell'applicazione client QT Miner.
 * Questa classe estende Application e rappresenta il punto di ingresso
 * dell'applicazione JavaFX. Gestisce l'inizializzazione della connessione al server
 * e l'avvio dell'interfaccia grafica.
 * @see Connector
 */
public class Main extends Application {

    /**
     * Metodo main dell'applicazione.
     * @param args argomenti della riga di comando: [0]=IP server, [1]=porta server
     */
    public static void main(String[] args) {

        launch(args);
    }

    /**
     * Metodo di inizializzazione dell'applicazione JavaFX.
     * Questo metodo viene chiamato automaticamente da JavaFX all'avvio dell'applicazione.
     * Si occupa di inizializzare la connessione al server e
     * configurare e caricare la schermata principale
     * @param stage lo stage principale fornito da JavaFX
     */
    @Override
    public void start(Stage stage){
        List<String> args = getParameters().getRaw();

        String ip = args.get(0);
        int port = Integer.parseInt(args.get(1));

        try {
            Connector.initConnection(ip, port);
            System.out.println("Connessione stabilita con successo.");
        }catch (IOException e){
            ShowAlert.show("Errore di Comunicazione", "Fallimento I/O", "Impossibile comunicare con il server: " + e.getMessage(), Alert.AlertType.ERROR);
            return;
        }

        try {
            Parent root = FXMLLoader.load(getClass().getResource("/menu.fxml"));
            stage.setResizable(true);
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        }catch (IOException e) {
            ShowAlert.show("Errore", "Caricamento interfaccia fallito",
                    "Impossibile caricare menu.fxml: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Metodo chiamato automaticamente alla chiusura dell'applicazione.
     * Garantisce la corretta chiusura della connessione con il server.
     */
    @Override
    public void stop() {
        if (Connector.getInstance() != null) {
            System.out.println("Chiusura della connessione...");
            Connector.getInstance().close();
        }
    }
}
