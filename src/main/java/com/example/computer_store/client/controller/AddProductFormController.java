package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.Category;
import com.example.computer_store.server.model.Product;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class AddProductFormController {

    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;
    @FXML private TextField priceField;
    @FXML private TextField quantityField;
    @FXML private ComboBox<Category> categoryComboBox;

    private Product product;

    public void setCategories(List<Category> categories) {
        categoryComboBox.setItems(FXCollections.observableArrayList(categories));
    }

    public Product getProduct() {
        return product;
    }

    @FXML
    private void onCancel() {
        product = null;
        ((Stage) nameField.getScene().getWindow()).close();
    }

    @FXML
    private void onSave() {
        try {
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());
            Category category = categoryComboBox.getValue();

            if (nameField.getText().isEmpty() || category == null) {
                showAlert("Ошибка", "Заполните обязательные поля.");
                return;
            }

            product = new Product();
            product.setName(nameField.getText());
            product.setDescription(descriptionField.getText());
            product.setPrice(price);
            product.setQuantity(quantity);
            product.setCategory(category);

            ((Stage) nameField.getScene().getWindow()).close();

        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Неверный формат цены или количества.");
        }
    }

    public void setProduct(Product product) {
        this.product = product;

        if (product != null) {
            nameField.setText(product.getName());
            descriptionField.setText(product.getDescription());
            priceField.setText(String.valueOf(product.getPrice()));
            quantityField.setText(String.valueOf(product.getQuantity()));
            if (product.getCategory() != null) {
                categoryComboBox.setValue(product.getCategory());
            }
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
