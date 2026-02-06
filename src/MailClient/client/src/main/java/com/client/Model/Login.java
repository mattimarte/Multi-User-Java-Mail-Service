package com.client.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.Socket;
import java.util.List;

public class Login {
    private String mailAddress;

    private PrintWriter outputStream;
    private BufferedReader inputStream;
    private Socket socket;
    boolean running = true;
    List<Email> received;

    public Login(String mailAddress) {
        this.mailAddress = mailAddress;
    }

    public String getMailAddress() {
        return mailAddress;
    }

    private void connectToServer(String IP, int port) throws IOException {
        System.out.println("[Client]: Connecting ...");

        socket = new Socket(IP, port);
        System.out.println("[Client]: Connected to " + IP + ":" + port + " via Socket");

        System.out.println("[Client]: Getting the Output Stream");
        outputStream = new PrintWriter(socket.getOutputStream(), true);

        System.out.println("[Client]: Getting the Input Stream");
        inputStream = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        System.out.println("[Client]: Client ready");
    }

    public void closeConnection() {
        if(socket != null) {
            try {
                inputStream.close();
                outputStream.close();
                socket.close();
                // running = false;
            } catch (IOException e) {e.printStackTrace();}
        }
    }

    public boolean tryCommunication(String IP, int port, String mailAddress) {

        try {

            // Connecting to the Server
            connectToServer(IP, port);

            // Sending the Email Address
            Gson gson = new Gson();
            String jsonToSend = "1" + gson.toJson(mailAddress);
            outputStream.println(jsonToSend);

            // Waiting for Response
            String jsonRes = inputStream.readLine();
            // GESTIRE GRAFICAMENTE LA RISPOSTA
            String res = gson.fromJson(jsonRes, String.class);
            System.out.println(res);
            if(res.equals("Mail Address OK")) {
                return true;
            }
            else {
                closeConnection();
                return false;
            }

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Email> getMailList(){
        //listen();
        try {
            Gson gson = new Gson();
            String jsonRes = inputStream.readLine();
            received = gson.fromJson(jsonRes, new TypeToken<List<Email>>() {}.getType());
            return received;
        }catch (IOException e) {e.printStackTrace(); return null;}
    }

    private void listen(){
        Gson gson = new Gson();
        Thread thread = new Thread(() -> {
            System.out.println("[Client]: Waiting for the MailList ...");
            try {
                while(running) {
                    String receivedMessage = inputStream.readLine();
                    Type listType = new TypeToken<List<Email>>() {}.getType();
                    received = gson.fromJson(receivedMessage, listType);
                }
            } catch (IOException e) {e.printStackTrace();}
            finally {
                System.out.println("[Client]: Interrupting receiver");
            }
        });
        thread.start();
    }
}
