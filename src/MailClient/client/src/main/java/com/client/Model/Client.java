package com.client.Model;

import com.client.Controller.ClientController;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**Class {@code Client} represent the implementation of the Client Side of a Mail Service.
 * This Class provide the methods to handle the action that users can do on the GUI.
 * <p>
 * Moreover, the Class manages communication with the Server, sending and receiving data.
 * </p>
 *
 * <h3>Main Features:</h3>
 * <ul>
 *     <li>Management of the Connection with the Server</li>
 *     <li>Management of the Interaction with GUI</li>
 *     <li>Sending Email</li>
 *     <li>Delete Email</li>
 *     <li>Forward Email</li>
 *     <li>Reply to Email</li>
 * </ul>
 * */

public class Client implements Runnable {

    private final String mailAddress;
    private final List<Email> mailList;
    // diventa observable -> fare il set items

    private PrintWriter outputStream;
    private BufferedReader inputStream;
    private Socket socket;
    private boolean running = true;
    private boolean serverStatus = true;

    Gson gson = new Gson();

    private ClientController clientController;

    public Client(String mailAddress, List<Email> mailList) {
        this.mailAddress = mailAddress;
        this.mailList = mailList;
    }

    public void setClientController(ClientController clientController) {
        this.clientController = clientController;
    }

    public String getMailAddress() {
        return mailAddress;
    }

    public List<Email> getMailList() {
        return mailList;
    }

    public void insertMail(Email email) {
        mailList.add(email);
    }

    // I parametri vengono passati dal Controller, che li legge dalla View
    public String newMail(List<String> receivers, String subject, String text) throws IOException {
        LocalDateTime now = LocalDateTime.now();
        String formattedDate = DateFormatter.formatDateTime(now);
        Email mail = new Email(getMailAddress(), receivers, subject, text);

        String jsonToSend = "2" + gson.toJson(mail);

        boolean connect = tryCommunication("localhost", 8080, jsonToSend);
        if(!connect) {
            System.out.println("Could not connect to server");
        }

        String jsonRes = inputStream.readLine();
        String res = gson.fromJson(jsonRes, String.class);
        if(res.equals("OKAY")) {
            closeConnection();
            return null;
        } else {
            System.out.println("[Client] Wrong addresses: " + res);
            closeConnection();
            return res;
        }

    }

    public void deleteMail(Email email) {
        mailList.remove(email);

        String concat = email.getID() + "," + getMailAddress();
        System.out.println("\n\n" + concat + "\n\n");

        String message = "5" + gson.toJson(concat);
        tryCommunication("localhost", 8080, message);
    }

    public void deleteAllMail(){
        mailList.clear();
    }

    // Client-Server connection methods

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

    private void closeConnection() {
        if(socket != null) {
            try {
                inputStream.close();
                outputStream.close();
                socket.close();
                //running = false;
            } catch (IOException e) {e.printStackTrace();}
        }
    }

    private boolean tryCommunication(String IP, int port, String jsonToSend) {
        try {
            // Connecting to the Server
            connectToServer(IP, port);

            System.out.println("[Client] ready to send: " + jsonToSend);

            // Sending the mail to the Server
            outputStream.println(jsonToSend);

            System.out.println("[Client]: Sent");
            // GESTIRE GRAFICAMENTE LA RISPOSTA
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Email receiveMail(String js){
        Gson gson = new Gson();
        return gson.fromJson(js, Email.class);
    }

    private boolean checkStatus(){
        // Check if the socket is still connected and not closed
        try {
            // Send a message to the Server
            String msg = "6";
            tryCommunication("localhost", 8080, msg);

            // Wait for a response
            String response = inputStream.readLine();
            String res = gson.fromJson(response, String.class);
            return res.equals("ServerOn");

        } catch (IOException e) {
            System.out.println("[Client]: Check Status failed");
            return false;
        }
    }

    @Override
    public void run() {
        try {
            // Connection to the Server
            String serverIP = "localhost";
            int serverPort = 8080;
            connectToServer(serverIP, serverPort);

        } catch (IOException e) {
            System.out.println("[Client]: Unable to connect to server");
            e.printStackTrace();
        } finally {
            closeConnection();
            System.out.println("[Client]: Client closed");
        }
    }

    public void goOffline(){
        running = false;
        String address = getMailAddress();
        String jsonToSend = "4" + gson.toJson(address);
        tryCommunication("localhost", 8080, jsonToSend);
    }

    public void askRefresh(){
        Thread thread = new Thread(() -> {
            System.out.println("[Client]: Listening ...");
            try {
                while(running) {
                    Thread.sleep(5000);

                    if(checkStatus()) {
                        if(!serverStatus) {
                            System.out.println("Reconnecting...");
                            String jTs = "1" + gson.toJson(getMailAddress());
                            if(tryCommunication("localhost", 8080, jTs)) {
                                serverStatus = true;
                                clientController.changeServerStatus(1);
                            } else
                                System.out.println("Connection Failed");
                        }
                        String jsonToSend = "3" + gson.toJson(getMailAddress());
                        if(tryCommunication("localhost", 8080, jsonToSend)){

                            System.out.println("[Client]: Refresh Asked");
                            // Attende risposta
                            String response = inputStream.readLine();

                            List<Email> newEmails = gson.fromJson(response, new TypeToken<List<Email>>() {});
                            for(Email email : newEmails){
                                mailList.addFirst(email);
                            }
                            clientController.addEmails(newEmails);

                            System.out.println("New MailList:\n" + newEmails + "\n");
                        } else {
                            System.out.println("[Client]: Refresh Failed");
                        }
                        closeConnection();
                    } else {
                        clientController.changeServerStatus(0);
                        System.out.println("Server Offline");
                        serverStatus = false;
                    }
                }
            } catch (IOException | InterruptedException e) {}
            finally {
                System.out.println("[Client]: Interrupting receiver");
            }
        });
        thread.start();
    }

    public String toString(){
        return "Address: " + getMailAddress() + "\nMailList: \n" + getMailList() + "\n\n";
    }
}
