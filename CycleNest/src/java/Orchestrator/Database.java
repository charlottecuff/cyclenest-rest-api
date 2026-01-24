/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

/**
 *
 * @author charlotte
 */
public class Database {
    
    private static final String ENDPOINT = System.getenv("COSMOS_DB_ENDPOINT"); 
    private static final String KEY = System.getenv("COSMOS_DB_KEY"); // find it under Azure Cosmos DB dashboard -> keys    /Users/charlotte/Documents/repos/personal/COMP30231_CWK/CycleNest/.env
    private static final String DATABASE_NAME = System.getenv("COSMOS_DB_DATABASE");
    private static final String CONTAINER_NAME = System.getenv("COSMOS_DB_CONTAINER");
    
}
