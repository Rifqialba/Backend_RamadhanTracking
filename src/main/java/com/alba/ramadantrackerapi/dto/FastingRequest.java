package com.alba.ramadantrackerapi.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class FastingRequest {
    private LocalDate date;
    private boolean fasting;
    private LocalTime breakingTime;
    
    // Constructors
    public FastingRequest() {}
    
    public FastingRequest(LocalDate date, boolean fasting) {
        this.date = date;
        this.fasting = fasting;
    }
    
    // Getters & Setters
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public boolean isFasting() { return fasting; }
    public void setFasting(boolean fasting) { this.fasting = fasting; }
    
    public LocalTime getBreakingTime() { return breakingTime; }
    public void setBreakingTime(LocalTime breakingTime) { this.breakingTime = breakingTime; }
}