package com.alba.ramadantrackerapi.controller;

import com.alba.ramadantrackerapi.entity.City;
import com.alba.ramadantrackerapi.repository.CityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cities")
public class CityController {
    
    @Autowired
    private CityRepository cityRepository;
    
    // GET ALL CITIES
    @GetMapping
    public ResponseEntity<List<City>> getAllCities() {
        try {
            List<City> cities = cityRepository.findAllByOrderByNameAsc();
            return ResponseEntity.ok(cities);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // GET CITY BY ID
    @GetMapping("/{id}")
    public ResponseEntity<City> getCityById(@PathVariable Long id) {
        try {
            return cityRepository.findById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // SEARCH CITIES BY NAME
    @GetMapping("/search")
    public ResponseEntity<List<City>> searchCities(@RequestParam String query) {
        try {
            List<City> cities = cityRepository.findByNameContainingIgnoreCase(query);
            return ResponseEntity.ok(cities);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}