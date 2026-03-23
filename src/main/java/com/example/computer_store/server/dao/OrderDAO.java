package com.example.computer_store.server.dao;

import com.example.computer_store.server.model.CartItem;
import com.example.computer_store.server.model.Order;
import com.example.computer_store.server.model.Product;
import com.example.computer_store.server.model.User;
import com.example.computer_store.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    private Connection connection;

    public OrderDAO() {
        try {
            this.connection = DBUtil.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void checkConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DBUtil.getConnection();
        }
    }

    // Добавление товара в корзину пользователя
    public boolean addToCart(int userId, int productId, int quantity) {
        try {
            checkConnection();

            // 1. Проверим существует ли товар и его количество
            String checkSql = "SELECT quantity FROM products WHERE id = ?";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setInt(1, productId);
                ResultSet rs = checkStmt.executeQuery();

                if (!rs.next()) {
                    System.err.println("Товар с ID " + productId + " не найден");
                    return false;
                }

                int availableQuantity = rs.getInt("quantity");
                if (availableQuantity < quantity) {
                    System.err.println("Недостаточно товара в наличии. Доступно: " + availableQuantity);
                    return false;
                }
            }

            // 2. Добавляем в корзину
            String sql = "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE quantity = LEAST(quantity + VALUES(quantity), " +
                    "(SELECT quantity FROM products WHERE id = ?))";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, productId);
                stmt.setInt(3, quantity);
                stmt.setInt(4, productId);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    System.err.println("Не удалось добавить товар в корзину");
                    return false;
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при добавлении в корзину: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Удаление товара из корзины пользователя
    public boolean removeFromCart(int userId, int productId) {
        try {
            checkConnection();
            String sql = "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, productId);
                return stmt.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Обновление количества товара в корзине
    public boolean updateCartQuantity(int userId, int productId, int quantity) {
        try {
            checkConnection();
            String sql = "UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, quantity);
                stmt.setInt(2, userId);
                stmt.setInt(3, productId);
                return stmt.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Получение корзины пользователя
    public List<CartItem> getCartItems(int userId) {
        List<CartItem> items = new ArrayList<>();
        try {
            checkConnection();
            String sql = "SELECT p.id, p.name, p.description, p.price, p.quantity as stock_quantity, " +
                    "ci.quantity FROM cart_items ci " +
                    "JOIN products p ON ci.product_id = p.id " +
                    "WHERE ci.user_id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Product product = new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getDouble("price"),
                            rs.getInt("stock_quantity")
                    );

                    CartItem item = new CartItem(product, rs.getInt("quantity"));
                    items.add(item);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    // Очистка корзины пользователя
    public boolean clearCart(int userId) {
        try {
            checkConnection();
            String sql = "DELETE FROM cart_items WHERE user_id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                return stmt.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }





    // Получение позиций заказа по order_id
    private List<CartItem> getOrderItems(int orderId) {
        List<CartItem> items = new ArrayList<>();
        try {
            String sql = "SELECT p.id, p.name, p.description, p.price, p.quantity as stock_quantity, oi.quantity " +
                    "FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, orderId);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Product product = new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getDouble("price"),
                            rs.getInt("stock_quantity")
                    );

                    CartItem item = new CartItem(product, rs.getInt("quantity"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }



    // Обновить статус заказа
    public boolean updateOrderStatus(int orderId, String newStatus) {
        try {
            checkConnection();
            String sql = "UPDATE orders SET status = ? WHERE id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, newStatus);
                stmt.setInt(2, orderId);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        try {
            checkConnection();

            String sql = "SELECT o.id as order_id, o.status FROM orders o WHERE o.user_id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    int orderId = rs.getInt("order_id");
                    String status = rs.getString("status");

                    List<CartItem> items = getOrderItems(orderId);

                    // В конструкторе Order передаём id и статус, но убираем лишние параметры
                    orders.add(new Order(orderId, null, items, status));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }


    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        try {
            checkConnection();

            String sql = "SELECT o.id as order_id, o.user_id, u.username, o.status " +
                    "FROM orders o JOIN users u ON o.user_id = u.id";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    int orderId = rs.getInt("order_id");
                    int userId = rs.getInt("user_id");
                    String username = rs.getString("username");
                    String status = rs.getString("status");

                    List<CartItem> items = getOrderItems(orderId);

                    User user = new User();
                    user.setId(userId);
                    user.setUsername(username);

                    orders.add(new Order(orderId, user, items, status));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean addOrder(int userId, List<CartItem> items) {
        try {
            checkConnection();
            connection.setAutoCommit(false);

            // Вставка заказа только с user_id и статусом
            String orderSql = "INSERT INTO orders (user_id, status) VALUES (?, ?)";
            try (PreparedStatement orderStmt = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setInt(1, userId);
                orderStmt.setString(2, "PENDING"); // статус по умолчанию
                int affectedRows = orderStmt.executeUpdate();

                if (affectedRows == 0) {
                    connection.rollback();
                    return false;
                }

                ResultSet generatedKeys = orderStmt.getGeneratedKeys();
                if (!generatedKeys.next()) {
                    connection.rollback();
                    return false;
                }

                int orderId = generatedKeys.getInt(1);

                // Вставка позиций заказа
                // Вставка позиций заказа + обновление остатков
                String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
                String updateStockSql = "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
                try (
                        PreparedStatement itemStmt = connection.prepareStatement(itemSql);
                        PreparedStatement stockStmt = connection.prepareStatement(updateStockSql)
                ) {
                    for (CartItem item : items) {
                        int productId = item.getProduct().getId();
                        int orderQty = item.getQuantity();

                        // Добавление в order_items
                        itemStmt.setInt(1, orderId);
                        itemStmt.setInt(2, productId);
                        itemStmt.setInt(3, orderQty);
                        itemStmt.setDouble(4, item.getProduct().getPrice());
                        itemStmt.addBatch();

                        // Обновление остатка товара
                        stockStmt.setInt(1, orderQty);
                        stockStmt.setInt(2, productId);
                        stockStmt.setInt(3, orderQty);
                        stockStmt.addBatch();
                    }
                    itemStmt.executeBatch();

                    int[] updatedRows = stockStmt.executeBatch();
                    for (int count : updatedRows) {
                        if (count == 0) {
                            throw new SQLException("Ошибка: недостаточно товара на складе.");
                        }
                    }
                }

            }

            connection.commit();
            connection.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try {
                connection.rollback();
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        }
    }

}




