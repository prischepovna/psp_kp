package com.example.computer_store.client.controller;

import com.example.computer_store.server.dao.StoreReviewDAO;
import com.example.computer_store.server.model.StoreReview;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class StoreReviewController {

    @FXML
    private TextField nameField;

    @FXML
    private TextArea reviewArea;

    @FXML
    private Button submitButton;

    private final StoreReviewDAO reviewDAO = new StoreReviewDAO();

    @FXML
    private void initialize() {
        submitButton.setOnAction(event -> submitReview());
    }

    private void submitReview() {
        String name = nameField.getText().trim();
        String message = reviewArea.getText().trim();

        if (name.isEmpty() || message.isEmpty()) {
            showAlert("Ошибка", "Пожалуйста, заполните оба поля.");
            return;
        }

        StoreReview review = new StoreReview(name, message);
        reviewDAO.addReview(review);
        showAlert("Спасибо!", "Ваш отзыв отправлен.");
        nameField.clear();
        reviewArea.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
