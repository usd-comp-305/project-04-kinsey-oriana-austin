package edu.sandiego.comp305;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

final class LogEntries {

    private static final Instant START = Instant.parse("2026-12-01T10:00:00Z");

    private LogEntries() {
    }

    static LogEntry failure(
            final String ip, final String user, final int secondsAfterStart) {
        return new LogEntry(
                START.plusSeconds(secondsAfterStart),
                ip,
                user,
                EventType.LOGIN_FAILURE,
                22);
    }

    static LogEntry success(
            final String ip, final String user, final int secondsAfterStart) {
        return new LogEntry(
                START.plusSeconds(secondsAfterStart),
                ip,
                user,
                EventType.LOGIN_SUCCESS,
                22);
    }

    static LogEntry connection(
            final String ip, final int port, final int secondsAfterStart) {
        return new LogEntry(
                START.plusSeconds(secondsAfterStart),
                ip,
                "",
                EventType.CONNECTION_ATTEMPT,
                port);
    }

    static List<Alert> evaluateAll(
            final WindowedRule rule, final LogEntry... entries) {
        final ProfileStore profiles = new ProfileStore();
        final List<Alert> alerts = new ArrayList<>();
        for (final LogEntry entry : entries) {
            alerts.addAll(rule.evaluate(entry, profiles));
        }
        return alerts;
    }
}
