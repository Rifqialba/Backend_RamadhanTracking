package com.alba.ramadantrackerapi.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "fasting_records", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "fasting_date"}))
public class FastingRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "fasting_date", nullable = false)
    private LocalDate fastingDate;
    
    @Column(name = "is_fasting", nullable = false)
    private boolean isFasting = true;
    
    @Column(name = "breaking_time")
    private LocalTime breakingTime;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ===== CONSTRUCTORS =====
    public FastingRecord() {}
    
    public FastingRecord(User user, LocalDate fastingDate) {
        this.user = user;
        this.fastingDate = fastingDate;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // ===== GETTERS =====
    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getFastingDate() { return fastingDate; }
    public boolean isFasting() { return isFasting; }
    public LocalTime getBreakingTime() { return breakingTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    // ===== SETTERS =====
    public void setId(Long id) { this.id = id; }
    public void setUser(User user) { this.user = user; }
    public void setFastingDate(LocalDate fastingDate) { this.fastingDate = fastingDate; }
    public void setFasting(boolean fasting) { isFasting = fasting; }
    public void setBreakingTime(LocalTime breakingTime) { this.breakingTime = breakingTime; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return String.format("FastingRecord{user=%s, date=%s, fasting=%s}", 
            user.getEmail(), fastingDate, isFasting);
    }
}