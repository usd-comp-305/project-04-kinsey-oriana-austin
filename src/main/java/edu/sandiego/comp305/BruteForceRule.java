package edu.sandiego.comp305;

public final class BruteForceRule extends WindowedRule {

    public BruteForceRule(final Target target,
                          final int windowSeconds,
                          final int threshold) {
        super(windowSeconds, threshold);
    }

    @Override
    public String getName() {
        return "BruteForce";
    }

    @Override
    protected boolean countsTowardsWindowEntry(
            final LogEntry entry,
            final ProfileStore profiles) {
        return entry.getEventType() == EventType.LOGIN_FAILURE;
    }

    @Override
    protected Alert buildAlert(final LogEntry entry) {
        return new Alert(
                getName(),
                Severity.HIGH,
                entry.getSourceIp(),
                entry.getTimestamp());
    }

    public static enum Target {
        SOURCE_IP
    }
}
