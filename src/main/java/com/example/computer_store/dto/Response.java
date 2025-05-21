package com.example.computer_store.dto;

import java.io.Serializable;

public class Response implements Serializable {
    private boolean success;
    private Object data;
    private String message;


    public Response(boolean success, Object data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }


    public Response(boolean success, Object data) {
        this(success, data, null);
    }


    public Response(boolean success, String message) {
        this(success, null, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public Object getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }
}
