package com.example.computer_store.client.controller;

import com.example.computer_store.server.service.UserService;
import com.example.computer_store.server.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditPersonalInfoController {

    @FXML private TextField phoneField;
    @FXML private TextField emailField;

    private User user;

    private UserService userService = new UserService();

    public void setUser(User user) {
        this.user = user;
        phoneField.setText(user.getPhone());
        emailField.setText(user.getEmail());
    }

    @FXML
    private void onSaveClicked() {
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (phone.isEmpty() || email.isEmpty()) {
            showAlert("Ошибка", "Заполните все поля.");
            return;
        }

        if (!phone.matches("\\d{12}")) {
            showAlert("Ошибка", "Телефон должен содержать ровно 12 цифр.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showAlert("Ошибка", "Введите корректный email.");
            return;
        }

        user.setPhone(phone);
        user.setEmail(email);

        boolean success = userService.updateUser(user);
        if (success) {
            showAlert("Успех", "Персональная информация успешно изменена.");
            closeWindow();
        } else {
            showAlert("Ошибка", "Не удалось сохранить изменения. Попробуйте позже.");
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) phoneField.getScene().getWindow();
        stage.close();
    }
}
