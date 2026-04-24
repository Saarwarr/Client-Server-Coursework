package com.example.resource;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.UriInfo;

@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> getApiInfo(@Context UriInfo uriInfo) {

        // Base URI, e.g. http://localhost:8080/YourApp/api/v1/
        String baseUri = uriInfo.getBaseUri().toString();

        // Administrative contact details
        Map<String, String> contact = new LinkedHashMap<>();
        contact.put("name", "Smart Campus Admin");
        contact.put("email", "[email protected]");
        contact.put("documentation", "https://myuniversity.edu/api/docs");

        // HATEOAS-style map of primary resource collections
        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("self", baseUri);
        resources.put("rooms", baseUri + "rooms");
        resources.put("sensors", baseUri + "sensors");

        // Top-level metadata response
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("apiName", "Smart Campus Sensor & Room Management API");
        response.put("version", "v1");
        response.put("status", "operational");
        response.put("contact", contact);
        response.put("resources", resources);

        return response;
    }
}
