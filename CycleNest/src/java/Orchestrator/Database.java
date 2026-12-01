/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB Atlas Database Handler
 * Implements cloud-based NoSQL storage (Coursework Requirement A.2)
 */
public class Database {
    
    /* The connection string is read from the MONGODB_URI environment variable
       so that database credentials are never stored in source code. */
    private static final String CONNECTION_STRING = System.getenv("MONGODB_URI");
    
    private static final String DATABASE_NAME = "COMP30231";
    private static final String COLLECTION_NAME = "Items";
    
    private MongoCollection<Document> collection;
     
    private static Database instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private RabbitMQLogger logger;
    
    /* this is a private contstructor creating a singleton 
    
    */
    private Database(){
        System.out.println("Database instance created");
        
        initializeClient();
    }
     
    public static Database getInstance(){
        if(instance == null){
            instance = new Database();
        }
        return instance;
    }
    
    private void initializeClient() {
        System.out.println("Connecting to MongoDB Atlas...");
        
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            collection = database.getCollection(COLLECTION_NAME);
            // Test connection
            database.runCommand(new Document("ping", 1));
            System.out.println(" MongoDB Atlas connected successfully!");
            
            // Debug: Check what's in the database
            debugCheckData();
            
        } catch (Exception e) {
            System.err.println("MongoDB connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void debugCheckData() {
        System.out.println("========================================");
        System.out.println("DEBUG: Checking MongoDB data");
        System.out.println("========================================");
        
        try {
            // Count total documents
            long totalCount = collection.countDocuments();
            System.out.println(" Total documents: " + totalCount);
            
            // Get first document to see structure
            Document firstDoc = collection.find().limit(1).first();
            if (firstDoc != null) {
                System.out.println("First document structure:");
                System.out.println(firstDoc.toJson());
            }
            
            // Test different availability field names
            long availableCount = collection.countDocuments(Filters.eq("available", true));
            System.out.println(" Documents with 'available: true': " + availableCount);
            
            long availabilityCount = collection.countDocuments(Filters.eq("availability", true));
            System.out.println("Documents with 'availability: true': " + availabilityCount);
            
            System.out.println("========================================");
            
        } catch (Exception e) {
            System.err.println(" Debug error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Item> getAllItems(){
        System.out.println("getAllItems() called");
        List<Item> items = new ArrayList<>();
        
        if (collection == null) {
            System.err.println(" MongoDB not connected!");
            return items;
        }
        
        try {
            // Query for available items (check both field names)
            Bson filter = Filters.or(
                Filters.eq("available", true),
                Filters.eq("availability", true)
            );
            
            FindIterable<Document> results = collection.find(filter);
            
            for (Document doc : results) {
                items.add(documentToItem(doc));
            }
            
            System.out.println("Retrieved " + items.size() + " items");
            
        } catch(Exception e){
            System.err.println(" Error in getAllItems(): " + e.getMessage());
            e.printStackTrace();
        }
        
        return items;
    }
    
    public List<Item> getItemsByFilter(String category, Double maxPrice, String location){
        System.out.println("getItemsByFilter() called - category: " + category + ", maxPrice: " + maxPrice + ", location: " + location);
        List<Item> items = new ArrayList<>();
        
        if (collection == null) return items;
        
        try {
            List<Bson> filters = new ArrayList<>();
            
            // Add availability filter (check both field names)
            filters.add(Filters.or(
                Filters.eq("available", true),
                Filters.eq("availability", true)
            ));
            
            if (category != null && !category.isEmpty()) {
                filters.add(Filters.eq("category", category));
            }
            
            if (maxPrice != null) {
                filters.add(Filters.or(
                    Filters.lte("dailyRate", maxPrice),
                    Filters.lte("daily_rate", maxPrice)
                ));
            }
            
            if (location != null && !location.isEmpty()) {
                filters.add(Filters.or(
                    Filters.eq("postcode", location),
                    Filters.eq("location", location)
                ));
            }
            
            FindIterable<Document> results = collection.find(Filters.and(filters));
            
            for (Document doc : results) {
                items.add(documentToItem(doc));
            }
            
            System.out.println(" Retrieved " + items.size() + " filtered items");
            
        } catch(Exception e){
            System.err.println(" Error in getItemsByFilter(): " + e.getMessage());
            e.printStackTrace();
        }
        
        return items;
    }
    
    public Item getItemById(String itemId){
        if (collection == null) return null;
        
        try {
            Document doc = collection.find(Filters.eq("_id", itemId)).first();
            return doc != null ? documentToItem(doc) : null;
        } catch (Exception e) {
            System.err.println(" Error getting item by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean requestRentItem(String itemId){
        if (collection == null) return false;
        
        try {
            // Find available item
            Document doc = collection.find(
                Filters.and(
                    Filters.eq("_id", itemId),
                    Filters.or(
                        Filters.eq("available", true),
                        Filters.eq("availability", true)
                    )
                )
            ).first();
            
            if (doc == null) {
                System.err.println(" Item not found or not available");
                return false;
            }
            
            // Update availability (use whichever field exists)
            if (doc.containsKey("available")) {
                collection.updateOne(
                    Filters.eq("_id", itemId),
                    Updates.set("available", false)
                );
            } else {
                collection.updateOne(
                    Filters.eq("_id", itemId),
                    Updates.set("availability", false)
                );
            }
            
            System.out.println(" Item requested successfully");
            return true;
            
        } catch(Exception e){
            System.err.println(" Error requesting item: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean cancelItem(String itemId){
        if (collection == null) return false;
        
        try {
            Document doc = collection.find(Filters.eq("_id", itemId)).first();
            
            if (doc == null) {
                System.err.println(" Item not found");
                return false;
            }
            
            // Update availability (use whichever field exists)
            if (doc.containsKey("available")) {
                collection.updateOne(
                    Filters.eq("_id", itemId),
                    Updates.set("available", true)
                );
            } else {
                collection.updateOne(
                    Filters.eq("_id", itemId),
                    Updates.set("availability", true)
                );
            }
            
            System.out.println(" Request cancelled successfully");
            return true;
            
        } catch(Exception e){
            System.err.println("Error cancelling request: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get items within a geographical bounding box (OPTIMIZED) PART C
     * A bounding box is a rectangular area defined by minimum and maximum latitude and 
     * longitude coordinates. 
     * It's used to filter 
     * geographical data efficiently by creating a "box" around a point of interest, and for this intance it 
     * helps to find items available for rent nearby.
     */
    public List<Item> getItemsInBoundingBox(
            double minLat, double maxLat, 
            double minLon, double maxLon) {
        
        try {
            MongoCollection<Document> collection = database.getCollection("items");
            
            // Build filter for bounding box
            Bson filter = Filters.and(
                Filters.gte("latlatitude", minLat),
                Filters.lte("latlatitude", maxLat),
                Filters.gte("longitude", minLon),
                Filters.lte("longitude", maxLon),
                Filters.eq("availability", true)
            );
            
            List<Item> items = new ArrayList<>();
            for (Document doc : collection.find(filter)) {
                items.add(documentToItem(doc));
            }
            
            logger.logDatabaseOperation("GET_BOUNDING_BOX", 
                "Retrieved " + items.size() + " items", true);
            
            return items;
            
        } catch (Exception e) {
            logger.logError("getItemsInBoundingBox", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    private Item documentToItem(Document doc) {
        Item item = new Item();
        
        // Handle _id
        item.setId(doc.getString("_id"));
        
        // Handle item_id / itemID
        Integer itemID = doc.getInteger("itemID");
        if (itemID == null) {
            itemID = doc.getInteger("item_id", 0);
        }
        item.setItemID(itemID);
        
        // Handle owner_id / ownerID
        Integer ownerID = doc.getInteger("ownerID");
        if (ownerID == null) {
            String ownerStr = doc.getString("owner_id");
            if (ownerStr != null) {
                try {
                    ownerID = Integer.parseInt(ownerStr.replace("u", ""));
                } catch (NumberFormatException e) {
                    ownerID = 0;
                }
            } else {
                ownerID = 0;
            }
        }
        item.setOwnerID(ownerID);
        
        // Handle name
        item.setName(doc.getString("name"));
        
        // Handle category
        item.setCategory(doc.getString("category"));
        
        // Handle postcode / location
        String postcode = doc.getString("postcode");
        if (postcode == null) {
            postcode = doc.getString("location");
        }
        item.setPostcode(postcode);
        
        // Handle lat/lon or latitude/longitude
        Double lat = doc.getDouble("lat");
        if (lat == null) {
            lat = doc.getDouble("latitude");
        }
        item.setLatitude(lat);
        
        Double lon = doc.getDouble("lon");
        if (lon == null) {
            lon = doc.getDouble("longitude");
        }
        item.setLongitude(lon);
        
        // Handle dailyRate / daily_rate
        Integer dailyRate = doc.getInteger("dailyRate");
        if (dailyRate == null) {
            Double dailyRateDouble = doc.getDouble("daily_rate");
            if (dailyRateDouble != null) {
                dailyRate = dailyRateDouble.intValue();
            } else {
                dailyRate = 0;
            }
        }
        item.setDailyRate(dailyRate);
        
        // Handle availability / available
        Boolean availability = doc.getBoolean("availability");
        if (availability == null) {
            availability = doc.getBoolean("available", true);
        }
        item.setAvailability(availability);
        
        // Handle condition
        item.setCondition(doc.getString("condition"));
        
        // Handle description
        item.setDescription(doc.getString("description"));
        
        return item;
    }
    
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println(" MongoDB connection closed");
        }
    }
}
