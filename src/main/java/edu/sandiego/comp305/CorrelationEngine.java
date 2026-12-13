package edu.sandiego.comp305;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.ArrayList;

public class CorrelationEngine implements AlertListener {

    private final Map<String, Incident> incidents = new HashMap<>();

    private final List<IncidentListener> listeners = new ArrayList<>();

    private int nextIncidentID = 1;

    @Override
    public void onAlert(final Alert alert) {
        Objects.requireNonNull(alert, "alert is required");

        final Incident incident = findIncident(alert.getEntity());

        if (incident.getAlerts().contains(alert)) {
            return;
        }

        incident.addAlert(alert);
        updateIncidentState(incident);
        notifyListeners(incident);
    }

    public void addListener(final IncidentListener listener) {
        Objects.requireNonNull(listener, "listener is required");

        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public List<Incident> getOpenIncidents() {
        final List<Incident> openIncidents = new ArrayList<>();

        for (final Incident incident : incidents.values()) {
            if (!(incident.getState() instanceof ResolvedState)) {
                openIncidents.add(incident);
            }
        }

        return List.copyOf(openIncidents);
    }

    private Incident findIncident(final String entity) {
        return incidents.computeIfAbsent(
                entity, key -> createIncident(key));
    }

    private Incident createIncident(final String entity) {
        return new Incident(
                String.format("INC-%03d", nextIncidentID++),
                entity);
    }

    private void updateIncidentState(final Incident incident) {
        if (incident.getState() instanceof NewState) {
            incident.advanceState();
        } else if (incident.getState() instanceof ResolvedState) {
            incident.reopenIncident();
        }
    }

    private void notifyListeners(final Incident incident) {
        for (final IncidentListener listener : listeners) {
            listener.onIncidentUpdated(incident);
        }
    }
}
