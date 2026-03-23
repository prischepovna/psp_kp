package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.Product;
import com.example.computer_store.server.model.User;
import com.example.computer_store.server.service.CartService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;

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
    @FXML private TableColumn<Product, Boolean> inCartColumn;

    private CartService cartService = new CartService();
    private final Map<Integer, Product> productMap = new HashMap<>();
    private User currentUser = new User();

    @FXML
    public void initialize() {
        // Инициализация колонок таблицы
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        // Настройка колонки с чекбоксами
        inCartColumn.setCellValueFactory(cellData -> cellData.getValue().inCartProperty());
        inCartColumn.setCellFactory(column -> new TableCell<Product, Boolean>() {
            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setOnAction(event -> {
                    Product product = getTableView().getItems().get(getIndex());
                    if (product != null) {
                        boolean newValue = checkBox.isSelected();
                        System.out.println("Чекбокс изменен: " + product.getName() + " -> " + newValue);
                        product.setInCart(newValue);
                        updateCartOnServer(product, newValue);
                    }
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Product product = (Product) getTableRow().getItem();
                    checkBox.setSelected(product.isInCart());
                    setGraphic(checkBox);
                }
            }
        });
        productTable.setEditable(true);
        loadCategories();

        // Обработчики изменений фильтров
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchProducts());
        categoryComboBox.valueProperty().addListener((obs, oldVal, newVal) -> searchProducts());
        minPriceField.textProperty().addListener((obs, oldVal, newVal) -> searchProducts());
        maxPriceField.textProperty().addListener((obs, oldVal, newVal) -> searchProducts());
    }

    private void updateCartOnServer(Product product, boolean isSelected) {
        new Thread(() -> {
            try (Socket socket = new Socket("localhost", 7777);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                System.out.println("Отправка запроса на сервер: " +
                        (isSelected ? "добавить в корзину" : "удалить из корзины"));

                if (isSelected) {
                    Map<String, Object> data = new HashMap<>();
                    data.put("productId", product.getId());
                    data.put("quantity", 1);
                    out.writeObject(new Request("addToCart", data, currentUser));
                } else {
                    out.writeObject(new Request("removeFromCart", product.getId(), currentUser));
                }
                out.flush();

                Response response = (Response) in.readObject();
                if (response.isSuccess()) {
                    System.out.println("Операция с корзиной выполнена успешно");
                } else {
                    System.err.println("Ошибка при обновлении корзины: " + response.getMessage());
                    Platform.runLater(() -> {
                        product.setInCart(!isSelected); // Откат состояния при ошибке
                        productTable.refresh();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    product.setInCart(!isSelected); // Откат состояния при ошибке
                    productTable.refresh();
                });
            }
        }).start();
    }

    private void loadCategories() {
        try (Socket socket = new Socket("localhost", 7777);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject(new Request("getCategoryNames", currentUser));
            out.flush();

            Response response = (Response) in.readObject();
            if (response.isSuccess()) {
                Platform.runLater(() -> {
                    categoryComboBox.setItems(FXCollections.observableArrayList(
                            (List<String>) response.getData()));
                });
            } else {
                System.err.println("Ошибка при загрузке категорий: " + response.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Не удалось подключиться к серверу для загрузки категорий");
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

        new Thread(() -> {
            try (Socket socket = new Socket("localhost", 7777);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                out.writeObject(new Request("searchProducts", criteria));
                out.flush();

                Response response = (Response) in.readObject();
                if (response.isSuccess()) {
                    List<Product> products = (List<Product>) response.getData();

                    // Загрузка корзины пользователя
                    if (currentUser != null) {
                        out.writeObject(new Request("getCart", currentUser));
                        out.flush();
                        Response cartResponse = (Response) in.readObject();

                        if (cartResponse.isSuccess()) {
                            List<CartItem> cartItems = (List<CartItem>) cartResponse.getData();
                            for (Product product : products) {
                                boolean isInCart = cartItems.stream()
                                        .anyMatch(item -> item.getProduct().getId() == product.getId());
                                product.setInCart(isInCart);
                            }
                        }
                    }

                    Platform.runLater(() -> {
                        productTable.setItems(FXCollections.observableArrayList(products));
                        System.out.println("Загружено товаров: " + products.size());
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() ->
                        System.err.println("Ошибка при поиске товаров"));
            }
        }).start();
    }

    @FXML
    private void onClearFiltersClicked() {
        searchField.clear();
        categoryComboBox.getSelectionModel().clearSelection();
        minPriceField.clear();
        maxPriceField.clear();
        productTable.setItems(FXCollections.observableArrayList());
    }

    // Установка текущего пользователя
    public void setCurrentUser(User user) {
        this.currentUser = user;
        System.out.println("Текущий пользователь установлен: " +
                (user != null ? user.getUsername() : "null"));
    }
}