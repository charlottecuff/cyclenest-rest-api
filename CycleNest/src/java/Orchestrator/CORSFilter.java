/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Orchestrator;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;

/**
 *
 * @author charlotte
 * CORS stands for Cross-Origin Resource Sharing, which is a security mechinisim built into 
 * into web browsers to prevent malicious websites from accessing personal data. 
 * The CORS Filter adds special HTTP headers to responses allowing the corss-orgin request
 * fixing the 500 error 
 */
@Provider  // Jersey automatically loads this
public class CORSFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext,
                      ContainerResponseContext responseContext) {
        
        // 1. Allow requests from ANY origin
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");
        
        // 2. Allow these HTTP methods
        responseContext.getHeaders().add("Access-Control-Allow-Methods", 
            "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        
        // 3. Allow these request headers
        responseContext.getHeaders().add("Access-Control-Allow-Headers", 
            "Content-Type, Accept, Authorization");
        
        // 4. Allow cookies/credentials
        responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");
        
        // 5. Cache this for 1 hour (3600 seconds)
        responseContext.getHeaders().add("Access-Control-Max-Age", "3600");
    }
}
