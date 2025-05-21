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

public class ManageManagersController {

    @FXML private TableView<User> managersTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> emailColumn;

    private ObservableList<User> managerList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        loadManagersFromServer();
    }

    private void loadManagersFromServer() {
        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("getUsersByRole", "STAFF"));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                List<User> users = (List<User>) response.getData();
                managerList.setAll(users);
                managersTable.setItems(managerList);
            } else {
                showAlert("Ошибка загрузки", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    @FXML
    private void onAddManager() {
        User newUser = showAddManagerForm();
        if (newUser != null) {
            try (
                    Socket socket = new Socket("localhost", 7777);
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                out.writeObject(new Request("addStaff", newUser));
                Response response = (Response) in.readObject();

                if (response.isSuccess()) {
                    managerList.add(newUser);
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
    private void onEditManager() {
        User selected = managersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Выбор менеджера", "Выберите менеджера для редактирования.");
            return;
        }

        User updatedUser = showEditManagerForm(selected);
        if (updatedUser != null) {
            try (
                    Socket socket = new Socket("localhost", 7777);
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                out.writeObject(new Request("updateStaff", updatedUser));
                Response response = (Response) in.readObject();

                if (response.isSuccess()) {
                    int index = managerList.indexOf(selected);
                    managerList.set(index, updatedUser);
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
    private void onDeleteManager() {
        User selected = managersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Выбор менеджера", "Выберите менеджера для удаления.");
            return;
        }

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            out.writeObject(new Request("deleteStaff", selected.getId()));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                managerList.remove(selected);
            } else {
                showAlert("Ошибка удаления", response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.");
        }
    }

    private User showAddManagerForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/AddManagerForm.fxml"));
            Parent root = loader.load();

            AddManagerFormController controller = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Добавить пользователя");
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

    private User showEditManagerForm(User existingUser) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/computer_store/EditManagerForm.fxml"));
            Parent root = loader.load();

            EditManagerFormController controller = loader.getController();
            controller.setUser(existingUser);

            Stage stage = new Stage();
            stage.setTitle("Редактировать пользователя");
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
