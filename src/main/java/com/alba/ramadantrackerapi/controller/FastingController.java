package com.alba.ramadantrackerapi.controller;

import com.alba.ramadantrackerapi.dto.ApiResponse;
import com.alba.ramadantrackerapi.dto.FastingRequest;
import com.alba.ramadantrackerapi.dto.FastingStatus;
import com.alba.ramadantrackerapi.entity.FastingRecord;
import com.alba.ramadantrackerapi.entity.User;
import com.alba.ramadantrackerapi.repository.FastingRecordRepository;
import com.alba.ramadantrackerapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/fasting")
public class FastingController {
    
    @Autowired
    private FastingRecordRepository fastingRecordRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // UPDATE OR CREATE FASTING RECORD
    @PostMapping("/user/{userId}/update")
    public ResponseEntity<ApiResponse> updateFastingStatus(
            @PathVariable Long userId,
            @RequestBody FastingRequest request) {
        
        try {
            // Cari user
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "User not found"));
            }
            
            User user = userOptional.get();
            LocalDate today = request.getDate() != null ? request.getDate() : LocalDate.now();
            
            // Cari existing record atau buat baru
            Optional<FastingRecord> existingRecord = 
                fastingRecordRepository.findByUserAndFastingDate(user, today);
            
            FastingRecord record;
            if (existingRecord.isPresent()) {
                record = existingRecord.get();
                record.setFasting(request.isFasting());
                
                // Jika berbuka, set breaking time
                if (!request.isFasting() && request.getBreakingTime() != null) {
                    record.setBreakingTime(request.getBreakingTime());
                } else if (request.isFasting()) {
                    record.setBreakingTime(null); // Reset jika kembali puasa
                }
            } else {
                record = new FastingRecord(user, today);
                record.setFasting(request.isFasting());
                
                if (!request.isFasting() && request.getBreakingTime() != null) {
                    record.setBreakingTime(request.getBreakingTime());
                }
            }
            
            // Simpan ke database
            fastingRecordRepository.save(record);
            
            String message = request.isFasting() ? 
                "Status puasa diperbarui: Berpuasa" : 
                "Status puasa diperbarui: Sudah berbuka";
            
            return ResponseEntity.ok()
                    .body(new ApiResponse(true, message));
                    
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to update fasting status: " + e.getMessage()));
        }
    }
    
    // GET TODAY'S FASTING STATUS
    @GetMapping("/user/{userId}/today")
    public ResponseEntity<FastingStatus> getTodayFastingStatus(@PathVariable Long userId) {
        try {
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOptional.get();
            LocalDate today = LocalDate.now();
            
            // Cari record hari ini
            Optional<FastingRecord> recordOptional = 
                fastingRecordRepository.findByUserAndFastingDate(user, today);
            
            FastingStatus status = new FastingStatus();
            
            if (recordOptional.isPresent()) {
                FastingRecord record = recordOptional.get();
                status.setFasting(record.isFasting());
                status.setBreakingTime(record.getBreakingTime());
                status.setStatus(record.isFasting() ? "FASTING" : "BROKE_FAST");
            } else {
                // Default: user berpuasa
                status.setFasting(true);
                status.setStatus("FASTING");
            }
            
            // Hitung stats
            Integer streak = fastingRecordRepository.findCurrentStreak(userId);
            Long totalFasting = fastingRecordRepository.countByUserAndIsFastingTrue(user);
            
            status.setCurrentStreak(streak != null ? streak : 0);
            status.setTotalFastingDays(totalFasting != null ? totalFasting.intValue() : 0);
            
            return ResponseEntity.ok(status);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // GET MONTHLY HISTORY
    @GetMapping("/user/{userId}/history")
    public ResponseEntity<?> getMonthlyHistory(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        
        try {
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            User user = userOptional.get();
            
            // Default ke bulan dan tahun sekarang
            LocalDate now = LocalDate.now();
            int currentYear = year != null ? year : now.getYear();
            int currentMonth = month != null ? month : now.getMonthValue();
            
            // Ambil data
            var records = fastingRecordRepository.findByUserAndMonth(user, currentYear, currentMonth);
            
            return ResponseEntity.ok(records);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to get history: " + e.getMessage());
        }
    }
    
    // BREAK FAST ENDPOINT
    @PostMapping("/user/{userId}/break-fast")
    public ResponseEntity<ApiResponse> breakFast(
            @PathVariable Long userId,
            @RequestParam(required = false) String time) {
        
        try {
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "User not found"));
            }
            
            User user = userOptional.get();
            LocalDate today = LocalDate.now();
            LocalTime breakingTime = time != null ? 
                LocalTime.parse(time) : LocalTime.now();
            
            // Cari atau buat record
            Optional<FastingRecord> recordOptional = 
                fastingRecordRepository.findByUserAndFastingDate(user, today);
            
            FastingRecord record;
            if (recordOptional.isPresent()) {
                record = recordOptional.get();
            } else {
                record = new FastingRecord(user, today);
            }
            
            // Update status
            record.setFasting(false);
            record.setBreakingTime(breakingTime);
            
            fastingRecordRepository.save(record);
            
            return ResponseEntity.ok()
                    .body(new ApiResponse(true, "Selamat berbuka puasa! 🎉"));
                    
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to record breaking fast: " + e.getMessage()));
        }
    }
}