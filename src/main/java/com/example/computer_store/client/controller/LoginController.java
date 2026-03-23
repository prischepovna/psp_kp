package com.example.computer_store.client.controller;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import static com.example.computer_store.util.PasswordUtil.hashPassword;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;

    @FXML
    public void initialize() {

    }

    @FXML
    private void onLoginButtonClick() {
        String username = loginField.getText();
        String password = passwordField.getText();
        String role = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            showAlert("Ошибка", "Заполните все поля.");
            return;
        }

        try (
                Socket socket = new Socket("localhost", 7777);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(hashPassword(password));
            user.setRole(role);

            out.writeObject(new Request("login", user));
            Response response = (Response) in.readObject();

            if (response.isSuccess()) {
                User loggedInUser = (User) response.getData();

                String fxmlPath;
                switch (loggedInUser.getRole().toUpperCase()) {
                    case "ADMIN":
                        fxmlPath = "/com/example/computer_store/AdminMainMenu.fxml";
                        break;
                    case "STAFF":
                        fxmlPath = "/com/example/computer_store/StaffMainMenu.fxml";
                        break;
                    case "CLIENT":
                        fxmlPath = "/com/example/computer_store/ClientMainMenu.fxml";
                        break;
                    default:
                        showAlert("Ошибка", "Неизвестная роль пользователя.");
                        return;
                }

                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                Parent root = loader.load();

                // Пробуем вызвать setUser, если контроллер его поддерживает
                Object controller = loader.getController();
                if (controller instanceof UserReceiver) {
                    ((UserReceiver) controller).setUser(loggedInUser);
                }

                Stage stage = new Stage();
                stage.setTitle("Главное меню");
                stage.setScene(new Scene(root));
                stage.show();

                ((Stage) loginField.getScene().getWindow()).close();
            } else {
                showAlert("Ошибка", "Неверный логин, пароль или роль.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Ошибка подключения к серверу.");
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
