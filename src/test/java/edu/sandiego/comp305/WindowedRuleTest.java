package edu.sandiego.comp305;

import java.time.Instant;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WindowedRuleTest {

    private WindowedRule createRule(
            final int windowSeconds,
            final int threshold,
            final boolean triggered) {
        return new WindowedRule(windowSeconds, threshold) {
            @Override
            protected boolean countsTowardsWindowEntry(
                    final LogEntry entry, final ProfileStore profiles) {
                return triggered;
            }

            @Override
            protected Alert buildAlert(final LogEntry entry) {
                return new Alert(
                        getName(),
                        Severity.MEDIUM,
                        entry.getSourceIP(),
                        entry.getTimestamp());
            }

            @Override
            public String getName() {
                return "TestRule";
            }
        };
    }

    @Test
    void belowThresholdReturnsEmptyList() {
        final WindowedRule rule = createRule(60, 3, true);
        final ProfileStore profiles = new ProfileStore();
        final Instant base = Instant.parse("2026-01-01T00:00:00Z");

        final LogEntry first = new LogEntry(
                base, "10.0.0.1", "alice", EventType.LOGIN_FAILURE, 22);
        final LogEntry second = new LogEntry(
                base.plusSeconds(10),
                "10.0.0.1",
                "alice",
                EventType.LOGIN_FAILURE,
                22);

        assertTrue(rule.evaluate(first, profiles).isEmpty());
        assertTrue(rule.evaluate(second, profiles).isEmpty());
    }

    @Test
    void reachingThresholdWithinWindowTriggersAlert() {
        final WindowedRule rule = createRule(60, 3, true);
        final ProfileStore profiles = new ProfileStore();
        final Instant base = Instant.parse("2026-01-01T00:00:00Z");

        rule.evaluate(new LogEntry(
                        base, "10.0.0.1", "alice", EventType.LOGIN_FAILURE, 22),
                profiles);
        rule.evaluate(new LogEntry(
                        base.plusSeconds(20),
                        "10.0.0.1",
                        "alice",
                        EventType.LOGIN_FAILURE,
                        22),
                profiles);

        final List<Alert> alerts = rule.evaluate(new LogEntry(
                        base.plusSeconds(40),
                        "10.0.0.1",
                        "alice",
                        EventType.LOGIN_FAILURE,
                        22),
                profiles);

        assertEquals(1, alerts.size());
        assertEquals("TestRule", alerts.get(0).getRuleName());
    }

    @Test
    void expiredEventsOutsideWindowDoNotTriggerAlert() {
        final WindowedRule rule = createRule(60, 3, true);
        final ProfileStore profiles = new ProfileStore();
        final Instant base = Instant.parse("2026-01-01T00:00:00Z");

        rule.evaluate(new LogEntry(
                        base, "10.0.0.1", "alice", EventType.LOGIN_FAILURE, 22),
                profiles);
        rule.evaluate(new LogEntry(
                        base.plusSeconds(10),
                        "10.0.0.1",
                        "alice",
                        EventType.LOGIN_FAILURE,
                        22),
                profiles);

        final List<Alert> alerts = rule.evaluate(new LogEntry(
                        base.plusSeconds(70),
                        "10.0.0.1",
                        "alice",
                        EventType.LOGIN_FAILURE,
                        22),
                profiles);

        assertTrue(alerts.isEmpty());
    }

    @Test
    void nonMatchingEventsAreIgnored() {
        final WindowedRule rule = createRule(60, 1, false);
        final ProfileStore profiles = new ProfileStore();
        final LogEntry entry = new LogEntry(
                Instant.parse("2026-01-01T00:00:00Z"),
                "10.0.0.1",
                "alice",
                EventType.LOGIN_SUCCESS,
                22);

        assertTrue(rule.evaluate(entry, profiles).isEmpty());
    }

    @Test
    void tracksEntitiesIndependently() {
        final WindowedRule rule = createRule(60, 2, true);
        final ProfileStore profiles = new ProfileStore();
        final Instant base = Instant.parse("2026-01-01T00:00:00Z");

        rule.evaluate(new LogEntry(
                        base, "10.0.0.1", "alice", EventType.LOGIN_FAILURE, 22),
                profiles);
        final List<Alert> alerts = rule.evaluate(new LogEntry(
                        base.plusSeconds(5),
                        "10.0.0.2",
                        "bob",
                        EventType.LOGIN_FAILURE,
                        22),
                profiles);

        assertTrue(alerts.isEmpty());
    }

    @Test
    void rejectsInvalidWindowOrThreshold() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createRule(0, 3, true));
        assertThrows(
                IllegalArgumentException.class,
                () -> createRule(60, 0, true));
    }

    @Test
    void evaluateRejectsNullArguments() {
        final WindowedRule rule = createRule(60, 3, true);
        final ProfileStore profiles = new ProfileStore();
        final LogEntry entry = new LogEntry(
                Instant.parse("2026-01-01T00:00:00Z"),
                "10.0.0.1",
                "alice",
                EventType.LOGIN_FAILURE,
                22);

        assertThrows(
                NullPointerException.class,
                () -> rule.evaluate(null, profiles));
        assertThrows(
                NullPointerException.class,
                () -> rule.evaluate(entry, null));
    }

    @Test
    void eventExactlyAtTheWindowEdgeStillCounts() {
        final List<Alert> alerts = evaluateAll(
                createRule(60, 3, true),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.1", "alice", 30),
                failure("10.0.0.1", "alice", 60));

        assertEquals(1, alerts.size());
    }

    @Test
    void eventJustPastTheWindowEdgeDoesNotCount() {
        final List<Alert> alerts = evaluateAll(
                createRule(60, 3, true),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.1", "alice", 30),
                failure("10.0.0.1", "alice", 61));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void alertsOnlyOncePerBurst() {
        final List<Alert> alerts = evaluateAll(
                createRule(60, 3, true),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.1", "alice", 1),
                failure("10.0.0.1", "alice", 2),
                failure("10.0.0.1", "alice", 3));

        assertEquals(1, alerts.size());
    }

    @Test
    void alertsAgainForANewBurst() {
        final List<Alert> alerts = evaluateAll(
                createRule(60, 3, true),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.1", "alice", 1),
                failure("10.0.0.1", "alice", 2),
                failure("10.0.0.1", "alice", 3),
                failure("10.0.0.1", "alice", 4),
                failure("10.0.0.1", "alice", 5));

        assertEquals(2, alerts.size());
    }

    @Test
    void groupsBySourceIpByDefault() {
        final List<Alert> alerts = evaluateAll(
                createRule(60, 2, true),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.2", "alice", 5));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void countsOneUsernameAcrossDifferentIps() {
        final List<Alert> alerts = evaluateAll(
                createFailureRule(60, 3, LogEntry::getUsername),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.2", "alice", 5),
                failure("10.0.0.3", "alice", 10));

        assertEquals(1, alerts.size());
    }

    @Test
    void tracksUsernamesIndependentlyWhenGroupedByUsername() {
        final List<Alert> alerts = evaluateAll(
                createFailureRule(60, 2, LogEntry::getUsername),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.1", "bob", 5));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void uncountedEntriesDoNotAddToTheThreshold() {
        final List<Alert> alerts = evaluateAll(
                createFailureRule(60, 3, LogEntry::getSourceIP),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.1", "alice", 10),
                success("10.0.0.1", "alice", 20));

        assertTrue(alerts.isEmpty());
    }

    private WindowedRule createFailureRule(
            final int windowSeconds,
            final int threshold,
            final Function<LogEntry, String> keyOf) {
        return new WindowedRule(windowSeconds, threshold) {
            @Override
            protected boolean countsTowardsWindowEntry(
                    final LogEntry entry, final ProfileStore profiles) {
                return entry.getEventType() == EventType.LOGIN_FAILURE;
            }

            @Override
            protected String groupKey(final LogEntry entry) {
                return keyOf.apply(entry);
            }

            @Override
            protected Alert buildAlert(final LogEntry entry) {
                return new Alert(
                        getName(),
                        Severity.MEDIUM,
                        entry.getSourceIP(),
                        entry.getTimestamp());
            }

            @Override
            public String getName() {
                return "TestRule";
            }
        };
    }

    private LogEntry failure(
            final String ip, final String user, final int secondsAfterStart) {
        return new LogEntry(
                Instant.parse("2026-01-01T00:00:00Z")
                        .plusSeconds(secondsAfterStart),
                ip,
                user,
                EventType.LOGIN_FAILURE,
                22);
    }

    private LogEntry success(
            final String ip, final String user, final int secondsAfterStart) {
        return new LogEntry(
                Instant.parse("2026-01-01T00:00:00Z")
                        .plusSeconds(secondsAfterStart),
                ip,
                user,
                EventType.LOGIN_SUCCESS,
                22);
    }

    private List<Alert> evaluateAll(
            final WindowedRule rule, final LogEntry... entries) {
        final List<Alert> alerts = new ArrayList<>();
        for (final LogEntry entry : entries) {
            alerts.addAll(rule.evaluate(entry, new ProfileStore()));
        }
        return alerts;
    }
}
