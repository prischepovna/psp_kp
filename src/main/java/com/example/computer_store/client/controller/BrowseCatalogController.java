package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.Product;
import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class BrowseCatalogController {

    @FXML
    private TableView<Product> productTable;
    @FXML
    private TableColumn<Product, String> nameColumn;
    @FXML
    private TableColumn<Product, String> descriptionColumn;
    @FXML
    private TableColumn<Product, Double> priceColumn;
    @FXML
    private TableColumn<Product, Integer> quantityColumn;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        loadProducts();
    }

    private void loadProducts() {
        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            // Отправляем запрос на получение всех продуктов
            out.writeObject(new Request("getAllProducts", null));
            out.flush();

            // Получаем ответ
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                List<Product> products = (List<Product>) response.getData();
                productTable.setItems(FXCollections.observableArrayList(products));
            } else {
                System.err.println("Ошибка при получении продуктов: " + response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            System.err.println("Не удалось подключиться к серверу.");
        }
    }

}
