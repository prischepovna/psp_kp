package com.example.computer_store.server.handler;

import com.example.computer_store.dto.Request;
import com.example.computer_store.dto.Response;
import com.example.computer_store.server.model.*;
import com.example.computer_store.server.service.CategoryService;
import com.example.computer_store.server.service.OrderService;
import com.example.computer_store.server.service.ProductService;
import com.example.computer_store.server.service.UserService;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Map;

public class ClientHandler implements Runnable {
    private Socket socket;
    private UserService userService = new UserService();

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    private ProductService productService = new ProductService();

    private final CategoryService categoryService = new CategoryService();

    private OrderService orderService = new OrderService();

    User existingUser = new User();


    @Override
    public void run() {
        try (
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            while (true) {
                try {
                    Request request = (Request) in.readObject();
                    System.out.println("Получена команда: " + request.getCommand());

                    String command = request.getCommand();

                    switch (command) {
                        case "getAllStaff":
                            List<User> users = userService.getAllStaff();
                            out.writeObject(new Response(true, users));
                            out.flush();
                            break;

                        case "login":
                            User loginUser = (User) request.getData();
                            existingUser = userService.findUser(loginUser.getUsername(), loginUser.getPassword(), loginUser.getRole());

                            if (existingUser != null) {
                                out.writeObject(new Response(true, existingUser));
                            } else {
                                out.writeObject(new Response(false, "Неверный логин, пароль или роль"));
                            }
                            out.flush();
                            break;


                        case "register":
                            User newUser = (User) request.getData();
                            if (userService.usernameExists(newUser.getUsername())) {
                                out.writeObject(new Response(false, "Логин уже занят"));
                            } else {
                                userService.addUser(newUser);
                                out.writeObject(new Response(true, "Пользователь успешно зарегистрирован"));
                            }
                            out.flush();
                            break;

                        case "getUsersByRole":
                            String role = (String) request.getData();
                            List<User> usersByRole = userService.getUsersByRole(role);
                            out.writeObject(new Response(true, usersByRole));
                            out.flush();
                            break;

                        case "addStaff":
                            User staffToAdd = (User) request.getData();
                            userService.addStaff(staffToAdd);
                            out.writeObject(new Response(true, "Менеджер успешно добавлен"));
                            out.flush();
                            break;

                        case "updateStaff":
                            User staffToUpdate = (User) request.getData();
                            userService.updateStaff(staffToUpdate);
                            out.writeObject(new Response(true, "Менеджер успешно обновлён"));
                            out.flush();
                            break;

                        case "deleteStaff":
                            int staffIdToDelete = (Integer) request.getData();
                            userService.deleteStaff(staffIdToDelete);
                            out.writeObject(new Response(true, "Менеджер успешно удалён"));
                            out.flush();
                            break;


                        case "addClient":
                            User clientToAdd = (User) request.getData();
                            userService.addClient(clientToAdd);
                            out.writeObject(new Response(true, "Клиент успешно добавлен"));
                            out.flush();
                            break;

                        case "updateClient":
                            User clientToUpdate = (User) request.getData();
                            userService.updateClient(clientToUpdate);
                            out.writeObject(new Response(true, "Клиент успешно обновлён"));
                            out.flush();
                            break;

                        case "deleteClient":
                            int clientIdToDelete = (Integer) request.getData();
                            userService.deleteClient(clientIdToDelete);
                            out.writeObject(new Response(true, "Клиент успешно удалён"));
                            out.flush();
                            break;

                            //для товаров

                        case "getAllProducts":
                            List<Product> products = productService.fetchAllProducts();
                            out.writeObject(new Response(true, products));
                            out.flush();
                            break;

                        case "addProduct":
                            Product productToAdd = (Product) request.getData();
                            productService.addProduct(productToAdd);
                            out.writeObject(new Response(true, "Товар успешно добавлен"));
                            out.flush();
                            break;

                        case "updateProduct":
                            Product productToUpdate = (Product) request.getData();
                            productService.updateProduct(productToUpdate);
                            out.writeObject(new Response(true, "Товар успешно обновлён"));
                            out.flush();
                            break;

                        case "deleteProduct":
                            int productIdToDelete = (Integer) request.getData();
                            productService.deleteProduct(productIdToDelete);
                            out.writeObject(new Response(true, "Товар успешно удалён"));
                            out.flush();
                            break;

                        case "getAllCategories":
                            List<Category> categories = categoryService.fetchAllCategories();
                            out.writeObject(new Response(true, categories));
                            out.flush();
                            break;



//                            ветка клиента

                        case "getCategoryNames":
                            List<String> catNames = categoryService.fetchAllCategoryNames();
                            out.writeObject(new Response(true, catNames));
                            out.flush();
                            break;

                        case "searchProducts":
                            Map<String, Object> criteriaMap = (Map<String, Object>) request.getData();

                            String desc = criteriaMap.get("description") != null ? (String) criteriaMap.get("description") : null;
                            String cat = criteriaMap.get("category") != null ? (String) criteriaMap.get("category") : null;
                            Double min = criteriaMap.get("minPrice") != null ? (Double) criteriaMap.get("minPrice") : null;
                            Double max = criteriaMap.get("maxPrice") != null ? (Double) criteriaMap.get("maxPrice") : null;

                            List<Product> result = productService.searchProducts(desc, cat, min, max);
                            out.writeObject(new Response(true, result));
                            out.flush();
                            break;



                        case "addToCart":
                            try {
                                if (orderService == null) {
                                    orderService = new OrderService();
                                    User user = (User) request.getUser();
                                    existingUser = userService.findUser(user.getUsername(), user.getPassword(), user.getRole());
                                    orderService.setCurrentUser(existingUser);
                                }
                                User user = (User) request.getUser();
                                existingUser = userService.findUser(user.getUsername(), user.getPassword(), user.getRole());
                                orderService.setCurrentUser(existingUser);
                                Map<String, Object> data = (Map<String, Object>) request.getData();
                                int productId = (Integer) data.get("productId");
                                int quantity = (Integer) data.get("quantity");

                                Product product = productService.getProductById(productId);
                                if (product == null) {
                                    out.writeObject(new Response(false, "Товар не найден"));
                                    break;
                                }

                                boolean success = orderService.addToCart(product, quantity);
                                if (success) {
                                    out.writeObject(new Response(true, "Товар добавлен в корзину"));
                                } else {
                                    // Получаем количество товара на складе для информативного сообщения
                                    int available = product.getQuantity();
                                    out.writeObject(new Response(false,
                                            available == 0 ? "Товар закончился" :
                                                    "Максимальное количество: " + available));
                                }
                            } catch (Exception e) {
                                System.err.println("Ошибка при добавлении в корзину: " + e.getMessage());
                                out.writeObject(new Response(false, "Внутренняя ошибка сервера"));
                            }
                            out.flush();
                            break;

                        case "removeFromCart":
                            User user = (User) request.getUser();
                            existingUser = userService.findUser(user.getUsername(), user.getPassword(), user.getRole());
                            orderService.setCurrentUser(existingUser);
                            int prodIdToRemove = (Integer) request.getData();
                            Product prodToRemove = productService.getProductById(prodIdToRemove);
                            if (prodToRemove != null) {
                                boolean success = orderService.removeFromCart(prodToRemove);
                                out.writeObject(new Response(success, success ? "Товар удалён из корзины" : "Ошибка удаления из корзины"));
                            } else {
                                out.writeObject(new Response(false, "Товар не найден"));
                            }
                            out.flush();
                            break;
                        case "updateCartQuantity":
                            Map<String, Object> data = (Map<String, Object>) request.getData();
                            User curUser = (User) data.get("userId");
                            int productId = (Integer) data.get("productId");
                            int quantity = (Integer) data.get("quantity");

                            orderService.setCurrentUser(curUser);
                            boolean success = orderService.updateQuantity(productId, quantity);
                            out.writeObject(new Response(success, success ? "Товар обновлен" : "Ошибка обновления"));
                            break;


                        case "getCart":
                            User use = (User) request.getData();
                            existingUser = userService.findUser(use.getUsername(), use.getPassword(), use.getRole());
                            orderService.setCurrentUser(existingUser);
                            List<CartItem> cartItems = orderService.getCartItems();
                            out.writeObject(new Response(true, cartItems));
                            out.flush();
                            break;




//                          редактирование профиля
                        case "updateUser":
                            User userToUpdate = (User) request.getData();
                            try {
                                userService.updateUser(userToUpdate);
                                out.writeObject(new Response(true, "Пользователь обновлен"));
                            } catch (Exception e) {
                                e.printStackTrace(); // <-- Добавь вывод ошибки в консоль
                                out.writeObject(new Response(false, "Ошибка обновления пользователя: " + e.getMessage()));
                            }
                            out.flush();
                            break;

                        case "placeOrder":
                            try {
                                handlePlaceOrder(request, out);
                            } catch (Exception e) {
                                e.printStackTrace();
                                out.writeObject(new Response(false, "Ошибка при оформлении заказа: " + e.getMessage()));
                            }
                            out.flush();
                            break;

                        case "getOrdersByUserId":
                            int userId = (Integer) request.getData();
                            List<Order> ordersByUser = orderService.getOrdersByUserId(userId);
                            out.writeObject(new Response(true, ordersByUser));
                            out.flush();
                            break;






                        default:
                            System.out.println("Команда не распознана: '" + command + "'");
                            out.writeObject(new Response(false, "Неизвестная команда: " + command));
                            out.flush();

                    }
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Ошибка при обработке запроса или клиент отключился: " + e.getMessage());
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка создания потоков для сокета: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                socket.close();
                System.out.println("Соединение с клиентом закрыто");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handlePlaceOrder(Request request, ObjectOutputStream out) throws IOException {
        Order order = (Order) request.getData();

        // Проверка пользователя
        if (order.getUser() == null || order.getUser().getId() == 0) {
            out.writeObject(new Response(false, "Пользователь не указан или не авторизован"));
            return;  // прерываем обработку, пользователь не задан
        }

        // Устанавливаем текущего пользователя
        orderService.setCurrentUser(order.getUser());

        // Логируем пользователя (для отладки)
        System.out.println("Current user: " + order.getUser().getUsername() + ", ID: " + order.getUser().getId());

        // Вызываем оформление заказа
        boolean success = orderService.placeOrder(
                order.getPaymentMethod(),
                order.getDeliveryMethod(),
                order.getDeliveryDetails()
        );

        out.writeObject(new Response(success, success ? "Заказ оформлен" : "Не удалось оформить заказ"));
    }




}
