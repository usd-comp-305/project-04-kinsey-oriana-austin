package edu.sandiego.comp305;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Incident {

    private final String ID;

    private final String entity;

    private final List<Alert> alerts = new ArrayList<>();

    private IncidentState state = new NewState();

    private Severity severity = Severity.LOW;

    public Incident(final String ID, final String entity) {
        this.ID = validateString(ID, "ID");
        this.entity = validateString(entity, "entity");
    }

    public String getID() {
        return ID;
    }

    public String getEntity() {
        return entity;
    }

    private void updateSeverity(final Alert alert) {
        if (alert.getSeverity().compareTo(severity) > 0) {
            severity = alert.getSeverity();
        }
    }

    public void addAlert(final Alert alert) {
        Objects.requireNonNull(alert, "alert is required");

        if (!entity.equals(alert.getEntity())) {
            throw new IllegalArgumentException(
                    "alert entity does not match incident entity");
        }

        if (!alerts.contains(alert)) {
            alerts.add(alert);
            updateSeverity(alert);
        }
    }

    public void advanceState() {
        state = state.next(this);
    }

    public void reopenIncident() {
        if (state instanceof ResolvedState) {
            state = new InvestigatingState();
        }
    }

    public IncidentState getState() {
        return state;
    }

    public Severity getSeverity() {
        return severity;
    }

    public List<Alert> getAlerts() {
        return List.copyOf(alerts);
    }

    private static String validateString(
            final String value, final String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be blank");
        }

        return value;
    }
}
