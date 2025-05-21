package com.example.computer_store.client.controller;

import com.example.computer_store.server.model.User;
import com.example.computer_store.server.service.UserService;

import java.util.List;

public class AdminController {
    private UserService userService = new UserService();

    public void showAllManagers() {
        List<User> managers = userService.getAllStaff();
        // показать их в таблице/списке
    }

    public void addManager(String username, String password, String fullName, String email, String phone) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // желательно хешировать
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        userService.addStaff(user);
    }

    public void editManager(int id, String username, String password, String fullName, String email, String phone) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        userService.updateStaff(user);
    }

    public void deleteManager(int id) {
        userService.deleteStaff(id);
    }
}
