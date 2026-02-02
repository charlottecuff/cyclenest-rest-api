/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/WebServices/GenericResource.java to edit this template
 */
package Orchestrator;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * REST Web Service for CycleNest
 * Part A.1: REST Service Implementation
 */
@Path("Orchestrator")
public class OrchestratorResource {
    
    private Database database;  // Changed from LocalDB to Database (MongoDB Atlas)
    private LocationService locationService;

    @Context
    private UriInfo context;

    public OrchestratorResource() {
        System.out.println("OrchestratorResource initialized");
        this.database = Database.getInstance();  // Now uses MongoDB Atlas
        this.locationService = new LocationService();
    }

    /**
     * GET all available items
     */
    @GET
    @Path("items")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllItems() {
        System.out.println("\n========================================");
        System.out.println("API CALL: GET /api/Orchestrator/items");
        System.out.println("========================================");
        
        try {
            if (database == null) {
                System.err.println("Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            List<Item> items = database.getAllItems();
            System.out.println("Retrieved " + items.size() + " items from MongoDB Atlas");
            System.out.println("========================================\n");
            
            return Response.ok(items).build();
            
        } catch (Exception e) {
            System.err.println("ERROR in getAllItems():");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================\n");
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * GET items with filters
     * USE @javax.ws.rs.QueryParam NOT @azure.QueryParam
     */
    @GET
    @Path("items/search")
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchItems(
            @QueryParam("category") String category,
            @QueryParam("maxPrice") Double maxPrice,
            @QueryParam("location") String location) {
        
        System.out.println("\n========================================");
        System.out.println("API CALL: GET /api/Orchestrator/items/search");
        System.out.println("   category: " + category);
        System.out.println("   maxPrice: " + maxPrice);
        System.out.println("   location: " + location);
        System.out.println("========================================");
        
        try {
            if (database == null) {
                System.err.println("Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            List<Item> items = database.getItemsByFilter(category, maxPrice, location);
            System.out.println("Retrieved " + items.size() + " filtered items");
            System.out.println("========================================\n");
            
            return Response.ok(items).build();
            
        } catch (Exception e) {
            System.err.println("ERROR in searchItems():");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================\n");
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * GET single item by ID
     * USE @javax.ws.rs.PathParam NOT @azure.PathParam
     */
    @GET
    @Path("items/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getItem(@PathParam("id") String id) {
        System.out.println("\n========================================");
        System.out.println("API CALL: GET /api/Orchestrator/items/" + id);
        System.out.println("========================================");
        
        try {
            if (database == null) {
                System.err.println("Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            Item item = database.getItemById(id);
            
            if (item == null) {
                System.out.println("Item not found: " + id);
                System.out.println("========================================\n");
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Item not found\"}")
                        .build();
            }
            
            System.out.println("Item found: " + item.getName());
            System.out.println("========================================\n");
            return Response.ok(item).build();
            
        } catch (Exception e) {
            System.err.println("ERROR in getItem():");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================\n");
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * POST request to rent an item
     */
    @POST
    @Path("items/{id}/request")
    @Produces(MediaType.APPLICATION_JSON)
    public Response requestItem(@PathParam("id") String id) {
        System.out.println("\n========================================");
        System.out.println("API CALL: POST /api/Orchestrator/items/" + id + "/request");
        System.out.println("========================================");
        
        try {
            if (database == null) {
                System.err.println("Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            boolean success = database.requestRentItem(id);
            
            if (success) {
                System.out.println("Item requested successfully: " + id);
                System.out.println("========================================\n");
                return Response.ok("{\"message\":\"Item requested successfully\"}").build();
            } else {
                System.out.println("Item not available: " + id);
                System.out.println("========================================\n");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"Item not available\"}")
                        .build();
            }
        } catch (Exception e) {
            System.err.println("ERROR in requestItem():");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================\n");
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * POST to cancel a request
     */
    @POST
    @Path("items/{id}/cancel")
    @Produces(MediaType.APPLICATION_JSON)
    public Response cancelRequest(@PathParam("id") String id) {
        System.out.println("\n========================================");
        System.out.println("API CALL: POST /api/Orchestrator/items/" + id + "/cancel");
        System.out.println("========================================");
        
        try {
            if (database == null) {
                System.err.println("Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            boolean success = database.cancelItem(id);
            if (success) {
                System.out.println("Request cancelled successfully: " + id);
                System.out.println("========================================\n");
                return Response.ok("{\"message\":\"Request cancelled successfully\"}").build();
            } else {
                System.out.println("Item not found: " + id);
                System.out.println("========================================");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"Item not found\"}")
                        .build();
            }
        } catch (Exception e) {
            System.err.println("ERROR in cancelRequest():");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================\n");
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * GET items near user location
     * Part B: External API Integration (OSRM)
     */
    @GET
    @Path("items/nearby")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getItemsNearby(
            @QueryParam("lat") Double latitude,
            @QueryParam("lon") Double longitude,
            @QueryParam("maxDistance") @DefaultValue("100") Double maxDistanceKm) {
        
        System.out.println("\n========================================");
        System.out.println("API CALL: GET /items/nearby");
        System.out.println("User location: (" + latitude + ", " + longitude + ")");
        System.out.println("Max distance: " + maxDistanceKm + " km");
        System.out.println("========================================");
        
        // Validate inputs
        if (latitude == null || longitude == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Missing required parameters: lat and lon\"}").build();
        }
        
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Invalid coordinates\"}").build();
        }
        
        try {
            // Get all items from database
            List<Item> allItems = database.getAllItems();
            
            if (allItems.isEmpty()) {
                return Response.ok("[]").build();
            }
            
            // Calculate distances using OSRM
            List<ItemsWithCalDistance> itemsWithDistance = 
                locationService.calculateDistances(latitude, longitude, allItems);
            
            // Filter by max distance
            List<ItemsWithCalDistance> nearbyItems = new ArrayList<>();
            for (ItemsWithCalDistance item : itemsWithDistance) {
                if (item.getDistanceKm() <= maxDistanceKm) {
                    nearbyItems.add(item);
                }
            }
            
            // Sort by distance (closest first)
            nearbyItems.sort((a, b) -> Double.compare(a.getDistanceKm(), b.getDistanceKm()));
            
            System.out.println("Found " + nearbyItems.size() + " items within " + maxDistanceKm + " km");
            
            return Response.ok(nearbyItems).build();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }
}
