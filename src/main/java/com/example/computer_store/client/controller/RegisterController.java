package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import static com.example.computer_store.util.PasswordUtil.hashPassword;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private ComboBox<String> roleComboBox;

    @FXML
    public void initialize() {

    }

    @FXML
    private void onRegisterButtonClick() {
        String role = roleComboBox.getValue();
        if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty() || role == null) {
            showAlert("Ошибка", "Пожалуйста, заполните все поля и выберите роль.");
            return;
        }

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            User newUser = new User();
            newUser.setUsername(usernameField.getText());
            newUser.setPassword(hashPassword(passwordField.getText()));
            newUser.setFullName(fullNameField.getText());
            newUser.setEmail(emailField.getText());
            newUser.setPhone(phoneField.getText());
            newUser.setRole(role); // правильная роль

            out.writeObject(new Request("register", newUser));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                showAlert("Успех", "Регистрация прошла успешно.");
            } else {
                showAlert("Ошибка", response.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Ошибка подключения к серверу.");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
