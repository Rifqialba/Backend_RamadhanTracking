package com.alba.ramadantrackerapi.controller;

import com.alba.ramadantrackerapi.dto.ApiResponse;
import com.alba.ramadantrackerapi.dto.LoginRequest;
import com.alba.ramadantrackerapi.dto.LoginResponse;
import com.alba.ramadantrackerapi.dto.RegisterRequest;
import com.alba.ramadantrackerapi.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
    
    @GetMapping("/test")
    public String test() {
        return "Auth API is working!";
    }
}