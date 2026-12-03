package edu.sandiego.comp305;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class CorrelationEngine implements AlertListener {

    private final Map<String, Incident> incidents = new HashMap<>();

    @Override
    public void onAlert(final Alert alert) {
        final String entity = alert.getEntity();

        final Incident incident = incidents.computeIfAbsent(
                entity, key -> new Incident("INC-001", key));

        incident.addAlert(alert);
    }

    public void addListener(final IncidentListener listener) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Incident> getOpenIncidents() {
        return List.copyOf(incidents.values());
    }
}
