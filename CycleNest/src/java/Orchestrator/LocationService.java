/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author charlotte
 * Service to calculate distances using OSRM Table API
 */
public class LocationService {
    
    private static final String OSRM_BASE_URL = "http://router.project-osrm.org/table/v1/driving/";
    private static final int TIMEOUT = 5000; // 5 seconds
    private final ObjectMapper objectMapper;
    
    public LocationService() {
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Calculate distances from user location to multiple items
     * @param userLat User latitude
     * @param userLon User longitude
     * @param items List of items with coordinates
     * @return List of items with distance and duration added
     */
    public List<ItemsWithCalDistance> calculateDistances(double userLat, double userLon, List<Item> items) {
        System.out.println(" Calculating distances from user (" + userLat + ", " + userLon + ")");
        
        List<ItemsWithCalDistance> results = new ArrayList<>();
        
        try {
            // Build coordinates string: user;item1;item2;item3
            StringBuilder coordinates = new StringBuilder();
            coordinates.append(userLon).append(",").append(userLat); // User location (source)
            
            for (Item item : items) {
                coordinates.append(";")
                          .append(item.getLongitude())
                          .append(",")
                          .append(item.getLatitude());
            }
            
            // Build OSRM URL
            String urlString = OSRM_BASE_URL + coordinates.toString() + 
                             "?sources=0&annotations=distance,duration";
            
            System.out.println(" OSRM Request: " + urlString);
            
            // Make HTTP request
            String jsonResponse = makeHttpRequest(urlString);
            
            // Parse JSON response
            OSRMResponse osrmResponse = objectMapper.readValue(jsonResponse, OSRMResponse.class);
            
            if ("Ok".equals(osrmResponse.getCode())) {
                List<List<Double>> distances = osrmResponse.getDistances();
                List<List<Double>> durations = osrmResponse.getDurations();
                
                // distances[0] contains distances from user to all items
                for (int i = 0; i < items.size(); i++) {
                    Item item = items.get(i);
                    double distanceMeters = distances.get(0).get(i + 1); // +1 because index 0 is user
                    double durationSeconds = durations.get(0).get(i + 1);
                    
                    ItemsWithCalDistance itemWithDistance = new ItemsWithCalDistance(
                        item,
                        distanceMeters / 1000.0, // Convert to km
                        durationSeconds / 60.0    // Convert to minutes
                    );
                    
                    results.add(itemWithDistance);
                    System.out.println("✓ " + item.getName() + ": " + 
                                     String.format("%.2f km, %.0f min", 
                                     itemWithDistance.getDistanceKm(), 
                                     itemWithDistance.getDurationMinutes()));
                }
            } else {
                System.err.println(" OSRM returned error code: " + osrmResponse.getCode());
                // Fallback to Haversine formula
                results = calculateHaversineDistances(userLat, userLon, items);
            }
            
        } catch (Exception e) {
            System.err.println(" Error calling OSRM: " + e.getMessage());
            e.printStackTrace();
            // Fallback to Haversine formula
            results = calculateHaversineDistances(userLat, userLon, items);
        }
        
        return results;
    }
    
    /**
     * Make HTTP GET request with timeout
     */
    private String makeHttpRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TIMEOUT);
        conn.setReadTimeout(TIMEOUT);
        
        int responseCode = conn.getResponseCode();
        
        if (responseCode != 200) {
            throw new RuntimeException("HTTP error code: " + responseCode);
        }
        
        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();
        
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        
        return response.toString();
    }
    
    /**
     * Fallback: Calculate straight-line distance using Haversine formula
     */
    private List<ItemsWithCalDistance> calculateHaversineDistances(double userLat, double userLon, List<Item> items) {
        System.out.println(" Using fallback Haversine distance calculation");
        
        List<ItemsWithCalDistance> results = new ArrayList<>();
        
        for (Item item : items) {
            double distance = haversineDistance(userLat, userLon, item.getLatitude(), item.getLongitude());
            // Estimate duration: assume 50 km/h average speed
            double duration = (distance / 50.0) * 60.0;
            
            ItemsWithCalDistance itemWithDistance = new ItemsWithCalDistance(item, distance, duration);
            itemWithDistance.setDistanceType("approximate");
            results.add(itemWithDistance);
        }
        
        return results;
    }
    
    /**
     * Haversine formula to calculate distance between two lat/lon points
     */
    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km
        
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
}
