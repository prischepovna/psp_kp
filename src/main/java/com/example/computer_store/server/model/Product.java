package com.example.computer_store.server.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 4831540458077440744L;

    private int id;
    private String name;
    private String description;
    private double price;
    private int quantity;
    private Category category;

    // transient чтобы не сериализовать JavaFX свойства, а сериализовать обычное поле ниже
    private transient BooleanProperty inCartProperty = new SimpleBooleanProperty(false);
    private boolean inCart = false; // для сериализации

    public Product() {}

    public Product(int id, String name, String description, double price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = stockQuantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public int getCategoryId() {
        return category != null ? category.getId() : 0;
    }

    public String getCategoryName() {
        return category != null ? category.getName() : "";
    }

    // BooleanProperty для JavaFX
    public BooleanProperty inCartProperty() {
        return inCartProperty;
    }

    // Геттер для свойства (нужно для синхронизации с обычным boolean)
    public boolean isInCart() {
        return inCartProperty.get();
    }

    // Сеттер для свойства и синхронизация с полем для сериализации
    public void setInCart(boolean inCart) {
        this.inCartProperty.set(inCart);
        this.inCart = inCart;
    }

    // Чтобы при десериализации восстановить JavaFX свойство
    private Object readResolve() {
        inCartProperty = new SimpleBooleanProperty(inCart);
        return this;
    }
}
