package com.example.computer_store.client.controller;

import com.example.computer_store.server.dao.OrderDAO;
import com.example.computer_store.server.dao.UserDAO;
import com.example.computer_store.server.model.Order;
import com.example.computer_store.server.model.User;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class ManagerOrdersController {

    @FXML
    private TableView<Order> ordersTable;

    @FXML
    private TableColumn<Order, Integer> orderIdColumn;

    @FXML
    private TableColumn<Order, String> orderUserColumn;

    @FXML
    private TableColumn<Order, String> orderStatusColumn;

    private OrderDAO orderDAO = new OrderDAO();

    private final ObservableList<Order> ordersData = FXCollections.observableArrayList();

    private final ObservableList<String> statuses = FXCollections.observableArrayList(
            "PENDING", "PROCESSING", "SHIPPED", "CANCELLED"
    );

    @FXML
    public void initialize() {
        orderIdColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        orderUserColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUser().getUsername()));

        // Колонка со статусом и ComboBox
        orderStatusColumn.setCellFactory(col -> new TableCell<Order, String>() {
            private final ComboBox<String> comboBox = new ComboBox<>(statuses);

            {
                comboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                    if (newVal != null && getTableRow() != null && getTableRow().getItem() != null) {
                        Order order = getTableRow().getItem();
                        order.setStatus(newVal);
                        orderDAO.updateOrderStatus(order.getId(), newVal);
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    comboBox.setValue(item);
                    setGraphic(comboBox);
                }
            }
        });

        orderStatusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        loadOrders();
    }

    private void loadOrders() {
        List<Order> orders = orderDAO.getAllOrders();
        ordersData.setAll(orders);
        ordersTable.setItems(ordersData);
    }
}
