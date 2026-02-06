module com.client.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;


    opens com.client to javafx.fxml;
    exports com.client;

    opens com.client.Controller to javafx.fxml;
    exports com.client.Controller;

    opens com.client.Model to com.google.gson;
    exports com.client.Model;
}