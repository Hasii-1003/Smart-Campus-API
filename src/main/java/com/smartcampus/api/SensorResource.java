package com.smartcampus.api;

import com.smartcampus.model.Sensor;
import com.smartcampus.store.CampusDataStore;
import java.util.List;
import java.util.logging.Logger;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("sensors")
public class SensorResource {

    private static final Logger LOG = Logger.getLogger(SensorResource.class.getName());

    private final CampusDataStore store;

    @Inject
    public SensorResource(CampusDataStore store) {
        this.store = store;
        LOG.fine("SensorResource constructed");
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Sensor> listSensors(@QueryParam("type") String type) {
        LOG.info("GET sensors type=" + type);
        return store.listSensors(type);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor) {
        LOG.info("POST new sensor id=" + (sensor == null ? "null" : sensor.getId()));
        try {
            Sensor created = store.createSensor(sensor);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalStateException ex) {
            LOG.info("Sensor create conflict: " + ex.getMessage());
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorPayload(ex.getMessage(), "CONFLICT"))
                    .build();
        } catch (IllegalArgumentException ex) {
            LOG.info("Sensor create bad request: " + ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorPayload(ex.getMessage(), "BAD_REQUEST"))
                    .build();
        }
    }

    @Path("{sensorId}/readings")
    public SensorReadingResource readings(@PathParam("sensorId") String sensorId) {
        LOG.fine("Sub-resource locator for readings of sensor " + sensorId);
        return new SensorReadingResource(sensorId, store);
    }
}
