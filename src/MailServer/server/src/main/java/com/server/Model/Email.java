package com.server.Model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

public class Email {
    private int ID;
    private String sender;
    private List<String> receivers;
    private String subject;
    private String body;
    private String date;

    public Email(int ID, String sender, List<String> receivers, String subject, String body, String date) {
        this.ID = ID;
        this.sender = sender;
        this.receivers = receivers;
        this.subject = subject;
        this.body = body;
        this.date = date;
    }

    public int getID() {
        return ID;
    }

    public String getSender() {
        return sender;
    }

    public List<String> getReceivers() {
        return receivers;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public String getMailAsText(){
        String rec = String.join(", ", receivers);
        return ID + ";" + sender + ";" + rec + ";" + subject + ";" + "\"" + body + "\";" + date;
    }

    public static int generateId(){
        Random random = new Random();
        return 100000 + random.nextInt(900000);
    }

    public String toString() {
        return "ID = " + ID + "\nFrom: " + sender + "\nTo: " + receivers + "\nSubject = " + subject + "\nBody = " + body;
    }
}
