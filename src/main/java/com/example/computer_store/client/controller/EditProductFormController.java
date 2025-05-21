package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.Category;
import com.example.computer_store.server.model.Product;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class EditProductFormController {

    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;
    @FXML private TextField priceField;
    @FXML private TextField quantityField;
    @FXML private ComboBox<Category> categoryComboBox;

    private Product product;

    public void setCategories(List<Category> categories) {
        categoryComboBox.setItems(FXCollections.observableArrayList(categories));
    }

    public void setProduct(Product original) {
        this.product = new Product();
        product.setId(original.getId());
        product.setName(original.getName());
        product.setDescription(original.getDescription());
        product.setPrice(original.getPrice());
        product.setQuantity(original.getQuantity());

        product.setCategory(original.getCategory());

        nameField.setText(original.getName());
        descriptionField.setText(original.getDescription());
        priceField.setText(String.valueOf(original.getPrice()));
        quantityField.setText(String.valueOf(original.getQuantity()));
        categoryComboBox.setValue(original.getCategory());
    }

    public Product getProduct() {
        return product;
    }

    @FXML
    private void onSave() {
        try {
            product.setDescription(descriptionField.getText());
            product.setPrice(Double.parseDouble(priceField.getText()));
            product.setQuantity(Integer.parseInt(quantityField.getText()));
            product.setCategory(categoryComboBox.getValue());  // обновляем категорию!
            ((Stage) priceField.getScene().getWindow()).close();
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Неверный формат цены или количества.");
        }
    }


    @FXML
    private void onCancel() {
        product = null;
        ((Stage) priceField.getScene().getWindow()).close();
    }




    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
