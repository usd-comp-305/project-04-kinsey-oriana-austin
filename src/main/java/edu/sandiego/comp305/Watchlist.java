package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

public class Watchlist {
    private final Set<String> suspiciousEntries = new HashSet<>();

    public boolean isWatched(final String entity) {
        return suspiciousEntries.contains(entity);
    }

    public void watch(final String entity) {
        Objects.requireNonNull(entity,"An entity is required");

        if (entity.isBlank()) {
            throw new IllegalArgumentException("entity cannot be blank");
        }

        suspiciousEntries.add(entity);
    }

    public void unwatch(final String entity) {
        suspiciousEntries.remove(entity);
    }
}
