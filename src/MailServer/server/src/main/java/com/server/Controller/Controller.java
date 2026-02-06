package com.server.Controller;

import com.server.ClientHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class Controller {
    //ClientHandler clientHandler;
    @FXML
    public TextArea log;



    public void writeEvent(String text){
        //log.setText(log.getText() + "\n" + text);
        log.appendText(text + "\n");
    }
}
