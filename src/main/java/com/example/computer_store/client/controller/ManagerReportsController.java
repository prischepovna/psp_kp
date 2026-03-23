package com.example.computer_store.client.controller;

import com.example.computer_store.server.dao.ReportDAO;
import com.example.computer_store.server.model.SalesReport;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ManagerReportsController {

    @FXML
    private TableView<SalesReport> reportTable;

    @FXML
    private TableColumn<SalesReport, String> categoryColumn;

    @FXML
    private TableColumn<SalesReport, Integer> soldColumn;

    @FXML
    private TableColumn<SalesReport, Double> revenueColumn;

    @FXML
    private BarChart<String, Number> salesChart;

    private final ObservableList<SalesReport> reportData = FXCollections.observableArrayList();
    private final ReportDAO reportDAO = new ReportDAO();

    @FXML
    public void initialize() {
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        soldColumn.setCellValueFactory(new PropertyValueFactory<>("totalSold"));
        revenueColumn.setCellValueFactory(new PropertyValueFactory<>("totalRevenue"));

        List<SalesReport> reports = reportDAO.getSalesReport();
        reportData.setAll(reports);
        reportTable.setItems(reportData);

        loadChart(reports);
    }

    private void loadChart(List<SalesReport> reports) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Продано (шт)");

        for (SalesReport report : reports) {
            series.getData().add(new XYChart.Data<>(report.getCategoryName(), report.getTotalSold()));
        }

        salesChart.getData().add(series);
    }
}
