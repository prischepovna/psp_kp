package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.User;
import com.example.computer_store.server.service.CartService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class ClientMainMenuController implements UserReceiver {

    private CartService cartService = new CartService();
    private User currentUser;
    private List<CartItem> cartItems;

    @Override
    public void setUser(User user) {
        this.currentUser = user;
    }

    @FXML
    private void onViewProfileClicked() {
        if (currentUser == null) {
            showAlert("Ошибка", "Пользователь не авторизован");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/ProfileView.fxml"));
            Parent root = loader.load();

            ProfileController profileController = loader.getController();
            profileController.setUser(currentUser);  // передаем пользователя дальше

            Stage stage = new Stage();
            stage.setTitle("Профиль пользователя");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить профиль пользователя.");
        }
    }

    @FXML
    private void onPlaceOrderClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/OrderDialog.fxml"));
            Parent root = loader.load();

            OrderDialogController controller = loader.getController();
            controller.setUserAndCart(currentUser, cartItems);

            Stage stage = new Stage();
            stage.setTitle("Оформление заказа");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showAlert("Ошибка", "Не удалось открыть окно оформления заказа: " + e.getMessage());
        }

    }

    @FXML
    private void onAddToCartClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/Cart.fxml"));
            Parent root = loader.load();

            CartController cartController = loader.getController();
            cartController.setCurrentUser(currentUser);

            Stage stage = new Stage();
            stage.setTitle("Поиск товаров");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить окно поиска товаров.");
        }


    }

    @FXML
    private void onCompareProductsClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/CompareProducts.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Сравнение товаров");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить окно сравнения товаров.");
        }
    }


    @FXML
    private void onOrderHistoryClicked() {
        if (currentUser == null) {
            showAlert("Ошибка", "Пользователь не авторизован");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/OrdersHistory.fxml"));
            Parent root = loader.load();

            OrdersHistoryController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Stage stage = new Stage();
            stage.setTitle("История заказов");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить историю заказов.");
        }
    }

    @FXML
    private void onSearchProductsClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/SearchCatalog.fxml"));
            Parent root = loader.load();

            SearchCatalogController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Stage stage = new Stage();
            stage.setTitle("Поиск товаров");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить окно поиска товаров.");
        }
    }


    @FXML
    private void onSupportRequestClicked() {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/StoreReview.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Оставить отзыв");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить окно отзыва.");
        }
    }

    @FXML
    private void onBrowseCatalogClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/BrowseCatalogView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Каталог товаров");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить каталог товаров.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
