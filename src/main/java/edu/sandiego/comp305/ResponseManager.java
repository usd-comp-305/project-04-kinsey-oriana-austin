package edu.sandiego.comp305;

import java.time.Instant;

public class ResponseManager implements IncidentListener {

    private final BlockList blockList;

    private final LockedAccounts lockedAccounts;

    private final Watchlist watchlist;

    public ResponseManager(
            final BlockList blockList,
            final LockedAccounts lockedAccounts,
            final Watchlist watchlist) {
        this.blockList = blockList;
        this.lockedAccounts = lockedAccounts;
        this.watchlist = watchlist;
    }

    @Override
    public void onIncidentUpdated(final Incident incident) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void respondTo(final Incident incident) {
        final String entity = incident.getEntity();
        if (incident.getSeverity().compareTo(Severity.HIGH) >= 0) {
            new BlockIPAction(blockList, entity).execute(incident);
        } else {
            new WatchlistAction(watchlist, entity).execute(incident);
        }
    }

    public void rollbackExpired(final Instant now) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
