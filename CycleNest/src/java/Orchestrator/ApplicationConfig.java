/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;

/**
 * JAX-RS Application Configuration
 * Configures Jackson for JSON serialization and disables MOXy
 */
@ApplicationPath("api")
public class ApplicationConfig extends Application {
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new HashSet<>();
        
        // Add your REST resource
        resources.add(OrchestratorResource.class);
        
        // Add Jackson JSON provider (this will handle JSON serialization)
        resources.add(com.fasterxml.jackson.jaxrs.json.JacksonJsonProvider.class);
        
        return resources;
    }
    
    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> properties = new HashMap<>();
        
        // DISABLE MOXy JSON provider (this is the key!)
        properties.put("jersey.config.server.disableMoxyJson", true);
        
        // Enable Jackson
        properties.put("jersey.config.server.provider.classnames", 
                      "com.fasterxml.jackson.jaxrs.json.JacksonJsonProvider");
        
        return properties;
    }
}
