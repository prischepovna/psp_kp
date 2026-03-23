package com.example.computer_store.server.model;

import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {
    private int id;  // добавляем поле id заказа
    private User user;
    private List<CartItem> items;
    private String paymentMethod;
    private String deliveryMethod;
    private String deliveryDetails;
    private String status;

    // Пустой конструктор — важен для ORM, DAO и десериализации
    public Order() {
    }

    // Конструктор для полного создания заказа (без id, если нужно)
    public Order(User user, List<CartItem> items, String paymentMethod,
                 String deliveryMethod, String deliveryDetails, String status) {
        this.user = user;
        this.items = items;
        this.paymentMethod = paymentMethod;
        this.deliveryMethod = deliveryMethod;
        this.deliveryDetails = deliveryDetails;
        this.status = status;
    }

    // Конструктор с id заказа (например, для загрузки из БД)
    public Order(int id, User user, List<CartItem> items, String status) {
        this.id = id;
        this.user = user;
        this.items = items;
        this.status = status;
    }

    // Геттеры и сеттеры

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public String getDeliveryDetails() {
        return deliveryDetails;
    }

    public void setDeliveryDetails(String deliveryDetails) {
        this.deliveryDetails = deliveryDetails;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
