package com.example.demo.dto;

public class LoginResponse {
    private Long userId;
    private String username;
    private String email;
    private String token;

    public LoginResponse(Long userId, String username, String email, String token) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.token = token;
    }

}