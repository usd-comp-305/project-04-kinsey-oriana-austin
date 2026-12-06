package edu.sandiego.comp305;

import java.time.Instant;
import java.util.Objects;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public final class ResponseManager implements IncidentListener {

    private static final int IP_PART_COUNT = 4;

    private static final Duration RESPONSE_DURATION = Duration.ofMinutes(30);

    private final BlockList blockList;

    private final LockedAccounts lockedAccounts;

    private final Watchlist watchlist;

    private final Map<Incident, ResponseAction> activeResponses =
            new HashMap<>();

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
        activeResponses.put(incident, action);
        incident.advanceState();
    }

    private ResponseAction chooseAction(final Incident incident) {
        final String entity = incident.getEntity();
        if (incident.getSeverity().compareTo(Severity.HIGH) < 0) {
            return new WatchlistAction(watchlist, entity);
        }
        if (isIp(entity)) {
            return new BlockIPAction(blockList, entity);
        }
        return new LockAccountAction(lockedAccounts, entity);
    }

    public void rollbackExpired(final Instant now) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    // True if the entity is an IP address like "10.0.0.5",
    // false if it's a username like "michelle".
    private static boolean isIp(final String entity) {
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
