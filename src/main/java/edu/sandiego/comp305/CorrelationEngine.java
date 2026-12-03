package edu.sandiego.comp305;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CorrelationEngine implements AlertListener {

    private final Map<String, Incident> incidents = new HashMap<>();

    private int nextIncidentID = 1;

    @Override
    public void onAlert(final Alert alert) {
        Objects.requireNonNull(alert, "alert is required");
        final String entity = alert.getEntity();

        final Incident incident = incidents.computeIfAbsent(
                entity, key -> new Incident(
                        String.format("INC-%03d",
                                nextIncidentID++), key));

        incident.addAlert(alert);
    }

    public void addListener(final IncidentListener listener) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Incident> getOpenIncidents() {
        return List.copyOf(incidents.values());
    }
}
