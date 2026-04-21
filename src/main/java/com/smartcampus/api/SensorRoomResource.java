package com.smartcampus.api;

import com.smartcampus.model.Room;
import com.smartcampus.store.CampusDataStore;
import java.net.URI;
import java.util.List;
import java.util.logging.Logger;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("rooms")
public class SensorRoomResource {

    private static final Logger LOG = Logger.getLogger(SensorRoomResource.class.getName());

    private final CampusDataStore store;

    @Context
    private UriInfo uriInfo;

    @Inject
    public SensorRoomResource(CampusDataStore store) {
        this.store = store;
        LOG.fine("SensorRoomResource constructed");
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Room> listRooms() {
        LOG.info("GET all rooms");
        return store.listRooms();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        LOG.info("POST new room id=" + (room == null ? "null" : room.getId()));
        try {
            Room created = store.createRoom(room);
            URI location = uriInfo.getAbsolutePathBuilder().path(created.getId()).build();
            return Response.created(location).entity(created).build();
        } catch (IllegalStateException ex) {
            LOG.info("Room create conflict: " + ex.getMessage());
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorPayload(ex.getMessage(), "CONFLICT"))
                    .build();
        } catch (IllegalArgumentException ex) {
            LOG.info("Room create bad request: " + ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorPayload(ex.getMessage(), "BAD_REQUEST"))
                    .build();
        }
    }

    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Room getRoom(@PathParam("roomId") String roomId) {
        LOG.info("GET room " + roomId);
        return store.getRoom(roomId);
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        LOG.info("DELETE room " + roomId);
        store.deleteRoom(roomId);
        return Response.noContent().build();
    }
}
