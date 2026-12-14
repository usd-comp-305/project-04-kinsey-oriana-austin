package edu.sandiego.comp305;

import java.util.Objects;

public final class WatchlistAction implements ResponseAction {

    private final Watchlist watchlist;

    private final String entity;

    public WatchlistAction(final Watchlist watchlist, final String entity) {
        this.watchlist = Objects.requireNonNull(
                watchlist, "watchlist is required");
        Objects.requireNonNull(entity, "entity is required");

        if (entity.isBlank()) {
            throw new IllegalArgumentException("entity cannot be blank");
        }

        this.entity = entity;
    }

    @Override
    public void execute(final Incident incident) {
        watchlist.watch(entity);
    }

    @Override
    public void undo() {
        watchlist.unwatch(entity);
    }

    @Override
    public String describe() {
        return "Watch " + entity;
    }
}
