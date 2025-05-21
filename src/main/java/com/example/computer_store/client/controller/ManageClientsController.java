package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.User;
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

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ManageClientsController {

    @FXML private TableView<User> clientsTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> nameColumn;
    @FXML private TableColumn<User, String> phoneColumn;

    private final ObservableList<User> clientList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        loadClientsFromServer();
    }

    private void loadClientsFromServer() {
        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("getUsersByRole", "CLIENT"));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                List<User> users = (List<User>) response.getData();
                clientList.setAll(users);
                clientsTable.setItems(clientList);
            } else {
                showAlert("Ошибка загрузки", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    @FXML
    private void onAddClient() {
        User newUser = showAddClientForm();
        if (newUser != null) {
            try (
                    Socket socket = new Socket("localhost", 7777);
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                out.writeObject(new Request("addClient", newUser));
                Response response = (Response) in.readObject();

                if (response.isSuccess()) {

                    loadClientsFromServer();
                } else {
                    showAlert("Ошибка добавления", response.getMessage());
                }
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
            }
        }
    }

    @FXML
    private void onEditClient() {
        User selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Выбор клиента", "Выберите клиента для редактирования.");
            return;
        }

        User updatedUser = showEditClientForm(selected);
        if (updatedUser != null) {
            try (
                    Socket socket = new Socket("localhost", 7777);
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                out.writeObject(new Request("updateClient", updatedUser));
                Response response = (Response) in.readObject();

                if (response.isSuccess()) {

                    loadClientsFromServer();
                } else {
                    showAlert("Ошибка обновления", response.getMessage());
                }
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
            }
        }
    }

    @FXML
    private void onDeleteClient() {
        User selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Выбор клиента", "Выберите клиента для удаления.");
            return;
        }

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("deleteClient", selected.getId()));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                clientList.remove(selected);
            } else {
                showAlert("Ошибка удаления", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    private User showAddClientForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/AddClientForm.fxml"));
            Parent root = loader.load();

            AddClientFormController controller = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Добавить клиента");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            return controller.getUser();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму добавления.");
            return null;
        }
    }

    private User showEditClientForm(User existingUser) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/EditClientForm.fxml"));
            Parent root = loader.load();

            EditClientFormController controller = loader.getController();
            controller.setUser(existingUser);

            Stage stage = new Stage();
            stage.setTitle("Редактировать клиента");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            return controller.getUser();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму редактирования.");
            return null;
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
