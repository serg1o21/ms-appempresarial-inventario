package com.appempresarial.ms_appempresarial_inventario.exceptions;

public class ApiError {

    private int status;
    private String message;
    private String path;

    public ApiError() {}

    public ApiError(int status, String message, String path) {
        this.status = status;
        this.message = message;
        this.path = path;
    }

    public ApiError(org.springframework.http.HttpStatus status, String message, String path) {
        this.status = status.value();
        this.message = message;
        this.path = path;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
