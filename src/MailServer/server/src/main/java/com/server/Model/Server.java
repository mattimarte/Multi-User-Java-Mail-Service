package com.server.Model;

import com.server.ClientHandler;
import com.server.Controller.Controller;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException{
        Stage stage = new Stage();
        FXMLLoader loader = new FXMLLoader(ClientHandler.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 800);

        stage.setScene(scene);
        stage.setTitle("Log File");
        stage.show();

        Controller controller = loader.getController();
        controller.writeEvent("Server Started");

        final int port = 8080;
        final int NUM_THREADS = 4;

        Thread serverThread = new Thread(() -> {
            ServerLogic sl = new ServerLogic(NUM_THREADS, controller);
            sl.setMap();
            sl.listen(port);
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

