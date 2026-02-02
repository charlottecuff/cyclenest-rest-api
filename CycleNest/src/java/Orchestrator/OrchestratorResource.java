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
    
    private Database database;
    private LocationService locationService;
    private RabbitMQLogger logger;

    @Context
    private UriInfo context;

    public OrchestratorResource() {
        System.out.println("OrchestratorResource initialized");
        this.database = Database.getInstance();
        this.locationService = new LocationService();
        this.logger = RabbitMQLogger.getInstance();
    }

    /**
     * GET all available items
     */
    @GET
    @Path("items")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllItems() {
        logger.logApiRequest("GET", "/api/Orchestrator/items", null);
        
        try {
            if (database == null) {
                logger.logError("OrchestratorResource", "Database is NULL");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\":\"Database not initialized\"}")
                        .build();
            }
            
            List<Item> items = database.getAllItems();
            logger.logApiResponse("/api/Orchestrator/items", 200, items.size());
            
            return Response.ok(items).build();
            
        } catch (Exception e) {
            logger.logError("getAllItems", e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * GET items with filters
     * 
     */
    @GET
    @Path("items/search")
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchItems(
            @QueryParam("category") String category,
            @QueryParam("maxPrice") Double maxPrice,
            @QueryParam("location") String location) {
        
        String params = String.format("category=%s, maxPrice=%s, location=%s", 
                                     category, maxPrice, location);
        logger.logApiRequest("GET", "/api/Orchestrator/items/search", params);
        
        try {
            List<Item> items = database.getItemsByFilter(category, maxPrice, location);
            logger.logApiResponse("/api/Orchestrator/items/search", 200, items.size());
            return Response.ok(items).build();
            
        } catch (Exception e) {
            logger.logError("searchItems", e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * GET single item by ID
     * 
     */
    @GET
    @Path("items/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getItem(@PathParam("id") String id) {
        logger.logApiRequest("GET", "/api/Orchestrator/items/" + id, null);
        
        try {
            Item item = database.getItemById(id);
            
            if (item == null) {
                logger.logApiResponse("/api/Orchestrator/items/" + id, 404, 0);
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Item not found\"}")
                        .build();
            }
            
            logger.logApiResponse("/api/Orchestrator/items/" + id, 200, 1);
            return Response.ok(item).build();
            
        } catch (Exception e) {
            logger.logError("getItem", e.getMessage());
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
        logger.logApiRequest("POST", "/api/Orchestrator/items/" + id + "/request", null);
        
        try {
            boolean success = database.requestRentItem(id);
            
            if (success) {
                logger.logDatabaseOperation("REQUEST_ITEM", "Item " + id + " marked as unavailable", true);
                logger.logApiResponse("/api/Orchestrator/items/" + id + "/request", 200, 1);
                return Response.ok("{\"message\":\"Item requested successfully\"}").build();
            } else {
                logger.logDatabaseOperation("REQUEST_ITEM", "Item " + id + " not available", false);
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"Item not available\"}")
                        .build();
            }
        } catch (Exception e) {
            logger.logError("requestItem", e.getMessage());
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
        logger.logApiRequest("POST", "/api/Orchestrator/items/" + id + "/cancel", null);
        
        try {
            boolean success = database.cancelItem(id);
            if (success) {
                logger.logDatabaseOperation("CANCEL_ITEM", "Item " + id + " marked as available", true);
                logger.logApiResponse("/api/Orchestrator/items/" + id + "/cancel", 200, 1);
                return Response.ok("{\"message\":\"Request cancelled successfully\"}").build();
            } else {
                logger.logDatabaseOperation("CANCEL_ITEM", "Item " + id + " not found", false);
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"Item not found\"}")
                        .build();
            }
        } catch (Exception e) {
            logger.logError("cancelRequest", e.getMessage());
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
        
        String params = String.format("lat=%s, lon=%s, maxDistance=%s", 
                                     latitude, longitude, maxDistanceKm);
        logger.logApiRequest("GET", "/api/Orchestrator/items/nearby", params);
        
        if (latitude == null || longitude == null) {
            logger.logError("getItemsNearby", "Missing required parameters");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Missing required parameters: lat and lon\"}").build();
        }
        
        try {
            List<Item> allItems = database.getAllItems();
            List<ItemsWithCalDistance> itemsWithDistance = 
                locationService.calculateDistances(latitude, longitude, allItems);
            
            List<ItemsWithCalDistance> nearbyItems = new ArrayList<>();
            for (ItemsWithCalDistance item : itemsWithDistance) {
                if (item.getDistanceKm() <= maxDistanceKm) {
                    nearbyItems.add(item);
                }
            }
            
            nearbyItems.sort((a, b) -> Double.compare(a.getDistanceKm(), b.getDistanceKm()));
            
            logger.logApiResponse("/api/Orchestrator/items/nearby", 200, nearbyItems.size());
            return Response.ok(nearbyItems).build();
            
        } catch (Exception e) {
            logger.logError("getItemsNearby", e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }
}
