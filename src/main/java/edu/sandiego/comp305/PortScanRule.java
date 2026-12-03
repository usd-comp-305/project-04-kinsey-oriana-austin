package edu.sandiego.comp305;

public class PortScanRule extends WindowedRule {

    private static final int DEFAULT_WINDOW_SECONDS = 60;

    private static final int DEFAULT_THRESHOLD = 5;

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
        return entry.getEventType() == EventType.CONNECTION_ATTEMPT;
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
