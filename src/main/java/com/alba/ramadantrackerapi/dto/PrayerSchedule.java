package com.alba.ramadantrackerapi.dto;

public class PrayerSchedule {
    private String date;
    private String city;
    private String imsak;
    private String subuh;
    private String dzuhur;
    private String ashar;
    private String maghrib;
    private String isya;
    
    // Constructors
    public PrayerSchedule() {}
    
    public PrayerSchedule(String city, String imsak, String maghrib) {
        this.city = city;
        this.imsak = imsak;
        this.maghrib = maghrib;
    }
    
    // Getters & Setters
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getImsak() { return imsak; }
    public void setImsak(String imsak) { this.imsak = imsak; }
    
    public String getSubuh() { return subuh; }
    public void setSubuh(String subuh) { this.subuh = subuh; }
    
    public String getDzuhur() { return dzuhur; }
    public void setDzuhur(String dzuhur) { this.dzuhur = dzuhur; }
    
    public String getAshar() { return ashar; }
    public void setAshar(String ashar) { this.ashar = ashar; }
    
    public String getMaghrib() { return maghrib; }
    public void setMaghrib(String maghrib) { this.maghrib = maghrib; }
    
    public String getIsya() { return isya; }
    public void setIsya(String isya) { this.isya = isya; }
}