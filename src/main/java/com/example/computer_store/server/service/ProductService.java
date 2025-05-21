package com.example.computer_store.server.service;

import com.example.computer_store.server.dao.ProductDAO;
import com.example.computer_store.server.model.Product;

import java.util.List;

public class ProductService {
    private final ProductDAO productDAO = new ProductDAO();

    public List<Product> fetchAllProducts() {
        return productDAO.getAllProducts();
    }

    public void addProduct(Product product) {
        productDAO.addProduct(product);
    }

    public void updateProduct(Product product) {
        productDAO.updateProduct(product);
    }

    public void deleteProduct(int productId) {
        productDAO.deleteProduct(productId);
    }

    public List<Product> searchProducts(String description, String category, Double minPrice, Double maxPrice) {
        return productDAO.searchProducts(description, category, minPrice, maxPrice);
    }

    public List<String> getAllCategoryNames() {
        return productDAO.getCategoryNames();
    }

    public Product getProductById(int id) {
        return fetchAllProducts().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }







}
