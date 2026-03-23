package com.example.computer_store.server.service;

import com.example.computer_store.server.dao.OrderDAO;
import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.Order;
import com.example.computer_store.server.model.Product;
import com.example.computer_store.server.model.User;

import java.sql.Connection;
import java.util.List;

public class OrderService {
    private OrderDAO orderDAO;
    private User currentUser;

    public OrderService() {
        this.orderDAO = new OrderDAO();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public List<CartItem> getCartItems() {
        if (currentUser == null) return List.of();
        return orderDAO.getCartItems(currentUser.getId());
    }

    public boolean addToCart(Product product, int quantity) {
        if (currentUser == null) {
            System.err.println("Попытка добавить в корзину без авторизации");
            return false;
        }

        if (product == null) {
            System.err.println("Попытка добавить null продукт");
            return false;
        }

        if (quantity <= 0) {
            System.err.println("Некорректное количество: " + quantity);
            return false;
        }

        System.out.println("Добавляем в корзину: " + product.getName() +
                ", количество: " + quantity +
                ", пользователь: " + currentUser.getUsername());

        return orderDAO.addToCart(currentUser.getId(), product.getId(), quantity);
    }

    public boolean removeFromCart(Product product) {
        if (currentUser == null) return false;
        return orderDAO.removeFromCart(currentUser.getId(), product.getId());
    }

    public boolean updateQuantity(int productId, int quantity) {
        if (currentUser == null) return false;
        return orderDAO.updateCartQuantity(currentUser.getId(), productId, quantity);
    }

    public boolean clearCart() {
        if (currentUser == null) return false;
        return orderDAO.clearCart(currentUser.getId());
    }

    public boolean placeOrder(String paymentMethod, String deliveryMethod, String deliveryDetails) {
        if (currentUser == null) return false;
        List<CartItem> items = orderDAO.getCartItems(currentUser.getId());
        if (items.isEmpty()) return false;

        // Передаём null в параметры, т.к. эти поля не поддерживаются в БД
        boolean success = orderDAO.addOrder(currentUser.getId(), items);
        if (success) {
            orderDAO.clearCart(currentUser.getId()); // очищаем корзину после оформления
        }
        return success;
    }

    public List<Order> getOrdersByUserId(int userId) {
        return orderDAO.getOrdersByUserId(userId);
    }


}