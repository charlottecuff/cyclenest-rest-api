/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import Orchestrator.Item;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

/**
 * Local MongoDB NoSQL Database
 * Connects to containerized MongoDB instance
 */
public class LocalDB {
    
    private static LocalDB instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> itemsCollection;
    
    private LocalDB() {
        System.out.println("Initializing Local MongoDB...");
        
        // Connect to local MongoDB container (runs on localhost:27017)
        String connectionString = "mongodb://localhost:27017";
        this.mongoClient = MongoClients.create(connectionString);
        this.database = mongoClient.getDatabase("cyclenest");
        this.itemsCollection = database.getCollection("items");
        
        System.out.println(" Connected to local MongoDB");
        System.out.println(" Database: cyclenest");
        System.out.println(" Collection: items");
    }
    
    public static LocalDB getInstance() {
        if (instance == null) {
            instance = new LocalDB();
        }
        return instance;
    }
    
    /**
     * Get all items from database
     */
    public List<Item> getAllItems() {
        System.out.println("Fetching all items from local DB...");
        List<Item> items = new ArrayList<>();
        
        try {
            // DEBUG: Check connection
            long count = itemsCollection.countDocuments();
            System.out.println(" Total documents in collection: " + count);
            
            for (Document doc : itemsCollection.find()) {
                System.out.println(" Raw document: " + doc.toJson());
                Item item = documentToItem(doc);
                System.out.println("Converted item: " + item.getName());
                items.add(item);
            }
            System.out.println(" Retrieved " + items.size() + " items");
        } catch (Exception e) {
            System.err.println(" Error fetching items: " + e.getMessage());
            e.printStackTrace();
        }
        
        return items;
    }
    
    /**
     * Get items by category
     */
    public List<Item> getItemsByFilter(String category, double maxPrice, String location){
        System.out.println(" Searching for category: " + category);
        List<Item> items = new ArrayList<>();
        
        try {
            Document filter = new Document("category", category);
            for (Document doc : itemsCollection.find(filter)) {
                items.add(documentToItem(doc));
            }
            System.out.println("Found " + items.size() + " items in category: " + category);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        
        return items;
    }
    
    /**
     * Get items by category
     */
    public List<Item> getItemsByCategory(String category) {
        System.out.println(" Searching for category: " + category);
        List<Item> items = new ArrayList<>();
        
        try {
            Document filter = new Document("category", category);
            for (Document doc : itemsCollection.find(filter)) {
                items.add(documentToItem(doc));
            }
            System.out.println("Found " + items.size() + " items in category: " + category);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        
        return items;
    }
    
    /**
     * Get items by max price
     */
    public List<Item> getItemsByMaxPrice(double maxPrice) {
        System.out.println(" Searching for items under £" + maxPrice);
        List<Item> items = new ArrayList<>();
        
        try {
            Document filter = new Document("dailyRate", new Document("$lte", maxPrice));
            for (Document doc : itemsCollection.find(filter)) {
                items.add(documentToItem(doc));
            }
            System.out.println("Found " + items.size() + " items under £" + maxPrice);
        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
        }
        
        return items;
    }
    
    /**
     * Get items by location
     */
    public List<Item> getItemsByLocation(String location) {
        System.out.println("Searching for items in: " + location);
        List<Item> items = new ArrayList<>();
        
        try {
            Document filter = new Document("location", location);
            for (Document doc : itemsCollection.find(filter)) {
                items.add(documentToItem(doc));
            }
            System.out.println("Found " + items.size() + " items in: " + location);
        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
        }
        
        return items;
    }
    
    /**
     * Get single item by ID
     */
    public Item getItemById(String itemId) {
        System.out.println("Fetching item: " + itemId);
        
        try {
            Document filter = new Document("_id", itemId);
            Document doc = itemsCollection.find(filter).first();
            
            if (doc != null) {
                System.out.println(" Found item: " + doc.getString("name"));
                return documentToItem(doc);
            } else {
                System.out.println(" Item not found: " + itemId);
                return null;
            }
        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            return null;
        }
    }
    
    public boolean requestRentItem(String itemID) {
        //todo:
        return false;
    }
    
    public boolean cancelItem(String id){
        //todo:
        return false;
    }
    
    /**
     * Convert MongoDB Document to Item object
     */
    private Item documentToItem(Document doc) {
        Item item = new Item();
        item.setId(doc.getString("_id"));
        item.setItemID(doc.getInteger("itemID", 0));
        item.setOwnerID(doc.getInteger("ownerID", 0));
        item.setName(doc.getString("name"));
        item.setCategory(doc.getString("category"));
        item.setPostcode(doc.getString("postcode"));
        item.setDailyRate(doc.getInteger("dailyRate", 0)); 
        item.setAvailability(doc.getBoolean("available", true));
        item.setCondition(doc.getString("condition"));
        item.setDescription(doc.getString("description"));
        return item;
    }
    
    /**
     * Close database connection
     */
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("MongoDB connection closed");
        }
    }
}
