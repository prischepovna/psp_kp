package com.example.computer_store.server.service;

import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CartService {
    private final List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() {
        return new ArrayList<>(items); // Возвращаем копию, чтобы не модифицировать напрямую
    }

    public void addProduct(Product product, int quantity) {
        Optional<CartItem> existing = items.stream()
                .filter(item -> item.getProduct().getId() == product.getId())
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            int newQuantity = item.getQuantity() + quantity;
            // Предотвратить превышение количества товара на складе
            if (newQuantity > product.getQuantity()) {
                newQuantity = product.getQuantity();
            }
            item.setQuantity(newQuantity);
        } else {
            int qty = Math.min(quantity, product.getQuantity());
            items.add(new CartItem(product, qty));
        }
    }

    public void removeProduct(Product product) {
        items.removeIf(item -> item.getProduct().getId() == product.getId());
    }

    public void updateQuantity(Product product, int quantity) {
        items.stream()
                .filter(item -> item.getProduct().getId() == product.getId())
                .findFirst()
                .ifPresent(item -> {
                    if (quantity <= 0) {
                        removeProduct(product);
                    } else {
                        int qty = Math.min(quantity, product.getQuantity());
                        item.setQuantity(qty);
                    }
                });
    }

    public double getTotalPrice() {
        return items.stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    public void clear() {
        items.clear();
    }
}
