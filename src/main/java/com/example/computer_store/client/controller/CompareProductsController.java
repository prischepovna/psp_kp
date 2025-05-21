package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.Product;
import com.example.computer_store.server.model.Category;
import com.example.computer_store.server.service.CategoryService;
import com.example.computer_store.server.service.ProductService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;

public class CompareProductsController {

    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ComboBox<Product> productComboBox1;
    @FXML private ComboBox<Product> productComboBox2;
    @FXML private VBox productBox1;
    @FXML private VBox productBox2;
    @FXML private Label resultLabel;

    private final CategoryService categoryService = new CategoryService();
    private final ProductService productService = new ProductService();

    @FXML
    public void initialize() {
        categoryComboBox.getItems().addAll(categoryService.fetchAllCategoryNames());
    }

    @FXML
    private void onCategorySelected() {
        String selectedCategory = categoryComboBox.getValue();
        List<Product> products = productService.searchProducts(null, selectedCategory, null, null);

        productComboBox1.getItems().setAll(products);
        productComboBox2.getItems().setAll(products);

        configureProductComboBox(productComboBox1);
        configureProductComboBox(productComboBox2);

        // Очистка прошлых сравнений
        productBox1.setStyle("");
        productBox2.setStyle("");
        resultLabel.setText("");
    }

    @FXML
    private void onCompare() {
        Product p1 = productComboBox1.getValue();
        Product p2 = productComboBox2.getValue();

        if (p1 == null || p2 == null) return;

        displayProductDetails(productBox1, p1);
        displayProductDetails(productBox2, p2);

        productBox1.setStyle("");
        productBox2.setStyle("");

        if (p1.getPrice() < p2.getPrice()) {
            productBox1.setStyle("-fx-border-color: green; -fx-border-width: 2;");
            resultLabel.setText("Выгоднее Товар 1");
        } else if (p2.getPrice() < p1.getPrice()) {
            productBox2.setStyle("-fx-border-color: green; -fx-border-width: 2;");
            resultLabel.setText("Выгоднее Товар 2");
        } else {
            resultLabel.setText("Товары одинаковы по стоимости");
        }
    }

    private void displayProductDetails(VBox box, Product product) {
        box.getChildren().clear();

        Label name = new Label("Название: " + product.getName());
        Label desc = new Label("Описание: " + product.getDescription());
        Label price = new Label("Цена: " + product.getPrice() + "BYN");

        box.getChildren().addAll(name, desc, price);
    }

    private void configureProductComboBox(ComboBox<Product> comboBox) {
        comboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getPrice() + "BYN)");
                }
            }
        });

        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getPrice() + "BYN)");
                }
            }
        });
    }
}
