package com.example.computer_store.server.dao;

import com.example.computer_store.server.model.SalesReport;
import com.example.computer_store.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public List<SalesReport> getSalesReport() {
        List<SalesReport> reports = new ArrayList<>();
        String sql = """
            SELECT 
                c.name AS category_name,
                SUM(oi.quantity) AS total_sold,
                ROUND(SUM(oi.quantity * oi.price), 2) AS total_revenue
            FROM order_items oi
            JOIN products p ON oi.product_id = p.id
            JOIN categories c ON p.category_id = c.id
            GROUP BY c.name
            ORDER BY total_revenue DESC
            """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reports.add(new SalesReport(
                        rs.getString("category_name"),
                        rs.getInt("total_sold"),
                        rs.getDouble("total_revenue")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace(); // или логгер
        }

        return reports;
    }
}
