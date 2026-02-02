/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author charlotte
 * RabbitMQ Message Logger
 * Streams API and Database activity logs to RabbitMQ
 */
public class RabbitMQLogger {
    private static RabbitMQLogger instance;
    private Connection connection;
    private Channel channel;
    private static final String EXCHANGE_NAME = "cyclenest_logs";
    private static final String QUEUE_NAME = "api_activity";
    private boolean enabled = true;
    
    private RabbitMQLogger() {
        try {
            String host = System.getenv().getOrDefault("RABBITMQ_HOST", "localhost");
            int port = Integer.parseInt(System.getenv().getOrDefault("RABBITMQ_PORT", "5672"));
            String username = System.getenv().getOrDefault("RABBITMQ_USER", "admin");
            String password = System.getenv().getOrDefault("RABBITMQ_PASS", "admin123");
            
            System.out.println("========================================");
            System.out.println("Initializing RabbitMQ Logger");
            System.out.println("   Host: " + host + ":" + port);
            System.out.println("   User: " + username);
            System.out.println("========================================");
            
            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost(host);
            factory.setPort(port);
            factory.setUsername(username);
            factory.setPassword(password);
            factory.setConnectionTimeout(5000);
            
            connection = factory.newConnection();
            channel = connection.createChannel();
            
            channel.exchangeDeclare(EXCHANGE_NAME, "fanout", true);
            channel.queueDeclare(QUEUE_NAME, true, false, false, null);
            channel.queueBind(QUEUE_NAME, EXCHANGE_NAME, "");
            
            System.out.println("RabbitMQ Logger initialized successfully!");
            System.out.println("   Exchange: " + EXCHANGE_NAME);
            System.out.println("   Queue: " + QUEUE_NAME);
            System.out.println("========================================\n");
            
        } catch (Exception e) {
            System.err.println("Failed to initialize RabbitMQ Logger: " + e.getMessage());
            System.err.println("   Logging will be disabled.");
            enabled = false;
        }
    }
    
     public static RabbitMQLogger getInstance() {
        if (instance == null) {
            instance = new RabbitMQLogger();
        }
        return instance;
    }
     
     /**
     * Log API request
     */
    public void logApiRequest(String method, String endpoint, String params) {
        if (!enabled) return;
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String message = String.format(
            "[%s] API_REQUEST | %s %s | Params: %s",
            timestamp, method, endpoint, params != null ? params : "none"
        );
        
        publishMessage(message);
    }
    /**
     * Log API response
     */
    public void logApiResponse(String endpoint, int statusCode, int itemCount) {
        if (!enabled) return;
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String message = String.format(
            "[%s] API_RESPONSE | %s | Status: %d | Items: %d",
            timestamp, endpoint, statusCode, itemCount
        );
        
        publishMessage(message);
    }
    
    /**
     * Log database operation
     */
    public void logDatabaseOperation(String operation, String details, boolean success) {
        if (!enabled) return;
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String status = success ? "SUCCESS" : "FAILED";
        String message = String.format(
            "[%s] DB_OPERATION | %s | %s | %s",
            timestamp, operation, status, details
        );
        
        publishMessage(message);
    }
    
    /**
     * Log error
     */
    public void logError(String component, String errorMessage) {
        if (!enabled) return;
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String message = String.format(
            "[%s] ERROR | %s | %s",
            timestamp, component, errorMessage
        );
        
        publishMessage(message);
    }
    
    /**
     * Publish message to RabbitMQ
     */
    private void publishMessage(String message) {
        try {
            channel.basicPublish(
                EXCHANGE_NAME,
                "",
                null,
                message.getBytes(StandardCharsets.UTF_8)
            );
            System.out.println("[LOG] " + message);
        } catch (Exception e) {
            System.err.println("Failed to publish message: " + e.getMessage());
        }
    }
    
      /**
     * Close connection
     */
    public void close() {
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
            System.out.println("RabbitMQ connection closed");
        } catch (Exception e) {
            System.err.println("Error closing RabbitMQ: " + e.getMessage());
        }
    }
}
