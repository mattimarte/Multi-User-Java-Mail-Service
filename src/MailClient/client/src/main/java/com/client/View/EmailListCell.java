package com.client.View;

import com.client.Model.Email;
import javafx.geometry.Pos;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class EmailListCell extends ListCell<Email> {

    @Override
    protected void updateItem(Email email, boolean empty) {
        super.updateItem(email, empty);

        if (empty || email == null) {
            setText(null);
            setGraphic(null);
        } else {
            VBox vBox = new VBox();

            // Crea i testi per l'interfaccia
            Text subject = new Text(email.getSubject());
            Text sender = new Text(email.getSender());

            String date = email.getDate();
            String body = email.getBody();
            String preview = body.length() > 50 ? body.substring(0, 50) + "..." : body;

            Text bodyPreview = new Text(preview);
            Text datePreview = new Text(date);

            // Stile dei testi
            subject.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
            sender.setStyle("-fx-font-size: 14px; -fx-font-style: italic;");
            bodyPreview.setStyle("-fx-font-size: 12px;");
            datePreview.setStyle("-fx-font-size: 12px; -fx-text-alignment: right;");

            HBox topRow = new HBox();
            topRow.setAlignment(Pos.CENTER_LEFT);
            topRow.setSpacing(10);

            HBox.setHgrow(subject, Priority.ALWAYS);
            topRow.getChildren().addAll(subject, datePreview);

            // Aggiungi i componenti alla VBox
            vBox.getChildren().addAll(topRow, sender, bodyPreview);

            // Imposta la VBox come grafico della cella
            setGraphic(vBox);
        }
    }
}
