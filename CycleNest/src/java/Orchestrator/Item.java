/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

/**
 *
 * @author charlotte
 */
public class Item {
    
    private int itemID;
    private int ownerID;
    private String name;
    private enum Category {
        TRAVEL
    };
    private Category category;
    private String locationPostcode; 
    private String locationCoordinates;
    private int dailyRate;
    private boolean availability = true;
    private enum Condition {
        PERFECT,
        GOOD,
        USED,
        POOR
    };
    private Condition condition;
    private String description;
    
    //constructor used to inzilise object
    public Item(int itemID,int ownerID, String name, Category cat, String locationPostcode, 
            String locationCoordinates, int dailyRate, boolean availability, Condition condition, String description ){
        this.itemID = itemID;
        this.ownerID = ownerID;
        this.name = name;
        this.category  = cat;
        this.locationPostcode = locationPostcode;
        this.locationCoordinates = locationCoordinates;
        this.dailyRate = dailyRate;     
        this.availability = availability;
        this.condition = condition;     
        this.description = description;
        

    }
    
    //getters:
    public int getItemID() { return itemID; }
    public int getOwnerID() { return ownerID; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public String getLocationPostcode() { return locationPostcode; }
    public String getLocationCoordinates() { return locationCoordinates; }
    public int getDailyRate() { return dailyRate; }
    public boolean isAvailability() { return availability; }
    public Condition getCondition() { return condition; }
    public String getDescription() { return description; }
    
    //setters:
    public void setItemID(int itemID) { this.itemID = itemID; }
    public void setOwnerID(int ownerID) { this.ownerID = ownerID; }
    public void setName(String name) { this.name = name; }
    public void setCategory(Category category) { this.category = category; }
    public void setLocationPostcode(String locationPostcode) { this.locationPostcode = locationPostcode; }
    public void setLocationCoordinates(String locationCoordinates) { this.locationCoordinates = locationCoordinates; }
    public void setDailyRate(int dailyRate) { this.dailyRate = dailyRate; }
    public void setAvailability(boolean availability) { this.availability = availability; }
    public void setCondition(Condition condition) { this.condition = condition; }
    public void setDescription(String description) { this.description = description; }

}
