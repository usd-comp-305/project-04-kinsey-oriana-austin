package edu.sandiego.comp305;

import java.util.List;

public class PortScanRule extends WindowedRule {

    private static final int DEFAULT_WINDOW_SECONDS = 60;

    private static final int DEFAULT_THRESHOLD = 10;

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
    protected boolean countsTowardsWindowEntry(
            final LogEntry entry,
            final ProfileStore profiles) {
        return entry.getEventType() == EventType.CONNECTION_ATTEMPT;
    }

    @Override
    protected int countIn(final List<LogEntry> window) {
        return (int) window.stream().mapToInt(LogEntry::getPort)
                .distinct()
                .count();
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
        if (entry.getTags().contains(KnownBadIPEnricher.KNOWN_BAD_IP_TAG)) {
            return Severity.HIGH;
        }

        return Severity.MEDIUM;
    }
}
