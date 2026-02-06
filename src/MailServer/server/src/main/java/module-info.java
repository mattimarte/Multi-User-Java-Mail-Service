module com.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;


    opens com.server to javafx.fxml;
    exports com.server;

    opens com.server.Model to com.google.gson;
    exports com.server.Model;

    opens com.server.Controller to javafx.fxml;
    exports com.server.Controller;
}