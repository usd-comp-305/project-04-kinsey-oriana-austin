package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.util.List;

import static edu.sandiego.comp305.LogEntries.failure;
import static edu.sandiego.comp305.LogEntries.success;
import static edu.sandiego.comp305.LogEntries.evaluateAll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordSprayRuleTest {

    private static final String IP = "10.0.0.5";

    private static final String USER = "alice";

    private static final int WINDOW_SECONDS = 60;

    private static final int THRESHOLD = 3;

    @Test
    void alertsWhenOneIpTriesThresholdDifferentUsernames() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "bob", 10),
                failure(IP, "carol", 20));

        assertEquals(1, alerts.size());
    }

    @Test
    void repeatedFailuresAgainstOneUsernameAreNotASpray() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "alice", 10),
                failure(IP, "alice", 20),
                failure(IP, "alice", 30));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void doesNotAlertBelowTheThresholdOfDistinctUsernames() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "bob", 10));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void countsEachSourceIpSeparately() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure("10.0.0.1", "alice", 0),
                failure("10.0.0.2", "bob", 10),
                failure("10.0.0.3", "carol", 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void usernamesOutsideTheWindowDoNotCount() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "bob", 30),
                failure(IP, "carol", 61));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void successfulLoginsDoNotCount() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "bob", 10),
                success(IP, "carol", 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void failuresWithNoUsernameDoNotCount() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "", 0),
                failure(IP, "alice", 10),
                failure(IP, "bob", 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void alertEntityIsTheSourceIp() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "bob", 10),
                failure(IP, "carol", 20));

        assertEquals(IP, alerts.get(0).getEntity());
    }

    @Test
    void alertSeverityIsHighByDefault() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "bob", 10),
                failure(IP, "carol", 20));

        assertEquals(Severity.HIGH, alerts.get(0).getSeverity());
    }

    @Test
    void alertSeverityIsCriticalForAKnownBadSource() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                failure(IP, "bob", 10),
                failure(IP, "carol", 20)
                        .withTag(KnownBadIpEnricher.KNOWN_BAD_IP_TAG));

        assertEquals(Severity.CRITICAL, alerts.get(0).getSeverity());
    }

    @Test
    void defaultsToFiveUsernamesWithinFiveMinutes() {
        final List<Alert> alerts = evaluateAll(
                new PasswordSprayRule(),
                failure(IP, "u1", 0),
                failure(IP, "u2", 60),
                failure(IP, "u3", 120),
                failure(IP, "u4", 180),
                failure(IP, "u5", 240));

        assertEquals(1, alerts.size());
    }

    @Test
    void rejectsAZeroWindow() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PasswordSprayRule(0, THRESHOLD));
    }

    private static PasswordSprayRule rule() {
        return new PasswordSprayRule(WINDOW_SECONDS, THRESHOLD);
    }

}
