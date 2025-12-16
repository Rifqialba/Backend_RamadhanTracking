package com.alba.ramadantrackerapi.repository;

import com.alba.ramadantrackerapi.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    
    // Cari kota by nama
    List<City> findByNameContainingIgnoreCase(String name);
    
    // Cari semua kota diurutkan by nama
    List<City> findAllByOrderByNameAsc();
}