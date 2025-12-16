package com.alba.ramadantrackerapi.dto;

public class LoginResponse {
    private boolean success;
    private String message;
    private String token;
    private UserResponse user;
    
    public LoginResponse() {}
    
    public LoginResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getToken() { return token; }
    public UserResponse getUser() { return user; }
    
    // Setters
    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setToken(String token) { this.token = token; }
    public void setUser(UserResponse user) { this.user = user; }
}