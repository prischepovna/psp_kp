package com.example.computer_store.client.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import com.example.computer_store.server.model.User;

import java.io.IOException;


public class AdminMainMenuController {

    @FXML
    private void onManageManagersClicked() {
        loadWindow("/com/example/computer_store/ManageManagers.fxml", "Управление менеджерами");
    }

    @FXML
    private void onManageClientsClicked() {
        loadWindow("/com/example/computer_store/ManageClients.fxml", "Управление клиентами");
    }

    @FXML
    private void onGenerateReportsClicked() {
        loadWindow("/com/example/computer_store/Reports.fxml", "Составление отчетов");
    }

    private void loadWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить окно: " + title);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
