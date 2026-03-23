package com.example.computer_store.client.controller;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.awt.event.ActionEvent;
import java.io.IOException;

public class StaffMainMenuController {

    @FXML
    public void onViewStoreReviewsClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/ManagerReviews.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Отзывы о магазине");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onViewOrdersClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/ManagerOrders.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Все заказы (Менеджер)");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить окно со списком заказов.");
        }
    }



    @FXML
    private void onManageProductsClicked() {
        loadWindow("/com/example/computer_store/ManageProducts.fxml", "Управление товарами");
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

    @FXML
    private void onViewSalesReportClicked() {
        loadWindow("/com/example/computer_store/ManagerReports.fxml", "Отчёт по продажам");
    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


}
