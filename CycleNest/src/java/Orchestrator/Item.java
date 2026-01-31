/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Item class for CycleNest rental items
 * @author charlotte
 */
public class Item {
    
    @JsonProperty("id")
    private String id;
    
    @JsonProperty("itemID")
    private int itemID;
    
    @JsonProperty("ownerID")
    private int ownerID;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("category")
    private String category;  // Changed from enum to String for JSON
    
    @JsonProperty("postcode")
    private String postcode; 
    
    @JsonProperty("latlatitude")
    private double latitude; 
    
    @JsonProperty("longitude")
    private double longitude;  
    
    @JsonProperty("location")
    private double location; 
    
    @JsonProperty("dailyRate")
    private int dailyRate;
    
    @JsonProperty("availability")
    private boolean availability = true;
    
    @JsonProperty("condition")
    private String condition;  // Changed from enum to String for JSON
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("_id")
    private String _id;
    
     @JsonProperty("_id")
    private boolean isAvailable;
    
    // Default constructor
    public Item() {}
    
    // Constructor with parameters
    public Item(int itemID, int ownerID, String name, String category, String postcode, 
            double lat, double lon, int dailyRate, boolean availability, 
            String condition, String description, boolean isAvailable) {
        this.id = String.valueOf(itemID);
        this.itemID = itemID;
        this.ownerID = ownerID;
        this.name = name;
        this.category = category;
        this.postcode = postcode;
        this.latitude = lat;
        this.longitude = lon;
        this.dailyRate = dailyRate;     
        this.availability = availability;
        this.condition = condition;     
        this.description = description;
        this._id = _id;
        this.isAvailable = isAvailable;
    }
    
    // Getters 
    public String getId() { return id; }
    public int getItemID() { return itemID; }
    public int getOwnerID() { return ownerID; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getPostcode() { return postcode; }
    public double getLatitude() { return latitude; }  
    public double getLongitude() { return longitude; }  
    public int getDailyRate() { return dailyRate; }
    public boolean isAvailability() { return availability; }
    public String getCondition() { return condition; }
    public String getDescription() { return description; }
    public String get_id() { return _id; }
    public double getLocation() {return location;}
    public boolean getAvailability() {return isAvailable;}
    
    // Setters
    public void setId(String id) { this.id = id; }
    public void setItemID(int itemID) { 
        this.itemID = itemID;
        this.id = String.valueOf(itemID);
    }
    public void setOwnerID(int ownerID) { this.ownerID = ownerID; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPostcode(String postcode) { this.postcode = postcode; }
    public void setLatitude(double lat) { this.latitude = lat; }
    public void setLongitude(double lon) { this.longitude = lon; }
    public void setDailyRate(int dailyRate) { this.dailyRate = dailyRate; }
    public void setAvailability(boolean availability) { this.availability = availability; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setDescription(String description) { this.description = description; }
    public void set_id(String _id) {this._id = _id;}
    public void setLocation(double location) {this.location = location;}
}
