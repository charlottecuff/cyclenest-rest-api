/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

/**
 * User model representing a CycleNest user
 */
public class User {
    
    private String _id;
    private int userID;
    private String name;
    private String email;
    private String phone;
    private String postcode;
    private double latitude;
    private double longitude;
    private String location;
    
    
    // Constructors
    public User() {}
    
    public User(String _id, int userID, String name, String email) {
        this._id = _id;
        this.userID = userID;
        this.name = name;
        this.email = email;
    }
    
    // Getters 
    public String get_id() {
        return _id;
    }
    public int getUserID() {
        return userID;
    }
    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
    public String getPhone() {
        return phone;
    }
    public String getPostcode() {
        return postcode;
    }
    public double getLatitude() {
        return latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public String getLocation(){
        return location;
    }
     
    
    //Setters
    public void set_id(String _id) {
        this._id = _id;
    }
    public void setUserID(int userID) {
        this.userID = userID;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public void postcode(String postcode) {
        this.postcode = postcode;
    }
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    public void setLocation(String location){
        this.location = location;
    }
    
    
    
    
    @Override
    public String toString() {
        return "User{" +
                "_id='" + _id + '\'' +
                ", userID=" + userID +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", location='" + location + '\'' +
                '}';
    }
}
