package com.aura.user.dto;

import java.time.LocalDateTime;

public class LoginResponse {
    
    private Long id;
    private String fullName;
    private String email;
    private Boolean isActive;
    private LocalDateTime lastLoginAt;
    
    // Default constructor
    public LoginResponse() {}
    
    // Constructor
    public LoginResponse(Long id, String fullName, String email, Boolean isActive, LocalDateTime lastLoginAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.isActive = isActive;
        this.lastLoginAt = lastLoginAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
    
    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}