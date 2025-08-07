package com.incidentreporter.model;

public class Incident {
    private String incident;
    private String category;
    private String severity;
    private String resolution;

    public Incident() {
    }

    public Incident(String incident, String category, String severity, String resolution) {
        this.incident = incident;
        this.category = category;
        this.severity = severity;
        this.resolution = resolution;
    }

    public String getIncident() {
        return incident;
    }

    public void setIncident(String incident) {
        this.incident = incident;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    @Override
    public String toString() {
        return "Incident{" +
                "incident='" + incident + '\'' +
                ", category='" + category + '\'' +
                ", severity='" + severity + '\'' +
                ", resolution='" + resolution + '\'' +
                '}';
    }
}
