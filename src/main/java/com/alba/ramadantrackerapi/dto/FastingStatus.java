package com.alba.ramadantrackerapi.dto;

import java.time.LocalTime;

public class FastingStatus {
    private boolean fasting;
    private LocalTime breakingTime;
    private String status; // "FASTING", "BROKE_FAST", "NOT_FASTING"
    private int currentStreak;
    private int totalFastingDays;
    
    // Constructors
    public FastingStatus() {}
    
    public FastingStatus(boolean fasting, String status) {
        this.fasting = fasting;
        this.status = status;
    }
    
    // Getters & Setters
    public boolean isFasting() { return fasting; }
    public void setFasting(boolean fasting) { this.fasting = fasting; }
    
    public LocalTime getBreakingTime() { return breakingTime; }
    public void setBreakingTime(LocalTime breakingTime) { this.breakingTime = breakingTime; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }
    
    public int getTotalFastingDays() { return totalFastingDays; }
    public void setTotalFastingDays(int totalFastingDays) { this.totalFastingDays = totalFastingDays; }
}