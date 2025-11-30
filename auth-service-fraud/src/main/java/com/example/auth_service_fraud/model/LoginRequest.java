package com.example.auth_service_fraud.model;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank
    private String userId;

    @NotBlank
    private String password;

    // ip можно передавать в теле, а можно брать из HttpServletRequest
    @NotBlank
    private String ip;

    public LoginRequest() {
    }

    public LoginRequest(String userId, String password, String ip) {
        this.userId = userId;
        this.password = password;
        this.ip = ip;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}