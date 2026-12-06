package edu.sandiego.comp305;

import java.time.Instant;
import java.util.Objects;

public final class ResponseManager implements IncidentListener {

    private static final int IP_PART_COUNT = 4;

    private final BlockList blockList;

    private final LockedAccounts lockedAccounts;

    private final Watchlist watchlist;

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
        final String entity = incident.getEntity();
        if (incident.getSeverity().compareTo(Severity.HIGH) < 0) {
            new WatchlistAction(watchlist, entity).execute(incident);
        } else if (isIp(entity)) {
            new BlockIPAction(blockList, entity).execute(incident);
        } else {
            new LockAccountAction(lockedAccounts, entity).execute(incident);
        }
        incident.advanceState();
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
