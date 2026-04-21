package com.smartcampus.exception;

import java.util.logging.Logger;

public class RoomNotEmptyException extends RuntimeException {

    private static final Logger LOG = Logger.getLogger(RoomNotEmptyException.class.getName());

    public RoomNotEmptyException(String message) {
        super(message);
        LOG.fine("RoomNotEmptyException: " + message);
    }
}
