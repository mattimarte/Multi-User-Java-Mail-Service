package com.client.Controller;

import com.client.Main;
import com.client.Model.Client;
import com.client.Model.Email;
import com.client.View.EmailListCell;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClientController {

    @FXML
    private Label user;

    @FXML
    private Label senderLabel;

    @FXML
    private Label subjectLabel;

    @FXML
    private Label receiversLabel;

    @FXML
    private Label id;

    @FXML
    private TextArea mailContentArea;

    @FXML
    private ListView<Email> mailListView;

    @FXML
    private VBox mailDetails;

    @FXML
    private Label serverStatus;

    @FXML
    private Pane notificationPane;

    @FXML
    public Text notificationCounter;

    // Creating Observable list
    private ObservableList<Email> mailList;
    private ObservableList<Email> notificationBuffer;
    Client client;

    public ClientController() {
    }

    @FXML
    public void initialize() {
        // Configura la lista delle email (non dipende da client)
        mailList = FXCollections.observableArrayList();
        notificationBuffer = FXCollections.observableArrayList();
        mailListView.setItems(mailList);
        mailListView.setCellFactory(param -> new EmailListCell());

        mailListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue != null) {
                displayEmailDetails(newValue);
            }
        });

        notificationBuffer.addListener(new ListChangeListener<Email>() {
            @Override
            public void onChanged(Change<? extends Email> change) {
                if(notificationBuffer.isEmpty()) {
                    notificationPane.setVisible(false);
                }else {
                    notificationPane.setVisible(true);
                    notificationCounter.setText(String.valueOf(notificationBuffer.size()));
                }
            }
        });

        serverStatus.setText("Server Online");
        serverStatus.setStyle("-fx-text-fill: green");
        mailDetails.setVisible(false);
        if(notificationBuffer.isEmpty())
            notificationPane.setVisible(false);
    }

    public void addEmails(List<Email> newEmails) {
        Platform.runLater(() -> {
            for (Email email : newEmails) {
                mailList.addFirst(email);
                notificationBuffer.addFirst(email);
            }
        });
    }

    public void setUser(Client c) {
        this.client = c;
        if (client != null) {
            user.setText(client.getMailAddress()); // Aggiorna la UI con l'indirizzo email
            updateClientData(); // Aggiorna i dati del client
            client.setClientController(this);
            client.askRefresh();
        }
    }

    public void changeServerStatus(int id){
        if(id == 1){
            serverStatus.setText("Server Online");
            serverStatus.setStyle("-fx-text-fill: green");
        } else{
            serverStatus.setText("Server Offline");
            serverStatus.setStyle("-fx-text-fill: red");
        }
    }

    private void updateClientData() {
        if (client != null) {
            mailList.clear();
            mailList.addAll(client.getMailList()); // Popola la lista con le email del client
        }
    }

    private void displayEmailDetails(Email email) {
        notificationBuffer.remove(email);
        mailDetails.setVisible(true);
        id.setText(String.valueOf(email.getID()));
        senderLabel.setText("From: "+email.getSender());
        subjectLabel.setText(email.getSubject());
        receiversLabel.setText("To: "+email.getReceivers());
        mailContentArea.setText(email.getBody());
    }

    public void onNewMailAction() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("newMail.fxml"));
        Scene scene = new Scene(loader.load());

        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("New Mail");
        stage.show();

        NewMailController controller = loader.getController();
        controller.setClient(client);
    }

    public void handleReplyButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("newMail.fxml"));
        Scene scene = new Scene(loader.load());

        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("New Mail");
        stage.show();

        NewMailController controller = loader.getController();

        String sender = extractEmail(senderLabel.getText());
        //String subject = extractSubject(subjectLabel.getText());
        String subject = subjectLabel.getText();


        controller.setClient(client);
        controller.handleReply(sender, subject);

    }

    public void handleReplyAllButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("newMail.fxml"));
        Scene scene = new Scene(loader.load());

        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("New Mail");
        stage.show();

        NewMailController controller = loader.getController();
        String sender = extractEmail(senderLabel.getText());
        //String subject = extractSubject(subjectLabel.getText());
        String subject = subjectLabel.getText();
        List<String> receivers = extractReceivers(receiversLabel.getText(), client.getMailAddress());
        System.out.println(receiversLabel.getText());
        System.out.println(client.getMailAddress());
        System.out.println(receivers);
        receivers.addFirst(sender);

        controller.setClient(client);
        controller.handleReplyAll(receivers, subject);

    }

    public void handleForwardButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("newMail.fxml"));
        Scene scene = new Scene(loader.load());

        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("New Mail");
        stage.show();

        NewMailController controller = loader.getController();

        String sender = extractEmail(senderLabel.getText());
        //String subject = extractSubject(subjectLabel.getText());
        String subject = subjectLabel.getText();
        String text = mailContentArea.getText();

        controller.setClient(client);
        controller.handleForward(sender, subject, text);
    }

    public void handleDeleteButton() {
        // Elimino la mail dalla lista
        int idx = Integer.parseInt(id.getText());
        Email mailToRemove = null;
        for (Email email : mailList) {
            if (email.getID() == idx) {
                mailToRemove = email;
                break;
            }
        }

        if(mailToRemove == null){
            System.out.println("Email not found");
            return;
        }
        mailList.remove(mailToRemove);
        // Chiamo client.deleteMail
        client.deleteMail(mailToRemove);
    }

    public String extractEmail(String email) {
        String emailRegex = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}";
        Pattern emailPattern = Pattern.compile(emailRegex);
        Matcher matcher = emailPattern.matcher(senderLabel.getText());

        if(matcher.find()) {
            return matcher.group();
        } else {return null;}
    }

    public String extractSubject(String subject) {
        String prefix = "Subject: ";
        if(subject.startsWith(prefix)) {
            return subject.substring(prefix.length()).trim();
        }
        return null;
    }

    public List<String> extractReceivers(String receivers, String me) {

        String line = receivers.replace("To: [", "").replace("]", "");

        String[] mailArray = line.split(",\\s*");

        List<String> receiversList = new ArrayList<>();
        for (String mail : mailArray) {
            if(! mail.equals(me)){
                receiversList.add(mail);
            }
        }
        return receiversList;
    }

    public void onClose(){
        System.out.println("CHIUSURA");
        client.goOffline();
    }
}
