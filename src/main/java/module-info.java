module com.example.computer_store {
    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;

    // JDBC
    requires java.sql;
    requires mysql.connector.j;

    // Lombok (если используешь аннотации)
    requires static lombok;
    requires java.desktop;

    // Открываем пакеты для FXML и рефлексии (JavaFX)
    opens com.example.computer_store to javafx.fxml;
    opens com.example.computer_store.client.controller to javafx.fxml;
    opens com.example.computer_store.server.dao to javafx.fxml;

    // Для моделей и DTO, которые сериализуются или используются в reflection
    opens com.example.computer_store.server.model to javafx.base;
    opens com.example.computer_store.dto to javafx.base;

    // Добавляем открытие пакета с клиентским приложением для JavaFX runtime
    opens com.example.computer_store.client to javafx.fxml, javafx.graphics;

    // Экспортируем пакеты, чтобы их можно было использовать из других модулей (если нужно)
    exports com.example.computer_store.client.controller;
    exports com.example.computer_store.server.dao;
    exports com.example.computer_store.util;
    exports com.example.computer_store.server.model;
    exports com.example.computer_store.dto;

    // Экспортируем пакет с клиентским приложением, чтобы javafx.graphics мог получить к нему доступ
    exports com.example.computer_store.client;
}
