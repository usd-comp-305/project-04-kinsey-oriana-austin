package edu.sandiego.comp305;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class CorrelationEngine implements AlertListener {

    private final Map<String, Incident> incidents = new HashMap<>();

    @Override
    public void onAlert(final Alert alert) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void addListener(final IncidentListener listener) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Incident> getOpenIncidents() {
        return List.copyOf(incidents.values());
    }
}
