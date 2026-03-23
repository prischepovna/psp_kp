package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.Order;
import com.example.computer_store.server.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class OrderDialogController {

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> paymentComboBox;
    @FXML private ComboBox<String> deliveryComboBox;
    @FXML private TextField postalCodeField;
    @FXML private TextField addressField;
    @FXML private Button confirmButton;

    private User currentUser;
    private List<CartItem> cartItems;

    public void setUserAndCart(User user, List<CartItem> cart) {
        this.currentUser = user;
        this.cartItems = cart;

        nameField.setText(user.getFullName());
        phoneField.setText(user.getPhone());
        emailField.setText(user.getEmail());

        paymentComboBox.setItems(FXCollections.observableArrayList("Наличные", "Карта"));
        deliveryComboBox.setItems(FXCollections.observableArrayList("Самовывоз из г. Минск", "По почте", "Курьер домой"));

        // Обработчик изменения способа доставки
        deliveryComboBox.setOnAction(e -> updateDeliveryFields());
    }

    private void updateDeliveryFields() {
        String method = deliveryComboBox.getValue();
        postalCodeField.setVisible("По почте".equals(method));
        addressField.setVisible("Курьер домой".equals(method));
    }

    @FXML
    private void onConfirmOrder() {
        String payment = paymentComboBox.getValue();
        String delivery = deliveryComboBox.getValue();
        String address = "";

        if (delivery == null || payment == null) {
            showAlert("Ошибка", "Выберите способ оплаты и доставки.");
            return;
        }

        switch (delivery) {
            case "По почте" -> {
                if (postalCodeField.getText().isBlank()) {
                    showAlert("Ошибка", "Введите почтовый индекс.");
                    return;
                }
                address = "Индекс: " + postalCodeField.getText();
            }
            case "Курьер домой" -> {
                if (addressField.getText().isBlank()) {
                    showAlert("Ошибка", "Введите адрес.");
                    return;
                }
                address = "Адрес: " + addressField.getText();
            }
            case "Самовывоз из г. Минск" -> address = "Самовывоз (Минск)";
        }

        try (Socket socket = new Socket("localhost", 7777);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            // Лог пользователя перед отправкой заказа
            System.out.println("CurrentUser in client: " + currentUser.getUsername() + ", ID: " + currentUser.getId());

            Order order = new Order(currentUser, new ArrayList<>(cartItems), payment, delivery, address, "в ожидании");

            out.writeObject(new Request("placeOrder", order, currentUser));
            out.flush();

            Response response = (Response) in.readObject();
            if (response.isSuccess()) {
                showAlert("Успех", "Заказ оформлен!");
                ((Stage) confirmButton.getScene().getWindow()).close();
            } else {
                showAlert("Ошибка", response.getMessage());
            }
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось отправить заказ: " + e.getMessage());
        }
    }




    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
