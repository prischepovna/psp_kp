package com.example.computer_store.client.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

public class ReportsController {

    @FXML private TextArea reportArea;

    @FXML
    private void onGenerateReport() {
        reportArea.setText("Пример отчета:\n - Кол-во заказов: 123\n - Выручка: 1 000 000 руб.");
    }
}
