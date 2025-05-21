package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.Category;
import com.example.computer_store.server.model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ManageProductsController {

    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> descriptionColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Integer> quantityColumn;
    @FXML private TableColumn<Product, String> categoryColumn;

    private ObservableList<Product> productList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("categoryName"));

        loadProductsFromServer();
    }

    private void loadProductsFromServer() {
        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("getAllProducts", null));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                List<Product> products = (List<Product>) response.getData();
                productList.setAll(products);
                productTable.setItems(productList);
            } else {
                showAlert("Ошибка загрузки", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    @FXML
    private void onAddClicked() {
        Product newProduct = showAddProductForm();
        if (newProduct == null) return;

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("addProduct", newProduct));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                loadProductsFromServer();
            } else {
                showAlert("Ошибка добавления", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    @FXML
    private void onEditClicked() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите товар для редактирования.");
            return;
        }

        Product updatedProduct = showEditProductForm(selected);
        if (updatedProduct == null) return;

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("updateProduct", updatedProduct));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                loadProductsFromServer();
            } else {
                showAlert("Ошибка обновления", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    @FXML
    private void onDeleteClicked() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите товар для удаления.");
            return;
        }

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("deleteProduct", selected.getId()));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                loadProductsFromServer();
            } else {
                showAlert("Ошибка удаления", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    private Product showAddProductForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/AddProductForm.fxml"));
            Parent root = loader.load();

            AddProductFormController controller = loader.getController();

            List<Category> categories = loadCategoriesFromServer();

            if (categories.isEmpty()) {
                showAlert("Ошибка", "Список категорий пуст. Проверьте соединение с сервером.");
                return null;
            }

            controller.setCategories(categories);

            Product newProduct = new Product();
            controller.setProduct(newProduct);

            Stage stage = new Stage();
            stage.setTitle("Добавить товар");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            return controller.getProduct();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму добавления товара");
            return null;
        }
    }

    private Product showEditProductForm(Product existingProduct) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/EditProductForm.fxml"));
            Parent root = loader.load();

            EditProductFormController controller = loader.getController();

            List<Category> categories = loadCategoriesFromServer();

            if (categories.isEmpty()) {
                showAlert("Ошибка", "Список категорий пуст. Проверьте соединение с сервером.");
                return null;
            }

            controller.setCategories(categories);
            controller.setProduct(existingProduct);

            Stage stage = new Stage();
            stage.setTitle("Редактировать товар");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            return controller.getProduct();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму редактирования товара");
            return null;
        }
    }


    private List<Category> loadCategoriesFromServer() {
        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("getAllCategories", null));  // команда на сервер
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                return (List<Category>) response.getData();
            } else {
                showAlert("Ошибка загрузки категорий", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
        return List.of();  // пустой список, если что-то пошло не так
    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
