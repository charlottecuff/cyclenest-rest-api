/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/WebServices/GenericResource.java to edit this template
 */
package Orchestrator;

import Orchestrator.Item;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * REST Web Service for CycleNest
 * Part A.1: REST Service Implementation
 */
@Path("Orchestrator")
public class OrchestratorResource {
    
    private LocalDB database;

    public OrchestratorResource() {
        System.out.println(" OrchestratorResource initialized");
        this.database = LocalDB.getInstance();
    }

    /**
     * GET all available items
     * Coursework Requirement A.1: Search for available items
     */
    @GET
    @Path("items")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllItems() {
        System.out.println("\n========================================");
        System.out.println(" API CALL: GET /api/Orchestrator/items");
        System.out.println("========================================");
        
        try {
            if (database == null) {
                System.err.println("Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            System.out.println("Calling database.getAllItems()...");
            List<Item> items = database.getAllItems();
            
            System.out.println(" Retrieved " + items.size() + " items from database");
            
            if (items.isEmpty()) {
                System.out.println("Warning: No items found");
            } else {
                System.out.println("Sample item: " + items.get(0).getName());
            }
            
            System.out.println("Returning Response.ok()...");
            Response response = Response.ok(items).build();
            System.out.println("Response created successfully");
            System.out.println("========================================\n");
            
            return response;
            
        } catch (Exception e) {
            System.err.println("ERROR in getAllItems():");
            System.err.println("   Message: " + e.getMessage());
            System.err.println("   Type: " + e.getClass().getName());
            e.printStackTrace();
            System.err.println("========================================\n");
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\", \"type\":\"" + e.getClass().getSimpleName() + "\"}")
                    .build();
        }
    }

    /**
     * GET items with filters
     * Coursework Requirement A.1: Filter by at least one criterion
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
                System.err.println(" Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            List<Item> items = database.getItemsByFilter(category, maxPrice, location);
            System.out.println(" Retrieved " + items.size() + " filtered items");
            System.out.println("========================================\n");
            
            return Response.ok(items).build();
            
        } catch (Exception e) {
            System.err.println(" ERROR in searchItems():");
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
                System.out.println(" Item not found: " + id);
                System.out.println("========================================\n");
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Item not found\"}")
                        .build();
            }
            
            System.out.println(" Item found: " + item.getName());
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
     * Coursework Requirement A.1: Request an item (creates request with "pending" status)
     */
    @POST
    @Path("items/{id}/request")
    @Produces(MediaType.APPLICATION_JSON)
    public Response requestItem(@PathParam("id") String id) {
        System.out.println("\n========================================");
        System.out.println(" API CALL: POST /api/Orchestrator/items/" + id + "/request");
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
                System.out.println(" Item requested successfully: " + id);
                System.out.println("========================================\n");
                return Response.ok("{\"message\":\"Item requested successfully\"}").build();
            } else {
                System.out.println(" Item not available: " + id);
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
     * DELETE/POST to cancel a request
     * Coursework Requirement A.1: Cancel a request (updates status to "cancelled")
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
                System.err.println("✗ Database is NULL!");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            boolean success = database.cancelItem(id);
            if (success) {
                System.out.println(" Request cancelled successfully: " + id);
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
            System.err.println(" ERROR in cancelRequest():");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================\n");
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }
    
    private String itemToJson(Item item) {
        return String.format(
            "{\"_id\":\"%s\",\"itemID\":%d,\"name\":\"%s\",\"category\":\"%s\"," +
            "\"dailyRate\":%d,\"available\":%b,\"description\":\"%s\"}",
            item.getId(), item.getItemID(), item.getName(), item.getCategory(),
            item.getDailyRate(), item.getAvailability(), item.getDescription()
        );
    }
}
