package edu.sandiego.comp305;

public final class BruteForceRule extends WindowedRule {


    private final Target target;

    public BruteForceRule(final Target target,
                          final int windowSeconds,
                          final int threshold) {
        super(windowSeconds, threshold);
        this.target = target;
    }

    @Override
    protected String groupKey(final LogEntry entry) {
        return target.keyOf(entry);
    }

    @Override
    public String getName() {
        return "BruteForce (" + target.label() + ")";
    }

    @Override
    protected boolean countsTowardsWindowEntry(
            final LogEntry entry,
            final ProfileStore profiles) {
        return entry.getEventType() == EventType.LOGIN_FAILURE
                && !groupKey(entry).isEmpty();
    }

    @Override
    protected Alert buildAlert(final LogEntry entry) {
        return new Alert(
                getName(),
                Severity.HIGH,
                groupKey(entry),
                entry.getTimestamp());
    }

    public static enum Target {
        SOURCE_IP("source IP") {
            @Override
            String keyOf(final LogEntry entry) {
                return entry.getSourceIp();
            }
        },
        USERNAME("username") {
            @Override
            String keyOf(final LogEntry entry) {
                return entry.getUsername();
            }
        };
        private final String label;

        Target(final String label) {
            this.label = label;
        }

        String label() {
            return label;
        }

        abstract String keyOf(LogEntry entry);
    }
}
