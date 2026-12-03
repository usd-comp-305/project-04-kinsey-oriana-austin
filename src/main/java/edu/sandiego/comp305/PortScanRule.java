package edu.sandiego.comp305;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class PortScanRule extends WindowedRule {

    private final Map<String, Map<Integer, Instant>> recentPortsByIp =
            new HashMap<>();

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
                Severity.MEDIUM,
                groupKey(entry),
                entry.getTimestamp());
    }
}
