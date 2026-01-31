/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

/**
 *
 * @author charlotte
 */
public class ItemsWithCalDistance {
    private Item item;
    private double distanceKm;
    private double durationMinutes;
    private String distanceType = "driving"; // "driving" or "approximate"
    
    public ItemsWithCalDistance(Item item, double distanceKm, double durationMinutes) {
        this.item = item;
        this.distanceKm = distanceKm;
        this.durationMinutes = durationMinutes;
    }
    
    // Getters: 
    public Item getItem() {
        return item;
    }
    public double getDistanceKm() {
        return distanceKm;
    }
    public double getDurationMinutes() {
        return durationMinutes;
    }
    public String getDistanceType() {
        return distanceType;
    }
    
    // Setters:
    public void setItem(Item item) {
        this.item = item;
    }
    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }
    public void setDurationMinutes(double durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    public void setDistanceType(String distanceType) {
        this.distanceType = distanceType;
    }
}
