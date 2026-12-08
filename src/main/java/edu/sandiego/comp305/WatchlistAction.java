package edu.sandiego.comp305;

import java.util.Objects;

public final class WatchlistAction implements ResponseAction {

    private final Watchlist watchlist;

    private final String IP;

    public WatchlistAction(final Watchlist watchlist, final String IP) {
        this.watchlist = Objects.requireNonNull(
                watchlist, "watchlist is required");
        Objects.requireNonNull(IP);

        if (IP.isBlank())  {
            throw new IllegalArgumentException("IP cannot be blank");
        }
        this.IP = IP;
    }

    @Override
    public void execute(final Incident incident) {
        watchlist.watch(IP);
    }

    @Override
    public void undo() {
        watchlist.unwatch(IP);
    }

    @Override
    public String describe() {
        return "Watch IP " + IP;
    }
}
