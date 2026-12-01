package edu.sandiego.comp305;

import java.util.Objects;
import java.util.Set;

public class KnownBadIpEnricher implements Enricher {

    public static final String KNOWN_BAD_IP_TAG = "KNOWN_BAD_IP";

    private final Set<String> badIPs;

    public KnownBadIpEnricher(final Set<String> badIPs) {
        this.badIPs = Set.copyOf(Objects.requireNonNull(
                badIPs, "badIPs set is required"));
    }

    @Override
    public LogEntry enrich(final LogEntry entry) {
        Objects.requireNonNull(entry, "entry is required");

        if(badIPs.contains(entry.getSourceIP())) {
            return entry.withTag(KNOWN_BAD_IP_TAG);
        }

        return entry;
    }
}
