package com.smartcampus.exception;

import com.smartcampus.api.ErrorPayload;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import java.util.logging.Logger;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    private static final Logger LOG = Logger.getLogger(LinkedResourceNotFoundExceptionMapper.class.getName());

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        LOG.info("Mapping LinkedResourceNotFoundException to HTTP 422: " + exception.getMessage());
        ErrorPayload body = new ErrorPayload(exception.getMessage(), "LINKED_RESOURCE_NOT_FOUND");
        return Response.status(422).entity(body).build();
    }
}
