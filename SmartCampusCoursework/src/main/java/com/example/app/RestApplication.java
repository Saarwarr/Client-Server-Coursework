package com.example.app;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * JAX-RS Application entry point.
 * 
 * Extends Jersey's ResourceConfig (which itself extends javax.ws.rs.core.Application)
 * and uses @ApplicationPath to establish the versioned base URI "/api/v1".
 * 
 * This is the modern Servlet 3.0+ deployment model discussed in Week 5 -
 * no web.xml servlet mapping required; the container auto-discovers this class.
 */
@ApplicationPath("/api/v1")
public class RestApplication extends ResourceConfig {

    public RestApplication() {
        // Scan these packages for @Path resources and @Provider components
        // (Exception Mappers, Filters, etc.)
        packages(
            "com.example.resource",
            "com.example.exception",
            "com.example.filter"
        );
    }
}