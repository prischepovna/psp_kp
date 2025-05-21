package com.example.computer_store.server.service;

import com.example.computer_store.server.dao.CategoryDAO;
import com.example.computer_store.server.model.Category;

import java.util.List;
import java.util.stream.Collectors;

public class CategoryService {
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> fetchAllCategories() {
        return categoryDAO.getAllCategories();
    }

    public List<String> fetchAllCategoryNames() {
        List<Category> categories = fetchAllCategories();
        return categories.stream().map(Category::getName).collect(Collectors.toList());
    }

}
