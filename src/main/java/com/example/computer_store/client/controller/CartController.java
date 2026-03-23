package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.Product;
import com.example.computer_store.server.model.User;
import com.example.computer_store.server.service.CartService;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartController {

    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, String> nameColumn;
    @FXML private TableColumn<CartItem, Double> priceColumn;
    @FXML private TableColumn<CartItem, Integer> quantityColumn;
    @FXML private TableColumn<CartItem, Double> totalPriceColumn;
    @FXML private TableColumn<CartItem, Void> removeColumn;

    @FXML private Label totalSumLabel;

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private User currentUser;

    @FXML
    public void initialize() {
        setupTableColumns();
        cartTable.setItems(cartItems);
        loadCartFromServer();
    }

    private void setupTableColumns() {
        nameColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getProduct().getName()));

        priceColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getProduct().getPrice()));

        quantityColumn.setCellFactory(col -> new TableCell<>() {
            private final Spinner<Integer> spinner = new Spinner<>(1, 100, 1);

            {
                spinner.setEditable(true);
                spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                    CartItem item = getTableRow().getItem();
                    if (item != null && newVal != null) {
                        item.setQuantity(newVal);
                        updateTotalSum();
                        updateItemQuantity(item);
                    }
                });
            }

            @Override
            protected void updateItem(Integer quantity, boolean empty) {
                super.updateItem(quantity, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    CartItem item = getTableRow().getItem();
                    spinner.getValueFactory().setValue(item.getQuantity());
                    setGraphic(spinner);
                }
            }
        });

        totalPriceColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getTotalPrice()));

        removeColumn.setCellFactory(col -> new TableCell<>() {
            private final Button deleteButton = new Button("X");

            {
                deleteButton.setOnAction(event -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    removeFromCart(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
    }

    private void loadCartFromServer() {
        new Thread(() -> {
            try (Socket socket = new Socket("localhost", 7777);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {


                out.writeObject(new Request("getCart", currentUser));
                out.flush();

                Response response = (Response) in.readObject();
                if (response.isSuccess()) {
                    List<CartItem> items = (List<CartItem>) response.getData();
                    // Оборачиваем обновления UI в Platform.runLater()
                    Platform.runLater(() -> {
                        cartItems.setAll(items);
                        updateTotalSum();
                    });
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось загрузить корзину: " + e.getMessage());
            }
        }).start();
    }

    private void updateItemQuantity(CartItem item) {
        new Thread(() -> {
            try (Socket socket = new Socket("localhost", 7777);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Map<String, Object> data = new HashMap<>();
                data.put("userId", currentUser);
                data.put("productId", item.getProduct().getId());
                data.put("quantity", item.getQuantity());

                out.writeObject(new Request("updateCartQuantity", data));
                out.flush();

                Response response = (Response) in.readObject();
                if (!response.isSuccess()) {
                    showAlert("Ошибка", response.getMessage());
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось обновить количество: " + e.getMessage());
            }
        }).start();
    }

    private void removeFromCart(CartItem item) {
        new Thread(() -> {
            try (Socket socket = new Socket("localhost", 7777);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                out.writeObject(new Request("removeFromCart", item.getProduct().getId(), currentUser));
                out.flush();

                Response response = (Response) in.readObject();
                if (response.isSuccess()) {
                    // Оборачиваем обновления UI в Platform.runLater()
                    Platform.runLater(() -> {
                        cartItems.remove(item);
                        updateTotalSum();
                    });
                } else {
                    showAlert("Ошибка", response.getMessage());
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось удалить товар: " + e.getMessage());
            }
        }).start();
    }

    private void updateTotalSum() {
        double total = cartItems.stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
        totalSumLabel.setText(String.format("%.2f", total));
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadCartFromServer();
    }

    @FXML
    private void onCheckoutClicked() {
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
    private void onCloseClicked() {
        ((Stage) cartTable.getScene().getWindow()).close();
    }
}