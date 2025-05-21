package com.example.computer_store.client.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import com.example.computer_store.server.model.User;

public class MainMenuController {

    @FXML private Button manageManagersBtn;
    @FXML private Button manageClientsBtn;
    @FXML private Button viewOrdersBtn;
    @FXML private Button processOrdersBtn;
    @FXML private Button manageProductsBtn;
    @FXML private Button catalogManagementBtn;
    @FXML private Button generateReportsBtn;
    @FXML private Button addToCartBtn;
    @FXML private Button compareProductsBtn;
    @FXML private Button orderHistoryBtn;
    @FXML private Button searchProductsBtn;
    @FXML private Button supportRequestBtn;
    @FXML private Button placeOrderBtn;
    @FXML private Button viewProfileBtn;
    @FXML private Button browseCatalogBtn;

    private User user;

    @FXML
    public void initialize() {
        hideAllButtons();
    }

    public void setUser(User user) {
        this.user = user;
        configureUIByRole(user.getRole());
    }

    private void hideAllButtons() {
        manageManagersBtn.setVisible(false);
        manageClientsBtn.setVisible(false);
        viewOrdersBtn.setVisible(false);
        processOrdersBtn.setVisible(false);
        manageProductsBtn.setVisible(false);
        catalogManagementBtn.setVisible(false);
        generateReportsBtn.setVisible(false);
        addToCartBtn.setVisible(false);
        compareProductsBtn.setVisible(false);
        orderHistoryBtn.setVisible(false);
        searchProductsBtn.setVisible(false);
        supportRequestBtn.setVisible(false);
        placeOrderBtn.setVisible(false);
        viewProfileBtn.setVisible(false);
        if (browseCatalogBtn != null) browseCatalogBtn.setVisible(false);
    }

    private void configureUIByRole(String role) {
        hideAllButtons();

        switch (role.toUpperCase()) {
            case "ADMIN":
                manageManagersBtn.setVisible(true);
                manageClientsBtn.setVisible(true);
                generateReportsBtn.setVisible(true);
                break;

            case "STAFF":
                viewProfileBtn.setVisible(true);
                generateReportsBtn.setVisible(true);
                viewOrdersBtn.setVisible(true);
                processOrdersBtn.setVisible(true);
                manageClientsBtn.setVisible(true);
                manageProductsBtn.setVisible(true);
                break;

            case "CLIENT":
                placeOrderBtn.setVisible(true);
                supportRequestBtn.setVisible(true);
                searchProductsBtn.setVisible(true);
                orderHistoryBtn.setVisible(true);
                compareProductsBtn.setVisible(true);
                addToCartBtn.setVisible(true);
                catalogManagementBtn.setVisible(true);
                viewProfileBtn.setVisible(true);
                break;
        }
    }

    private void loadWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();
        } catch (Exception e) {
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

    public void closeCurrentWindow() {
        Stage stage = (Stage) manageManagersBtn.getScene().getWindow();
        stage.close();
    }

    // Заглушки (реализовать при необходимости)
    @FXML private void onManageManagersClicked() {
        loadWindow("/com/example/computer_store/ManageManagers.fxml", "Управление менеджерами");
    }

    @FXML private void onManageClientsClicked() {
        loadWindow("/com/example/computer_store/ManageClients.fxml", "Управление клиентами");
    }

    @FXML private void onGenerateReportsClicked() {
        loadWindow("/com/example/computer_store/Reports.fxml", "Составление отчетов");
    }

    @FXML private void onViewOrdersClicked() {}
    @FXML private void onProcessOrdersClicked() {}
    @FXML private void onManageProductsClicked() {}
    @FXML private void onCatalogManagementClicked() {}
    @FXML private void onAddToCartClicked() {}
    @FXML private void onCompareProductsClicked() {}
    @FXML private void onOrderHistoryClicked() {}
    @FXML private void onSearchProductsClicked() {}
    @FXML private void onSupportRequestClicked() {}
    @FXML private void onPlaceOrderClicked() {}
    @FXML private void onViewProfileClicked() {}
    @FXML private void onBrowseCatalogClicked() {}
}
