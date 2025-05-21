package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddClientFormController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private ComboBox<String> roleComboBox;

    private User user;

    public void initialize() {
        roleComboBox.setItems(FXCollections.observableArrayList( "CLIENT"));
    }

    public User getUser() {
        return user;
    }



    @FXML
    private void onCancel() {
        user = null;
        ((Stage) usernameField.getScene().getWindow()).close();
    }

    @FXML
    private void onSave() {
        if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty()) {
            showAlert("Ошибка", "Пожалуйста, заполните обязательные поля (логин и пароль).");
            return;
        }

        user = new User();
        user.setUsername(usernameField.getText());
        user.setPassword(passwordField.getText());
        user.setFullName(nameField.getText());
        user.setEmail(emailField.getText());
        user.setPhone(phoneField.getText());
        user.setRole("CLIENT");

        ((Stage) usernameField.getScene().getWindow()).close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
