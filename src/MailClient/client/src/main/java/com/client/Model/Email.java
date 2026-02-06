package com.client.Model;

import com.google.gson.annotations.SerializedName;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

public class Email {

    private final int ID;
    private final String sender;
    private final List<String> receivers;
    private final String subject;
    private final String body;
    private final String date;

    public Email(String sender, List<String> receivers, String subject, String body) {
        this.ID = generateId();
        this.sender = sender;
        this.receivers = receivers;
        this.subject = subject;
        this.body = body;
        this.date = DateFormatter.createDate();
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

    public String getDate() {
        return date;
    }

    public static int generateId(){
        Random random = new Random();
        return 100000 + random.nextInt(900000);
    }

    public String toString(){
        return "ID: " + getID() + "Sender: " + getSender() + "\nReceivers: " + getReceivers() + "\nDate: " + getDate() + "\nSubject: " + getSubject() + "\nBody: " + getBody();
    }
}
