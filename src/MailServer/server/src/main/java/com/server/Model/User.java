package com.server.Model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String mailAddress;
    private List<Email> mailList;
    public List<Email> buffer;
    public Boolean online;

    public User(String mailAddress, List<Email> mailList) {
        this.mailAddress = mailAddress;
        this.mailList = mailList;
        this.buffer = new ArrayList<>();
        this.online = false;
    }

    public String getMailAddress() {
        return mailAddress;
    }

    public List<Email> getMailList() {
        return mailList;
    }

    public void addMail(Email email) {
        mailList.add(email);
    }

    public void removeMail(Email email){ mailList.remove(email); }

    public void insertMailBuffer(Email email) {
        buffer.add(email);
    }

    public void setStatus(int status) {
        if(status == 1)
            online = true;
        else
            online = false;
    }

    public boolean checkStatus(){
        return online;
    }

    public void printBuffer(){
        System.out.println("##########################");
        for(Email email : buffer){
            System.out.println("\n" + email.toString() + "\n");
        }
        System.out.println("##########################");
    }

    public List<Email> getBuffer(){
        return buffer;
    }

    public void cleanBuffer(){
        buffer.clear();
    }

    public String toString(){
        return getMailAddress() + "\nMail: " + getMailList();
    }
}
