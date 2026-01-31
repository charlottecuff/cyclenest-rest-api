/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 *
 * @author charlotte
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OSRMResponse {
    
    private String code;
    private List<List<Double>> distances; // in meters
    private List<List<Double>> durations; // in seconds
    private List<Location> sources;
    private List<Location> destinations;
    
    // Getters:
    public String getCode() {
        return code;
    }
    public List<List<Double>> getDistances() {
        return distances;
    }
    public List<List<Double>> getDurations() {
        return durations;
    }
    public List<Location> getSources() {
        return sources;
    }
    public List<Location> getDestinations() {
        return destinations;
    }
    
    // Setters:
    public void setCode(String code) {
        this.code = code;
    }
    public void setDistances(List<List<Double>> distances) {
        this.distances = distances;
    }
    public void setDurations(List<List<Double>> durations) {
        this.durations = durations;
    }
    public void setSources(List<Location> sources) {
        this.sources = sources;
    }
    public void setDestinations(List<Location> destinations) {
        this.destinations = destinations;
    }
    
    /**
     * Inner class for location coordinates
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        private String hint;
        private double distance;
        private String name;
        private List<Double> location; // [longitude, latitude]
        
        //getters:
        public String getHint() {
            return hint;
        }
        public double getDistance() {
            return distance;
        }
        public String getName() {
            return name;
        }
          public List<Double> getLocation() {
            return location;
        }
        
        //setters:
        public void setHint(String hint) {
            this.hint = hint;
        }
        public void setDistance(double distance) {
            this.distance = distance;
        }
        public void setName(String name) {
            this.name = name;
        }
        public void setLocation(List<Double> location) {
            this.location = location;
        }
    }
}