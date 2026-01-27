/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/WebServices/GenericResource.java to edit this template
 */
package Orchestrator;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;
import javax.annotation.processing.Generated;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * REST API Orchestrator for CycleNest
 * Implements requirements for A.1: Search, Request, and Cancel rental items
 */
@Path("orchestrator")
public class OrchestratorResource {

    @Context
    private UriInfo context;

    public OrchestratorResource() {
    }

    //testing the endpoint
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Hello from CycleNest Orchestrator!";
    }
    
    // Endpoint to get all rental items
    @GET
    @Path("/items")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllItems() {
        try {
             // Get database instance
            Database db = Database.getInstance();
            
            // Get all items from database
            List<Item> items = db.getAllItems();
            
            // Return items as JSON
            return Response.ok(items).build();
        }catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
   
    }
    
    
    
    
    
    
}
