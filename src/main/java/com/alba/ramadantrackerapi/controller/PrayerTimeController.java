package com.alba.ramadantrackerapi.controller;

import com.alba.ramadantrackerapi.dto.PrayerSchedule;
import com.alba.ramadantrackerapi.entity.City;
import com.alba.ramadantrackerapi.entity.User;
import com.alba.ramadantrackerapi.repository.CityRepository;
import com.alba.ramadantrackerapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/prayer-times")
public class PrayerTimeController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CityRepository cityRepository;
    
    // GET TODAY'S PRAYER TIMES FOR USER
    @GetMapping("/user/{userId}/today")
    public ResponseEntity<?> getTodayPrayerTimes(@PathVariable Long userId) {
        try {
            var userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            User user = userOptional.get();
            
            if (user.getCityId() == null) {
                return ResponseEntity.badRequest().body("User city not set");
            }
            
            var cityOptional = cityRepository.findById(user.getCityId());
            if (cityOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("City not found");
            }
            
            City city = cityOptional.get();
            
            // Get real prayer times from Aladhan API
            PrayerSchedule schedule = getPrayerTimesFromAladhan(city);
            
            return ResponseEntity.ok(schedule);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error: " + e.getMessage());
        }
    }
    
    private PrayerSchedule getPrayerTimesFromAladhan(City city) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        String url = String.format(
            "http://api.aladhan.com/v1/timings/%s?latitude=%f&longitude=%f&method=2",
            today, city.getLatitude(), city.getLongitude()
        );
        
        RestTemplate restTemplate = new RestTemplate();
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        
        PrayerSchedule schedule = new PrayerSchedule();
        schedule.setDate(LocalDate.now().toString());
        schedule.setCity(city.getName());
        
        if (response != null && response.containsKey("data")) {
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            Map<String, String> timings = (Map<String, String>) data.get("timings");
            
            schedule.setImsak(timings.get("Imsak"));
            schedule.setSubuh(timings.get("Fajr"));
            schedule.setDzuhur(timings.get("Dhuhr"));
            schedule.setAshar(timings.get("Asr"));
            schedule.setMaghrib(timings.get("Maghrib"));
            schedule.setIsya(timings.get("Isha"));
        }
        
        return schedule;
    }
}