module QTClientGUI {
    requires javafx.controls;
    requires javafx.fxml;

    opens app to javafx.fxml;
    opens controllers to javafx.fxml;
    opens Cluster to javafx.fxml;
    opens connection to javafx.fxml;
    opens utility to javafx.fxml;

    exports app;
    exports controllers;
    exports Cluster;
    exports connection;
    exports utility;
}