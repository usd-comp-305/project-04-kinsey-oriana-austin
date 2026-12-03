package edu.sandiego.comp305;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class PortScanRule extends WindowedRule {

    private static final int DEFAULT_WINDOW_SECONDS = 60;

    private static final int DEFAULT_THRESHOLD = 10;

    private final Map<String, Map<Integer, Instant>> recentPortsByIp =
            new HashMap<>();

    public PortScanRule() {
        this(DEFAULT_WINDOW_SECONDS, DEFAULT_THRESHOLD);
    }

    public PortScanRule(final int windowSeconds, final int threshold) {
        super(windowSeconds, threshold);
    }

    @Override
    public String getName() {
        return "PortScan";
    }

    @Override
    protected String groupKey(final LogEntry entry) {
        return entry.getSourceIP();
    }

    @Override
    protected boolean countsTowardsWindowEntry(
            final LogEntry entry,
            final ProfileStore profiles) {
        if (entry.getEventType() != EventType.CONNECTION_ATTEMPT) {
            return false;
        }
        final Instant now = entry.getTimestamp();
        final Instant cutoff = now.minusSeconds(getWindowSeconds());
        final Map<Integer, Instant> portTimes = recentPortsByIp.computeIfAbsent(
                groupKey(entry), key -> new HashMap<>());
        portTimes.entrySet().removeIf(e -> e.getValue().isBefore(cutoff));

        if (portTimes.containsKey(entry.getPort())) {
            return false;
        }
        portTimes.put(entry.getPort(), now);
        return true;
    }

    @Override
    protected Alert buildAlert(final LogEntry entry) {
        return new Alert(
                getName(),
                severityFor(entry),
                groupKey(entry),
                entry.getTimestamp());
    }

    private Severity severityFor(final LogEntry entry) {
        if (entry.getTags().contains(KnownBadIpEnricher.KNOWN_BAD_IP_TAG)) {
            return Severity.HIGH;
        }
        return Severity.MEDIUM;
    }
}
