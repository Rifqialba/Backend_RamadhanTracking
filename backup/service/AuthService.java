package com.alba.ramadantrackerapi.service;

import com.alba.ramadantrackerapi.dto.*;
import com.alba.ramadantrackerapi.entity.User;
import com.alba.ramadantrackerapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    public ResponseEntity<ApiResponse> register(RegisterRequest request) {
        // Check if email exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Email sudah terdaftar"));
        }
        
        // Create new user
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // Note: belum di-hash untuk simplicity
        user.setCity(request.getCity());
        user.setStatus(User.Status.PENDING);
        
        userRepository.save(user);
        
        return ResponseEntity.ok()
                .body(new ApiResponse(true, "Registrasi berhasil. Menunggu approval admin"));
    }
    
    public ResponseEntity<LoginResponse> login(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(401)
                    .body(createLoginResponse(false, "Email tidak ditemukan", null));
        }
        
        User user = userOptional.get();
        
        // Check password (simple comparison, belum hashing)
        if (!user.getPassword().equals(request.getPassword())) {
            return ResponseEntity.status(401)
                    .body(createLoginResponse(false, "Password salah", null));
        }
        
        // Check account status
        if (user.getStatus() != User.Status.ACTIVE) {
            return ResponseEntity.status(403)
                    .body(createLoginResponse(false, "Akun belum di-approve admin", null));
        }
        
        // Create response
        UserResponse userResponse = mapToUserResponse(user);
        LoginResponse response = createLoginResponse(true, "Login berhasil", userResponse);
        response.setToken("dummy-jwt-token-" + user.getId()); // TODO: Implement JWT later
        
        return ResponseEntity.ok(response);
    }
    
   private LoginResponse createLoginResponse(boolean success, String message, UserResponse user) {
    LoginResponse response = new LoginResponse();
    response.setSuccess(success);
    response.setMessage(message);
    response.setUser(user);
    return response;
}
    
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setCity(user.getCity());
        response.setRole(user.getRole().name());
        response.setStatus(user.getStatus().name());
        return response;
    }
}

