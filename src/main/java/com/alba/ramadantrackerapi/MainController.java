package com.alba.ramadantrackerapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class MainController {
    
    public static void main(String[] args) {
        SpringApplication.run(MainController.class, args);
    }
    
    // ===== ENDPOINT MINIMAL =====
    @GetMapping("/")
    public String home() {
        return "🕌 Ramadan Tracker API v1.0";
    }
    
    @GetMapping("/ping")
    public String ping() {
        return "PONG";
    }
    
    @GetMapping("/health")
    public String health() {
        return "{\"status\": \"UP\", \"timestamp\": \"" + java.time.LocalDateTime.now() + "\"}";
    }
    
    @GetMapping("/api/test")
    public String apiTest() {
        return "API endpoint working!";
    }
}