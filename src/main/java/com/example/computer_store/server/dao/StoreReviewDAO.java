package com.example.computer_store.server.dao;

import com.example.computer_store.server.model.StoreReview;
import com.example.computer_store.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StoreReviewDAO {
    public void addReview(StoreReview review) {
        String sql = "INSERT INTO store_reviews (name, message) VALUES (?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, review.getName());
            stmt.setString(2, review.getMessage());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<StoreReview> getAllReviews() {
        List<StoreReview> reviews = new ArrayList<>();
        String sql = "SELECT name, message FROM store_reviews ORDER BY id DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                StoreReview review = new StoreReview(
                        rs.getString("name"),
                        rs.getString("message")

                );
                reviews.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

}
