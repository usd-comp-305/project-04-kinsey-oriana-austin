package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;

public class Watchlist {
    private final Set<String> suspiciousEntries = new HashSet<>();

    public boolean isWatch(final String ip) {
        return suspiciousEntries.contains(ip);
    }

}
