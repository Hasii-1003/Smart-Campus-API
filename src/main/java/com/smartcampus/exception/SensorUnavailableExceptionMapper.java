package com.smartcampus.exception;

import com.smartcampus.api.ErrorPayload;
import com.smartcampus.exception.SensorUnavailableException;
import java.util.logging.Logger;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {

    private static final Logger LOG = Logger.getLogger(SensorUnavailableExceptionMapper.class.getName());

    @Override
    public Response toResponse(SensorUnavailableException exception) {
        LOG.info("Mapping SensorUnavailableException to HTTP 403: " + exception.getMessage());
        ErrorPayload body = new ErrorPayload(exception.getMessage(), "SENSOR_UNAVAILABLE");
        return Response.status(Response.Status.FORBIDDEN).entity(body).build();
    }
}
