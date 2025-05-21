package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class EditClientFormController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;

    private User user;

    public void setUser(User original) {
        this.user = new User();
        user.setId(original.getId());
        user.setUsername(original.getUsername());
        user.setPassword(original.getPassword());
        user.setFullName(original.getFullName());
        user.setEmail(original.getEmail());
        user.setPhone(original.getPhone());
        user.setRole(original.getRole());

        usernameField.setText(original.getUsername());
        passwordField.setText(original.getPassword());
        nameField.setText(original.getFullName());
        emailField.setText(original.getEmail());
        phoneField.setText(original.getPhone());
    }

    public User getUser() {
        return user;
    }

    @FXML
    private void onSave() {
        user.setEmail(emailField.getText());
        user.setPhone(phoneField.getText());

        ((Stage) emailField.getScene().getWindow()).close();
    }

    @FXML
    private void onCancel() {
        user = null;
        ((Stage) emailField.getScene().getWindow()).close();
    }
}
