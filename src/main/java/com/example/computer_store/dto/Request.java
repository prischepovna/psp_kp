package com.example.computer_store.dto;

import java.io.Serializable;

public class Request implements Serializable {
    private String command;
    private Object data;

    public Request(String command, Object data) {
        this.command = command;
        this.data = data;
    }

    public String getCommand() { return command; }
    public Object getData() { return data; }
}
