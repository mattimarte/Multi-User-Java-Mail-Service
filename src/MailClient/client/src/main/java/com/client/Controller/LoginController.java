package com.client.Controller;

import com.client.Main;
import com.client.Model.Client;
import com.client.Model.Email;
import com.client.Model.Login;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;


public class LoginController {

    public LoginController() {

    }

    // Importo i moduli FXML connessi
    @FXML
    private TextField mail;

    @FXML
    private Button loginButton;

    @FXML
    private Label loginLabel;

    @FXML
    public void initialize() {

        mail.textProperty().addListener((observable, oldValue, newValue) -> {
            if(!(isEmailValid(newValue))) {
                loginLabel.setText("The format of the Email is invalid");
                loginLabel.setStyle("-fx-text-fill: red");
            }
            else{
                loginLabel.setText("");
            }
        });

    }

    public boolean isEmailValid(String email) {
        String EMAIL_REGEX = "^[a-zA-Z0-9_+.-]+@[a-zA-Z0-9.-]+$";
        return email.matches(EMAIL_REGEX);
    }

    @FXML
    protected void onLoginButtonClick() throws IOException {

        // Getting the email address
        String address = mail.getText();
        System.out.println(address);

        if(!isEmailValid(address)) {
            loginLabel.setText("The email address is not valid");
            loginLabel.setStyle("-fx-text-fill: red");
            return;
        }



        Login login = new Login(address);
        boolean check = login.tryCommunication("localhost", 8080, address);
        if (check) {
            System.out.println("Login Successful");
            loginLabel.setText("Login Successful");
            loginLabel.setStyle("-fx-text-fill: green");

            List<Email> emailList = login.getMailList();
            login.closeConnection();
            // Il Server invierà la Lista di mail da visualizzare
            Client client = new Client(address, emailList);

            // Loading Main Page
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("client.fxml"));

            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();

            Scene scene = new Scene(fxmlLoader.load(), bounds.getWidth(), bounds.getHeight());

            ClientController controller = fxmlLoader.getController();
            controller.setUser(client);

            Stage stage = new Stage();
            stage.setTitle("Mail Box");
            stage.setScene(scene);

            stage.setOnCloseRequest(event -> {
                controller.onClose();
            });

            stage.show();

            Stage currentStage = (Stage) mail.getScene().getWindow();
            currentStage.close();

        } else {
            System.out.println("Login Failed");
            mail.setText("");
            loginLabel.setText("Login Failed: Please insert a new address");
        }



    }

    @FXML  // <== perhaps you had this missing??
    void keyPressed(KeyEvent event) throws IOException {
        switch (event.getCode()) {
            case ENTER:
                onLoginButtonClick();
            default:
                break;
        }
    }
}
