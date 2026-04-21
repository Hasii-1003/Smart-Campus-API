package com.smartcampus.exception;

import java.util.logging.Logger;

public class SensorUnavailableException extends RuntimeException {

    private static final Logger LOG = Logger.getLogger(SensorUnavailableException.class.getName());

    public SensorUnavailableException(String message) {
        super(message);
        LOG.fine("SensorUnavailableException: " + message);
    }
}
