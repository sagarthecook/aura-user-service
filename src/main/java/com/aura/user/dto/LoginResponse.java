package com.aura.user.dto;


public class LoginResponse {
    
    private String token;
   
    // Default constructor
    public LoginResponse() {}
    
    // Constructor
    public LoginResponse(String token) {
        this.token = token;
    }
    
    // Getters and Setters
    public String getToken() {
        return token;
    }
    
}