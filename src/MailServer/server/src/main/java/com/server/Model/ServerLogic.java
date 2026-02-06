package com.server.Model;

import com.server.ClientHandler;
import com.server.Controller.Controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerLogic {
    private final ExecutorService fixedThreadPool;
    private Controller controller;
    public static ConcurrentHashMap<String, User> users = new ConcurrentHashMap<>();

    public ServerLogic(int NUM_THREADS, Controller controller) {
        fixedThreadPool = Executors.newFixedThreadPool(NUM_THREADS);
        this.controller = controller;
    }

    public void setMap(){
        //...
        // Per ogni elemento di USerDB, inserisce un elemento User in Map
        setUsers();
    }

    public void listen(int port){
        ServerSocket serverSocket = null;

        try {
            serverSocket = new ServerSocket(port);
            //System.out.println("[Server] listening on port " + port);
            controller.writeEvent("[Server] listening on port " + port);
            while (true) {
                Socket incoming = serverSocket.accept();
                //controller.writeEvent("[Server] new connection from " + incoming.getRemoteSocketAddress());
                fixedThreadPool.execute(new ClientHandler(incoming, controller, users));
            }
        }catch (IOException e){ e.printStackTrace();}
        finally {
            if (serverSocket != null) {
                try{
                    serverSocket.close();
                }catch (IOException e){ e.printStackTrace();}
            }
        }
        fixedThreadPool.shutdown();
    }

    public static void setUsers() {

        List<String> u = new ArrayList<>();

        System.out.println("Percorso del file: " + System.getProperty("user.dir") + "/data/UserDB.txt");

        // Percorso relativo al file UserDB.txt
        String filePath = System.getProperty("user.dir") + "/data/UserDB.txt";

        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                u.add(line);
            }
        } catch (FileNotFoundException e) {
            System.err.println("File non trovato: " + filePath);
            e.printStackTrace();
        }

        for (String user : u) {
            users.put(user, new User(user, generateMailList(user)));
        }
    }

    public static List<Email> generateMailList(String user) {
        List<Email> mailList = new ArrayList<>();

        // Percorso relativo al file MailDB.txt
        String filePath = System.getProperty("user.dir") + "/data/MailDB.txt";

        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(";");

                if (parts.length < 6) continue; // Controllo per evitare errori con righe malformate

                String[] receivers = parts[2].split(", ");
                for (String receiver : receivers) {
                    if (receiver.equals(user)) {
                        List<String> receiverList = Arrays.asList(receivers);
                        mailList.add(new Email(
                                Integer.parseInt(parts[0]), // ID
                                parts[1],                  // Mittente
                                receiverList,              // Lista destinatari
                                parts[3],                  // Oggetto
                                parts[4],                  // Corpo
                                parts[5]                   // Data
                        ));
                        break; // Esce dal ciclo una volta trovato il destinatario
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("File non trovato: " + filePath);
            e.printStackTrace();
        }

        return mailList;
    }
}
