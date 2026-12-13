package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

public class Watchlist {
    private final Set<String> suspiciousEntries = new HashSet<>();

    public boolean isWatched(final String IP) {
        return suspiciousEntries.contains(IP);
    }

    public void watch(final String IP) {
        Objects.requireNonNull(IP,"An IP is required");

        if (IP.isBlank()) {
            throw new IllegalArgumentException("IP cannot be blank");
        }

        suspiciousEntries.add(IP);
    }

    public void unwatch(final String ip) {
        suspiciousEntries.remove(ip);
    }
}
