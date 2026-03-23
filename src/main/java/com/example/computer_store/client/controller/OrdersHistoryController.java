package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.Order;
import com.example.computer_store.server.model.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class OrdersHistoryController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> statusColumn;
    // Можно добавить другие колонки, например, id заказа
    @FXML private TableColumn<Order, Integer> idColumn;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadOrders();
    }

    private void loadOrders() {
        new Thread(() -> {
            try (Socket socket = new Socket("localhost", 7777);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                out.writeObject(new Request("getOrdersByUserId", currentUser.getId(), currentUser));
                out.flush();

                Response response = (Response) in.readObject();

                if (response.isSuccess()) {
                    List<Order> orders = (List<Order>) response.getData();

                    Platform.runLater(() -> {
                        ordersTable.setItems(FXCollections.observableArrayList(orders));
                    });
                } else {
                    // Можно показать алерт об ошибке
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void initialize() {
        // Инициализация колонок только для тех полей, которые реально отображаем
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
    }
}
