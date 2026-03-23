package com.example.computer_store.client.controller;

import com.example.computer_store.server.service.UserService;
import com.example.computer_store.server.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static com.example.computer_store.util.PasswordUtil.hashPassword;

public class EditLoginPassController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    private User user;

    private UserService userService = new UserService();

    public void setUser(User user) {
        this.user = user;
        loginField.setText(user.getUsername());
    }

    @FXML
    private void onSaveClicked() {
        String newLogin = loginField.getText().trim();
        String newPass = passwordField.getText();
        String confirmPass = confirmPasswordField.getText();
        newPass = hashPassword(newPass);
        confirmPass = hashPassword(confirmPass);
        if (newLogin.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            showAlert("Ошибка", "Заполните все поля.");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showAlert("Ошибка", "Пароли не совпадают.");
            return;
        }

        user.setUsername(newLogin);
        user.setPassword(newPass);

        boolean success = userService.updateUser(user);
        if (success) {
            showAlert("Успех", "Логин и пароль успешно изменены.");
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
        Stage stage = (Stage) loginField.getScene().getWindow();
        stage.close();
    }
}
