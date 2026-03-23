package com.example.computer_store.server.model;

import java.time.LocalDateTime;

public class StoreReview {
    private int id;
    private String name;
    private String message;
    private LocalDateTime createdAt;

    public StoreReview(int id, String name, String message, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.message = message;
        this.createdAt = createdAt;
    }

    public StoreReview(String name, String message) {
        this.name = name;
        this.message = message;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setMessage(String message) { this.message = message; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
