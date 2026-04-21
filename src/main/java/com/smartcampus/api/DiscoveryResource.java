package com.smartcampus.api;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.UriInfo;

@Path("")
public class DiscoveryResource {

    private static final Logger LOG = Logger.getLogger(DiscoveryResource.class.getName());

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> discover() {
        LOG.info("Discovery metadata requested");
        String base = uriInfo.getBaseUri().toString();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        Map<String, Object> contact = new LinkedHashMap<>();
        contact.put("module", "5COSC022W Client-Server Architectures");
        contact.put("adminEmail", "smartcampus-support@university.example");

        Map<String, String> links = new LinkedHashMap<>();
        links.put("rooms", base + "/rooms");
        links.put("sensors", base + "/sensors");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", "Smart Campus Sensor & Room Management API");
        payload.put("apiVersion", "v1");
        payload.put("contact", contact);
        payload.put("links", links);
        return payload;
    }
}
