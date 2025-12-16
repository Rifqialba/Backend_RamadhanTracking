package com.alba.ramadantrackerapi.controller;

import com.alba.ramadantrackerapi.dto.ApiResponse;
import com.alba.ramadantrackerapi.dto.UserResponse;
import com.alba.ramadantrackerapi.entity.City; // TAMBAH IMPORT INI
import com.alba.ramadantrackerapi.entity.User;
import com.alba.ramadantrackerapi.repository.CityRepository; // TAMBAH IMPORT INI
import com.alba.ramadantrackerapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional; // TAMBAH IMPORT INI
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired // TAMBAH INI
    private CityRepository cityRepository;
    
    // === GET PENDING USERS ===
    @GetMapping("/pending-users")
    public ResponseEntity<?> getPendingUsers() {
        try {
            List<User> pendingUsers = userRepository.findAll()
                .stream()
                .filter(user -> "PENDING".equals(user.getStatus()))
                .collect(Collectors.toList());
            
            // Convert to UserResponse
            List<UserResponse> response = pendingUsers.stream()
                .map(this::convertToUserResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse(false, "Failed to get pending users: " + e.getMessage()));
        }
    }
    
    // === APPROVE USER ===
    @PostMapping("/approve/{userId}")
    public ResponseEntity<ApiResponse> approveUser(@PathVariable Long userId) {
        try {
            var userOptional = userRepository.findById(userId);
            
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "User not found"));
            }
            
            User user = userOptional.get();
            
            if (!"PENDING".equals(user.getStatus())) {
                return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, 
                        "User is not pending. Current status: " + user.getStatus()));
            }
            
            user.setStatus("ACTIVE");
            userRepository.save(user);
            
            return ResponseEntity.ok()
                .body(new ApiResponse(true, "User approved successfully"));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse(false, "Failed to approve user: " + e.getMessage()));
        }
    }
    
    // === REJECT USER ===
    @PostMapping("/reject/{userId}")
    public ResponseEntity<ApiResponse> rejectUser(@PathVariable Long userId) {
        try {
            var userOptional = userRepository.findById(userId);
            
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "User not found"));
            }
            
            User user = userOptional.get();
            user.setStatus("REJECTED");
            userRepository.save(user);
            
            return ResponseEntity.ok()
                .body(new ApiResponse(true, "User rejected"));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse(false, "Failed to reject user: " + e.getMessage()));
        }
    }
    
    // === GET ALL USERS ===
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<UserResponse> users = userRepository.findAll()
                .stream()
                .map(this::convertToUserResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(users);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse(false, "Failed to get users: " + e.getMessage()));
        }
    }
    
    // === GET TODAY STATS ===
    @GetMapping("/stats/today")
    public ResponseEntity<?> getTodayStats() {
        try {
            List<User> allUsers = userRepository.findAll();
            
            int totalUsers = allUsers.size();
            int pendingUsers = (int) allUsers.stream()
                .filter(user -> "PENDING".equals(user.getStatus()))
                .count();
            
            // For now, mock active today count (85% of ACTIVE users)
            int activeUsers = (int) allUsers.stream()
                .filter(user -> "ACTIVE".equals(user.getStatus()))
                .count();
            int activeToday = (int) Math.round(activeUsers * 0.85);
            double percentage = activeUsers > 0 ? (activeToday * 100.0 / activeUsers) : 0;
            
            // Create stats response
            StatsResponse stats = new StatsResponse();
            stats.setTotalUsers(totalUsers);
            stats.setPendingApprovals(pendingUsers);
            stats.setActiveToday(activeToday);
            stats.setPercentage(Math.round(percentage * 100.0) / 100.0); // 2 decimal places
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse(false, "Failed to get stats: " + e.getMessage()));
        }
    }
    
    // === HELPER METHOD ===
    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        
        // Ambil nama kota dari cityId
        if (user.getCityId() != null) {
            // Query ke city repository untuk dapatkan nama kota
            Optional<City> city = cityRepository.findById(user.getCityId());
            if (city.isPresent()) {
                response.setCity(city.get().getName());
            } else {
                response.setCity("Unknown");
            }
        } else {
            response.setCity("Not set");
        }
        
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        response.setCityId(user.getCityId()); // Set juga cityId jika perlu
        return response;
    }
    
    // === STATS RESPONSE INNER CLASS ===
    public static class StatsResponse {
        private int totalUsers;
        private int pendingApprovals;
        private int activeToday;
        private double percentage;
        
        // Getters & Setters
        public int getTotalUsers() { return totalUsers; }
        public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }
        
        public int getPendingApprovals() { return pendingApprovals; }
        public void setPendingApprovals(int pendingApprovals) { this.pendingApprovals = pendingApprovals; }
        
        public int getActiveToday() { return activeToday; }
        public void setActiveToday(int activeToday) { this.activeToday = activeToday; }
        
        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }
    }
}