package com.smartcampus.api;

import java.util.logging.Logger;

public class ErrorPayload {

    private static final Logger LOG = Logger.getLogger(ErrorPayload.class.getName());

    private String error;
    private String code;

    public ErrorPayload() {
        LOG.fine("ErrorPayload default constructor");
    }

    public ErrorPayload(String error, String code) {
        this.error = error;
        this.code = code;
        LOG.fine("ErrorPayload constructed code=" + code);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
