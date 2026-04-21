package com.smartcampus.api;

import com.smartcampus.model.SensorReading;
import com.smartcampus.store.CampusDataStore;
import java.util.List;
import java.util.logging.Logger;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

public class SensorReadingResource {

    private static final Logger LOG = Logger.getLogger(SensorReadingResource.class.getName());

    private final String sensorId;
    private final CampusDataStore store;

    public SensorReadingResource(String sensorId, CampusDataStore store) {
        this.sensorId = sensorId;
        this.store = store;
        LOG.fine("SensorReadingResource constructed for sensor " + sensorId);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<SensorReading> listReadings() {
        LOG.info("GET readings for sensor " + sensorId);
        return store.listReadings(sensorId);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response appendReading(SensorReading reading) {
        LOG.info("POST reading for sensor " + sensorId);
        SensorReading created = store.appendReading(sensorId, reading);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }
}
