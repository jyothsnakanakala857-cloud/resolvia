package com.resolvia;

public class IncidentRequest {

    private String service;
    private String error;
    private String description;

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}