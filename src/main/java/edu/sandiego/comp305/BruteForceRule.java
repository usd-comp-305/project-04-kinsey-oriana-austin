package edu.sandiego.comp305;

import java.util.Objects;

public final class BruteForceRule extends WindowedRule {

    public static final String KNOWN_BAD_IP_TAG = "KNOWN_BAD_IP";

    private static final int DEFAULT_WINDOW_SECONDS = 60;

    private static final int DEFAULT_THRESHOLD = 5;

    private final Target target;

    public BruteForceRule(final Target target) {
        this(target, DEFAULT_WINDOW_SECONDS, DEFAULT_THRESHOLD);
    }

    public BruteForceRule(final Target target,
                          final int windowSeconds,
                          final int threshold) {
        super(windowSeconds, threshold);
        this.target = Objects.requireNonNull(target, "target is required");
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
                severityFor(entry),
                groupKey(entry),
                entry.getTimestamp());
    }

    private Severity severityFor(final LogEntry entry) {
        if (entry.getTags().contains(KNOWN_BAD_IP_TAG)) {
            return Severity.CRITICAL;
        }
        return Severity.HIGH;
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
