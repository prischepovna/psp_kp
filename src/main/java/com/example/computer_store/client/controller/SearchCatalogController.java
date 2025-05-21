package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.Product;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SearchCatalogController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> descriptionColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Integer> quantityColumn;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("price"));
        quantityColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("quantity"));

        loadCategories();

        // Обновлять таблицу при изменении критериев
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchProducts());
        categoryComboBox.valueProperty().addListener((obs, oldVal, newVal) -> searchProducts());
        minPriceField.textProperty().addListener((obs, oldVal, newVal) -> searchProducts());
        maxPriceField.textProperty().addListener((obs, oldVal, newVal) -> searchProducts());
    }

    private void loadCategories() {
        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            // Отправляем запрос на получение всех категорий
            out.writeObject(new Request("getCategoryNames", null));
            out.flush();

            // Получаем ответ
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                List<String> categories = (List<String>) response.getData();
                categoryComboBox.setItems(FXCollections.observableArrayList(categories));
            } else {
                System.err.println("Ошибка при получении категорий: " + response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            System.err.println("Не удалось подключиться к серверу.");
        }
    }

    private void searchProducts() {
        String description = searchField.getText().trim();
        String category = categoryComboBox.getValue();
        String minPrice = minPriceField.getText().trim();
        String maxPrice = maxPriceField.getText().trim();

        Map<String, Object> criteria = new HashMap<>();
        if (!description.isEmpty()) criteria.put("description", description);
        if (category != null && !category.isEmpty()) criteria.put("category", category);
        if (!minPrice.isEmpty()) {
            try {
                criteria.put("minPrice", Double.parseDouble(minPrice));
            } catch (NumberFormatException e) {
                System.err.println("Некорректная минимальная цена");
            }
        }
        if (!maxPrice.isEmpty()) {
            try {
                criteria.put("maxPrice", Double.parseDouble(maxPrice));
            } catch (NumberFormatException e) {
                System.err.println("Некорректная максимальная цена");
            }
        }

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("searchProducts", criteria));
            out.flush();

            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                List<Product> products = (List<Product>) response.getData();
                productTable.setItems(FXCollections.observableArrayList(products));
            } else {
                System.err.println("Ошибка при поиске продуктов: " + response.getMessage());
                productTable.setItems(FXCollections.observableArrayList());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            System.err.println("Ошибка подключения или обработки поиска.");
        }
    }


    @FXML
    private void onClearFiltersClicked() {
        searchField.clear();
        categoryComboBox.getSelectionModel().clearSelection();
        minPriceField.clear();
        maxPriceField.clear();
        productTable.setItems(FXCollections.observableArrayList());
    }
}