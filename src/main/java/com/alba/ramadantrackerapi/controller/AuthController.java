package com.alba.ramadantrackerapi.controller;

import com.alba.ramadantrackerapi.dto.ApiResponse;
import com.alba.ramadantrackerapi.dto.LoginRequest;
import com.alba.ramadantrackerapi.dto.LoginResponse;
import com.alba.ramadantrackerapi.dto.RegisterRequest;
import com.alba.ramadantrackerapi.dto.UserResponse;
import com.alba.ramadantrackerapi.entity.User;
import com.alba.ramadantrackerapi.repository.UserRepository;
import com.alba.ramadantrackerapi.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    // === TEST ENDPOINT ===
    @GetMapping("/test")
    public String test() {
        return "Auth API is working!";
    }
    
    // === HASH GENERATOR ENDPOINT (NEW!) ===
    @GetMapping("/hash/{password}")
    public Map<String, String> generateHash(@PathVariable String password) {
        Map<String, String> response = new HashMap<>();
        response.put("password", password);
        response.put("hash", passwordUtil.hashPassword(password));
        response.put("length", String.valueOf(passwordUtil.hashPassword(password).length()));
        return response;
    }
    
    // === REGISTER ENDPOINT ===
    @PostMapping("/register")
public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest request) {
    try {
        // Cek jika email sudah terdaftar
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Email already registered"));
        }
        
        // Validasi cityId
        if (request.getCityId() == null) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "City ID is required"));
        }
        
        // Cek jika cityId valid
        // (Optional: tambahkan validasi ke cities table)
        
        // Buat user baru
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordUtil.hashPassword(request.getPassword()));
        user.setCityId(request.getCityId()); // SET CITY_ID
        user.setRole("USER");
        user.setStatus("PENDING");
        
        // Simpan ke database
        userRepository.save(user);
        
        return ResponseEntity.ok()
                .body(new ApiResponse(true, "Registration successful! Waiting for admin approval."));
                
    } catch (Exception e) {
        return ResponseEntity.internalServerError()
                .body(new ApiResponse(false, "Registration failed: " + e.getMessage()));
    }
}
    
    // === GET ALL USERS (for testing) ===
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            return ResponseEntity.ok(userRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to get users: " + e.getMessage()));
        }
    }
    
    // === LOGIN ENDPOINT ===
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            // Cari user by email
            var userOptional = userRepository.findByEmail(request.getEmail());
            
            if (userOptional.isEmpty()) {
                return ResponseEntity.status(401)
                        .body(new LoginResponse(false, "Email not found"));
            }
            
            User user = userOptional.get();
            
            // Check password dengan hashing
            if (!passwordUtil.checkPassword(request.getPassword(), user.getPassword())) {
                return ResponseEntity.status(401)
                        .body(new LoginResponse(false, "Incorrect password"));
            }
            
            // Check account status
            if (!"ACTIVE".equals(user.getStatus())) {
                return ResponseEntity.status(403)
                        .body(new LoginResponse(false, 
                            "Account not approved yet. Status: " + user.getStatus()));
            }
            
            // Create user response
            UserResponse userResponse = new UserResponse();
            userResponse.setId(user.getId());
            userResponse.setName(user.getName());
            userResponse.setEmail(user.getEmail());
            userResponse.setCity(user.getCity());
            userResponse.setRole(user.getRole());
            userResponse.setStatus(user.getStatus());
            
            // Create login response
            LoginResponse response = new LoginResponse(true, "Login successful");
            response.setUser(userResponse);
            response.setToken("dummy-jwt-token-" + user.getId()); // Temporary token
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new LoginResponse(false, "Login failed: " + e.getMessage()));
        }
    }
}