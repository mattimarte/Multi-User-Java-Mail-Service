package com.client.Controller;

import com.client.Model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class NewMailController {

    Client client;

    public NewMailController() {}

    // Sostituiti i campi TextArea con TextField
    @FXML
    private TextField toTextField;

    @FXML
    private TextField subjectTextField;

    @FXML
    private TextArea bodyTextArea;

    @FXML
    private Button newMailButton;

    @FXML
    private Label wrongEmailAddress;

    // Metodo per impostare il client
    public void setClient(Client client) {
        this.client = client;
    }

    // Invio email
    @FXML
    public void onNewMailClick() throws IOException {

        // Recupera i destinatari dal campo "To"
        List<String> receivers = getReceivers(toTextField);
        String subject = subjectTextField.getText().trim();
        String body = bodyTextArea.getText().trim();

        // Controlla se ci sono campi vuoti
        if (receivers.isEmpty() || subject.isEmpty() || body.isEmpty()) {
            wrongEmailAddress.setText("Tutti i campi devono essere compilati!");
            return;
        }

        // Invio email
        String res = client.newMail(receivers, subject, body);

        // Controlla il risultato
        if (res == null) {
            Stage currentStage = (Stage) newMailButton.getScene().getWindow();
            currentStage.close(); // Chiudi la finestra dopo l'invio
        } else {
            wrongEmailAddress.setText("The following addresses are wrong: " + res);
        }
    }

    // Metodo per rispondere a un singolo destinatario
    public void handleReply(String sender, String subject) {
        toTextField.setText(sender);
        String reSubject = "[RE:] " + subject;
        subjectTextField.setText(reSubject);
    }

    // Metodo per rispondere a tutti
    public void handleReplyAll(List<String> receivers, String subject) {
        toTextField.setText(String.join("; ", receivers));
        String reSubject = "[RE:] " + subject;
        subjectTextField.setText(reSubject);
    }

    // Metodo per inoltrare una mail
    public void handleForward(String sender, String subject, String body) {
        subjectTextField.setText("[From:] " + sender + "\n[Subject:] " + subject);
        bodyTextArea.setText(body);
    }

    // Recupera i destinatari dal TextField
    public List<String> getReceivers(TextField textField) {
        // Recupera il testo e lo divide con ";"
        String input = textField.getText();

        return Arrays.stream(input.split(";")) // Divide il testo con ";"
                .map(String::trim)                 // Rimuove spazi
                .filter(s -> !s.isEmpty())         // Esclude stringhe vuote
                .toList();
    }

    // Listener per l'invio rapido con Enter
    @FXML
    void keyPressed(KeyEvent event) throws IOException {
        switch (event.getCode()) {
            case ENTER:
                // Consente invio solo se il focus non è sulla bodyTextArea
                if (!bodyTextArea.isFocused()) {
                    onNewMailClick();
                }
                break;
            default:
                break;
        }
    }

    // Metodo di inizializzazione
    public void initialize() {
        // Gestione ENTER nei TextField e nel campo Subject per inviare la mail
        toTextField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                try {
                    onNewMailClick(); // Invia la mail
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        subjectTextField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                try {
                    onNewMailClick(); // Invia la mail
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        // Gestione ENTER nella TextArea per inviare la mail o aggiungere una nuova riga
        bodyTextArea.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                if (event.isAltDown() || event.isShortcutDown()) {
                    // Aggiunge una nuova riga se si preme ALT+ENTER (Windows/Linux) o OPTION+ENTER (Mac)
                    bodyTextArea.appendText("\n");
                    event.consume(); // Evita l'invio accidentale
                } else {
                    // Altrimenti, invia la mail
                    try {
                        onNewMailClick();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }
}