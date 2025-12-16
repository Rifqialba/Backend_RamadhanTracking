package com.alba.ramadantrackerapi.repository;

import com.alba.ramadantrackerapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Cari user by email
    Optional<User> findByEmail(String email);
    
    // Cek apakah email sudah terdaftar
    boolean existsByEmail(String email);
}