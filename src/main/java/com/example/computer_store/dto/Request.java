package com.example.computer_store.dto;

import com.example.computer_store.server.model.User;

import java.io.Serializable;

public class Request implements Serializable {
    private String command;
    private Object data;
    private User user;

    public Request(String command, Object data) {
        this.command = command;
        this.data = data;
    }

    public Request(String command, Object data, User user) {
        this.command = command;
        this.data = data;
        this.user = user;
    }

    public String getCommand() { return command; }
    public Object getData() { return data; }
    public User getUser() { return user; }
}
