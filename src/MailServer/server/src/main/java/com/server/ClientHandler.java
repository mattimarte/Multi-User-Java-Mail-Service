package com.server;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.server.Controller.Controller;
import com.server.Model.Email;
import com.server.Model.Server;
import com.server.Model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandler implements Runnable {
    private Socket socket;
    //public static List<User> users;
    public static ConcurrentHashMap<String, User> users;
    public static Controller controller;

    public ClientHandler(Socket s, Controller c, ConcurrentHashMap<String, User> users) {
        socket = s;
        controller = c;
        ClientHandler.users = users;
    }


    public void run() {

        Gson gson = new Gson();
        try(
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
        ){
            String jsonReceived = reader.readLine();
            char idChar = jsonReceived.charAt(0);
            int ID = idChar - '0';
            String jsonR = jsonReceived.substring(1);
            System.out.println(jsonR);

            switch (ID) {
                // Case 1: New Login
                case 1:
                    String address = gson.fromJson(jsonR, String.class);
                    if(checkMailAddress(address)) {//Controllo se sia presente nel DB
                        // Dovrebbe restituire lo User corrispondente alla chiave
                        controller.writeEvent("New Login: " + address);
                        User user = users.get(address);
                        String jsonToSend = gson.toJson("Mail Address OK");
                        writer.println(jsonToSend);
                        // Setto il Client come attivo sul Server
                        user.setStatus(1);
                        controller.writeEvent(address + ": Status = " + user.checkStatus());

                        String listaJson = gson.toJson(user.getMailList());
                        System.out.println(listaJson);
                        writer.println(listaJson);

                    }else{
                        String jsonToSend = gson.toJson("Mail Address NOT IN DB");
                        writer.println(jsonToSend);
                    }
                    break;

                case 2:
                    // Ricevo la mail
                    Email mail = gson.fromJson(jsonR, Email.class);
                    //System.out.println("Ricevuto: " + mail.toString());
                    controller.writeEvent("Ricevuto: " + mail.toString());

                    // Controllo la validità degli indirizzi dei destinatari
                    String wrongAddresses = "";

                    for (String rec : mail.getReceivers()) {
                        if(!checkMailAddress(rec)){
                            wrongAddresses += rec + ", ";
                        }
                    }

                    if(!wrongAddresses.isEmpty()){
                        String jsonToSend = gson.toJson(wrongAddresses);
                        writer.println(jsonToSend);
                        controller.writeEvent("Error: " + jsonToSend + "not on DB");
                        return;
                    }

                    String jsonToSend = gson.toJson("OKAY");
                    writer.println(jsonToSend);
                    inboxMail(mail);
                    controller.writeEvent("Mail [" + mail.getID() + "] added on DB");
                    break;

                case 3:
                    // Refresh Client
                    String uAddress = gson.fromJson(jsonR, String.class);
                    controller.writeEvent("Refresh Asked from " + uAddress);
                    User u = users.get(uAddress);
                    List<Email> buffer = u.getBuffer();
                    String jTSend = gson.toJson(buffer);
                    writer.println(jTSend);
                    u.cleanBuffer();
                    break;

                case 4:
                    // Client disconnesso
                    String userAddress = gson.fromJson(jsonR, String.class);
                    User user = users.get(userAddress);
                    user.setStatus(0);
                    controller.writeEvent(userAddress + ": Status = " + user.checkStatus());
                    controller.writeEvent("Client disconnected: " + user.getMailAddress());
                    break;

                case 5:
                    // Cancellazione mail
                    String message = gson.fromJson(jsonR, String.class);
                    String[] fields = message.split(",");
                    System.out.println(Arrays.toString(fields));
                    controller.writeEvent("Client " + fields[1] + "delete email with ID " + fields[0]);
                    deleteOnDB(fields[0], fields[1]);
                    break;

                case 6:
                    // Check Status
                    controller.writeEvent("CHECK STATUS");
                    String jTs = gson.toJson("ServerOn");
                    writer.println(jTs);

            }

        }catch(IOException e){ e.printStackTrace();}
    }

    public boolean checkMailAddress(String address){
        // Verifico che l'indirizzo mail sia presente nel Database
        return users.containsKey(address);
    }

    public void inboxMail(Email email){

        List<String> rec = email.getReceivers();
        writeOnDB(email.getMailAsText());

        for (String receiver : rec) {
            User user = users.get(receiver);
            // Aggiungo la mail alla lista
            user.addMail(email);
            // Se il Client è attivo. aggiungo la mail nel buffer
            controller.writeEvent("checkStatus: " + user.checkStatus());
            if(user.checkStatus()){
                sendMail(email, user);
                user.printBuffer();
            }
        }
    }

    public void sendMail(Email email, User user){
        user.insertMailBuffer(email);
    }

    private static void writeOnDB(String content) {
        String filePath = System.getProperty("user.dir") + "/data/MailDB.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(content);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Errore durante la scrittura del file: " + "data/MailDB.txt" + " -> " + e.getMessage());
        }
    }

    private static void deleteOnDB(String id, String receiver) {
        //elimino la mail dalla sua mail list

        User u = users.get(receiver);
        for (Email email : u.getMailList()) {
            if(email.getID() == Integer.parseInt(id)){
                u.removeMail(email);
                String filePath = System.getProperty("user.dir") + "/data/MailDB.txt";
                removeReceiver(filePath, email.getID(), u.getMailAddress());
                break;
            }
        }
    }

    public static void removeReceiver(String filePath, int id, String user) {
        try {
            // Leggi tutte le righe dal file
            BufferedReader reader = new BufferedReader(new FileReader(filePath));
            List<String> lines = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                // Dividi la riga in campi separati da ";"
                String[] fields = line.split(";");
                if (Integer.parseInt(fields[0]) == id){
                    // Ottieni la lista dei destinatari e separa per ","
                    String[] receivers = fields[2].split(", ");
                    List<String> updatedReceivers = new ArrayList<>(Arrays.asList(receivers));

                    // Rimuovi l'email dalla lista
                    updatedReceivers.remove(user);

                    if(!updatedReceivers.isEmpty()){
                        // Riformatta la riga con la lista aggiornata
                        fields[2] = String.join(", ", updatedReceivers);
                        lines.add(String.join(";", fields));
                    }
                }else{
                    lines.add(line);
                }
            }
            reader.close();

            // Scrivi il contenuto modificato nel file
            BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
            for (String modifiedLine : lines) {
                writer.write(modifiedLine);
                writer.newLine();
            }
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}



