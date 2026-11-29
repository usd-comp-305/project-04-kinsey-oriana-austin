package edu.sandiego.comp305;

import java.util.List;

public class Incident {

    private final String id;

    public Incident(final String id, final String entity) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void addAlert(final Alert alert) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void advance() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public IncidentState getState() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Severity getSeverity() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Alert> getAlerts() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
