package com.example.computer_store.server.service;

import com.example.computer_store.server.dao.UserDAO;
import com.example.computer_store.server.model.User;

import java.util.List;
import java.util.stream.Collectors;

import static com.example.computer_store.util.PasswordUtil.hashPassword;

public class UserService {
    private UserDAO userDAO = new UserDAO();

    public List<User> getAllStaff() {
        return userDAO.getAllStaff();
    }

    public void addStaff(User user) {
        user.setRole("STAFF");
        userDAO.saveUser(user);
    }

    public void updateStaff(User user) {
        user.setRole("STAFF");
        userDAO.updateUser(user);
    }

    public void deleteStaff(int id) {
        userDAO.deleteUser(id);
    }

    public User getUserById(int id) {
        return userDAO.getUserById(id);
    }

    public boolean usernameExists(String username) {
        return userDAO.usernameExists(username);
    }

    public void addUser(User user) {
        userDAO.saveUser(user);
    }

    public User findUser(String username, String password, String role) {

        List<User> allUsers = userDAO.getAllUsers();

        for (User user : allUsers) {
            if (user.getUsername().equals(username)
                    && user.getPassword().equals(password)
                    && user.getRole().equals(role)) {
                return user;
            }
        }
        return null;
    }

    public List<User> getUsersByRole(String role) {
        return userDAO.getUsersByRole(role);
    }


    public void addClient(User user) {
        user.setRole("CLIENT");
        userDAO.saveUser(user);
    }

    public void updateClient(User user) {
        user.setRole("CLIENT");
        userDAO.updateUser(user);
    }

    public void deleteClient(int id) {

        userDAO.deleteUser(id);
    }


    public boolean updateUser(User user) {
        userDAO.updateUser(user);
        return true;
    }


}
