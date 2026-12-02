package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;

public class Watchlist {
    private final Set<String> suspiciousEntries = new HashSet<>();

    public boolean isWatched(final String ip) {
        return suspiciousEntries.contains(ip);
    }

    public void watch(final String ip) {
        suspiciousEntries.add(ip);
    }

    public void unwatch(final String ip) {
        suspiciousEntries.remove(ip);
    }

}
