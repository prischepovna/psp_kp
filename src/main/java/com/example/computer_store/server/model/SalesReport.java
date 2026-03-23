package com.example.computer_store.server.model;

public class SalesReport {
    private String categoryName;
    private int totalSold;
    private double totalRevenue;

    public SalesReport(String categoryName, int totalSold, double totalRevenue) {
        this.categoryName = categoryName;
        this.totalSold = totalSold;
        this.totalRevenue = totalRevenue;
    }

    public String getCategoryName() { return categoryName; }
    public int getTotalSold() { return totalSold; }
    public double getTotalRevenue() { return totalRevenue; }

    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setTotalSold(int totalSold) { this.totalSold = totalSold; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
}
