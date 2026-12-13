package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PasswordSprayRule extends WindowedRule {

    private static final int DEFAULT_WINDOW_SECONDS = 300;

    private static final int DEFAULT_THRESHOLD = 5;

    public PasswordSprayRule() {
        this(DEFAULT_WINDOW_SECONDS, DEFAULT_THRESHOLD);
    }

    public PasswordSprayRule(final int windowSeconds, final int threshold) {
        super(windowSeconds, threshold);
    }

    @Override
    public String getName() {
        return "PasswordSpray";
    }

    @Override
    protected boolean countsTowardsWindowEntry(
            final LogEntry entry,
            final ProfileStore profiles) {
        return entry.getEventType() == EventType.LOGIN_FAILURE
                && !entry.getUsername().isEmpty();
    }

    @Override
    protected int countIn(final List<LogEntry> window) {
        final Set<String> usernames = new HashSet<>();

        for (final LogEntry entry : window) {
            usernames.add(entry.getUsername());
        }

        return usernames.size();
    }

    @Override
    protected Alert buildAlert(final LogEntry entry) {
        return new Alert(
                getName(),
                severityFor(entry),
                entry.getSourceIP(),
        entry.getTimestamp());
    }

    private Severity severityFor(final LogEntry entry) {
        if (entry.getTags().contains(KnownBadIPEnricher.KNOWN_BAD_IP_TAG)) {
            return Severity.CRITICAL;
        }

        return Severity.HIGH;
    }
}
