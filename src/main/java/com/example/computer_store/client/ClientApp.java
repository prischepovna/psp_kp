package com.example.computer_store.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        var fxmlLocation = getClass().getResource("/com/example/computer_store/start.fxml");
        if (fxmlLocation == null) {
            throw new RuntimeException("FXML файл не найден по пути /com/example/computer_store/start.fxml");
        }
        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        Parent root = loader.load();

        primaryStage.setTitle("TECHSTORE - Добро пожаловать");
        primaryStage.setScene(new Scene(root));
        primaryStage.setResizable(false);
        primaryStage.show();
    }


    public static void main(String[] args) {
        launch(args);  // Запускает JavaFX приложение
    }
}
