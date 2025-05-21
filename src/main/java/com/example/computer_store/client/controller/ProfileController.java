package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfileController implements UserReceiver {

    @FXML
    private Label lblUsername;

    @FXML
    private Label lblPassword;

    @FXML
    private Label lblFullName;

    @FXML
    private Label lblPhone;

    @FXML
    private Label lblEmail;

    @FXML
    private Button btnEditLoginPass;

    @FXML
    private Button btnEditPersonalInfo;

    private User user;

    public void setUser(User user) {
        this.user = user;
        fillUserInfo();
    }

    private void fillUserInfo() {
        lblUsername.setText(user.getUsername());
        lblPassword.setText(maskPassword(user.getPassword()));
        lblFullName.setText(user.getFullName());
        lblPhone.setText(user.getPhone());
        lblEmail.setText(user.getEmail());
    }

    private String maskPassword(String password) {
        if (password == null) return "";
        return "*".repeat(password.length());
    }

    @FXML
    private void onEditLoginPassClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/EditLoginPassView.fxml"));
            Parent root = loader.load();

            EditLoginPassController controller = loader.getController();
            controller.setUser(user);

            Stage stage = new Stage();
            stage.setTitle("Редактирование логина и пароля");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть окно редактирования логина и пароля.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    @FXML
    private void onEditPersonalInfoClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/EditPersonalInfoView.fxml"));
            Parent root = loader.load();

            EditPersonalInfoController controller = loader.getController();
            controller.setUser(user);

            Stage stage = new Stage();
            stage.setTitle("Редактирование персональной информации");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть окно редактирования персональной информации.");
        }
    }

}
