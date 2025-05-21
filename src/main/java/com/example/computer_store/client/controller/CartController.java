package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.Product;
import com.example.computer_store.server.service.CartService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class CartController {

    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, String> nameColumn;
    @FXML private TableColumn<CartItem, Double> priceColumn;
    @FXML private TableColumn<CartItem, Integer> quantityColumn;
    @FXML private TableColumn<CartItem, Double> totalPriceColumn;
    @FXML private TableColumn<CartItem, Void> removeColumn;

    @FXML private Label totalSumLabel;

    private final CartService cartService = new CartService();

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().getProduct().getName()));
        priceColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().getProduct().getPrice()));

        // Колонка с Quantity и Spinner
        quantityColumn.setCellFactory(col -> new TableCell<>() {
            private final Spinner<Integer> spinner = new Spinner<>();

            {
                spinner.setEditable(true);
                spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                    if (getTableRow() != null && getTableRow().getItem() != null) {
                        CartItem item = getTableRow().getItem();
                        Product product = item.getProduct();

                        int max = product.getQuantity();
                        if (newVal > max) {
                            spinner.getValueFactory().setValue(max);
                            return;
                        }
                        item.setQuantity(newVal);
                        refreshTotalSum();
                        cartTable.refresh();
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
                    int max = item.getProduct().getQuantity();

                    SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, item.getQuantity());
                    spinner.setValueFactory(valueFactory);
                    setGraphic(spinner);
                }
            }
        });

        totalPriceColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getTotalPrice()));

        // Кнопка удаления
        removeColumn.setCellFactory(col -> new TableCell<>() {
            private final Button deleteButton = new Button("X");

            {
                deleteButton.setOnAction(event -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    cartService.removeProduct(item.getProduct());
                    updateTable();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });

        updateTable();
    }

    private void updateTable() {
        cartTable.setItems(FXCollections.observableArrayList(cartService.getItems()));
        refreshTotalSum();
    }

    private void refreshTotalSum() {
        totalSumLabel.setText(String.format("%.2f", cartService.getTotalPrice()));
    }

    public void setCartService(CartService service) {
        // Чтобы использовать один объект CartService из главного контроллера
        this.cartService.getItems().clear();
        this.cartService.getItems().addAll(service.getItems());
        updateTable();
    }

    @FXML
    private void onCheckoutClicked() {
        // Пока просто заглушка
        System.out.println("Переход к оформлению заказа (реализовать позже)");
    }

    @FXML
    private void onCloseClicked() {
        Stage stage = (Stage) cartTable.getScene().getWindow();
        stage.close();
    }
}
