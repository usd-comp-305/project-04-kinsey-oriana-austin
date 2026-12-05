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
        new WatchlistAction(watchlist, incident.getEntity())
                .execute(incident);
    }

    public void rollbackExpired(final Instant now) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
