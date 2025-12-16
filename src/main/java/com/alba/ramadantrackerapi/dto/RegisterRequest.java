package com.alba.ramadantrackerapi.dto;

public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private Long cityId; // Tetap Long cityId
    
    // Constructors
    public RegisterRequest() {}
    
    public RegisterRequest(String name, String email, String password, Long cityId) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.cityId = cityId;
    }
    
    // Getters & Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public Long getCityId() { return cityId; }
    public void setCityId(Long cityId) { this.cityId = cityId; }
}