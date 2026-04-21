package com.smartcampus.exception;

import java.util.logging.Logger;

public class LinkedResourceNotFoundException extends RuntimeException {

    private static final Logger LOG = Logger.getLogger(LinkedResourceNotFoundException.class.getName());

    public LinkedResourceNotFoundException(String message) {
        super(message);
        LOG.fine("LinkedResourceNotFoundException: " + message);
    }
}
