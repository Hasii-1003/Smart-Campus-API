package com.smartcampus.exception;

import com.smartcampus.api.ErrorPayload;
import com.smartcampus.exception.RoomNotEmptyException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {

    private static final Logger LOG = Logger.getLogger(RoomNotEmptyExceptionMapper.class.getName());

    @Override
    public Response toResponse(RoomNotEmptyException exception) {
        LOG.info("Mapping RoomNotEmptyException to HTTP 409: " + exception.getMessage());
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("error", "ROOM_NOT_EMPTY");
        json.put("message", exception.getMessage());
        return Response.status(Response.Status.CONFLICT).entity(json).type(MediaType.APPLICATION_JSON).build();
    }
}
