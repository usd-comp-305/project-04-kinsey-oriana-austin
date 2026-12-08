package edu.sandiego.comp305;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ResponseManager implements IncidentListener {

    private static final int IP_PART_COUNT = 4;

    private static final Duration RESPONSE_DURATION = Duration.ofMinutes(30);

    private final BlockList blockList;

    private final LockedAccounts lockedAccounts;

    private final Watchlist watchlist;

    private final Map<Incident, ResponseAction> activeResponses =
            new HashMap<>();

    private final List<String> actionsTaken = new ArrayList<>();

    public ResponseManager(
            final BlockList blockList,
            final LockedAccounts lockedAccounts,
            final Watchlist watchlist) {
        this.blockList = Objects.requireNonNull(
                blockList, "blockList is required");
        this.lockedAccounts = Objects.requireNonNull(
                lockedAccounts, "lockedAccounts is required");
        this.watchlist = Objects.requireNonNull(
                watchlist, "watchlist is required");
    }

    @Override
    public void onIncidentUpdated(final Incident incident) {
        respondTo(incident);
    }

    public void respondTo(final Incident incident) {
        if (!incident.getState().allowsResponse()) {
            return;
        }
        final ResponseAction action = chooseAction(incident);
        action.execute(incident);
        actionsTaken.add(action.describe());
        activeResponses.put(incident, action);
        incident.advanceState();
    }

    public List<String> getActionsTaken() {
        return List.copyOf(actionsTaken);
    }

    private ResponseAction chooseAction(final Incident incident) {
        final String entity = incident.getEntity();
        if (incident.getSeverity().compareTo(Severity.HIGH) < 0) {
            return new WatchlistAction(watchlist, entity);
        }
        if (isIP(entity)) {
            return new BlockIPAction(blockList, entity);
        }
        return new LockAccountAction(lockedAccounts, entity);
    }

    public void rollbackExpired(final Instant now) {
        Objects.requireNonNull(now, "now is required");
        final List<Incident> expired = new ArrayList<>();
        for (final Incident incident : activeResponses.keySet()) {
            if (isExpired(incident, now)) {
                expired.add(incident);
            }
        }
        for (final Incident incident : expired) {
            final ResponseAction action = activeResponses.remove(incident);
            action.undo();
            actionsTaken.add("Undo " + action.describe());
            incident.advanceState();
        }
    }

    // A response expires RESPONSE_DURATION after the incident's last alert.
    private static boolean isExpired(final Incident incident,
                                     final Instant now) {
        final List<Alert> alerts = incident.getAlerts();
        if (alerts.isEmpty()) {
            return false;
        }
        final Instant lastAlert = alerts.getLast().getTime();
        final Instant expiresAt = lastAlert.plus(RESPONSE_DURATION);
        return now.compareTo(expiresAt) >= 0;
    }

    // True if the entity is an IP address like "10.0.0.5",
    // false if it's a username like "michelle".
    private static boolean isIP(final String entity) {
        final String[] parts = entity.split("\\.");
        if (parts.length != IP_PART_COUNT) {
            return false;
        }
        for (final String part : parts) {
            if (part.isEmpty()
                    || !part.chars().allMatch(Character::isDigit)) {
                return false;
            }
        }
        return true;
    }
}
