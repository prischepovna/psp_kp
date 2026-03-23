package com.example.computer_store.client.controller;

import com.example.computer_store.server.dao.StoreReviewDAO;
import com.example.computer_store.server.model.StoreReview;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ManagerReviewsController {

    @FXML
    private TableView<StoreReview> reviewTable;

    @FXML
    private TableColumn<StoreReview, String> nameColumn;

    @FXML
    private TableColumn<StoreReview, String> reviewColumn;

    private final StoreReviewDAO storeReviewDAO = new StoreReviewDAO();
    private final ObservableList<StoreReview> reviewData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        reviewColumn.setCellValueFactory(new PropertyValueFactory<>("message"));  // исправлено здесь

        loadReviews();
    }

    private void loadReviews() {
        List<StoreReview> reviews = storeReviewDAO.getAllReviews();
        reviewData.setAll(reviews);
        reviewTable.setItems(reviewData);
    }
}
