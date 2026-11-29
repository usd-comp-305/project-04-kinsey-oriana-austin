package edu.sandiego.comp305;

import java.util.ArrayList;
import java.util.List;

public class Incident {

    private final String id;

    private final String entity;

    private final List<Alert> alerts = new ArrayList<>();

    private IncidentState state = new NewState();

    public Incident(final String id, final String entity) {
        this.id = id;
        this.entity = entity;
    }

    public String getId() {
        return id;
    }

    public String getEntity() {
        return entity;
    }

    public void addAlert(final Alert alert) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void advance() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public IncidentState getState() {
        return state;
    }

    public Severity getSeverity() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Alert> getAlerts() {
        return alerts;
    }
}
