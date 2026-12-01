package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.util.List;

import static edu.sandiego.comp305.LogEntries.*;
import static edu.sandiego.comp305.BruteForceRule.*;
import static org.junit.jupiter.api.Assertions.*;

class BruteForceRuleTest {

    private static final String IP = "10.0.0.5";

    private static final String USER = "alice";

    private static final int WINDOW_SECONDS = 60;

    private static final int THRESHOLD = 3;

    @Test
    void alertsWhenThresholdFailuresComeFromOneIpInsideTheWindow() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 20),
                failure(IP, USER, 40));

        assertEquals(1, alerts.size());
    }

    @Test
    void doesNotAlertBelowTheThreshold() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void doesNotAlertWhenFailuresSpreadBeyondTheWindow() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 30),
                failure(IP, USER, 61));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void successfulLoginsDoNotCount() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 10),
                success(IP, USER, 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void countsEachSourceIpSeparatelyWhenGroupedByIp() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure("10.0.0.1", USER, 0),
                failure("10.0.0.2", USER, 10),
                failure("10.0.0.3", USER, 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void countsOneAccountAcrossDifferentIpsWhenGroupedByUsername() {
        final List<Alert> alerts = evaluateAll(
                byUsername(),
                failure("10.0.0.1", USER, 0),
                failure("10.0.0.2", USER, 10),
                failure("10.0.0.3", USER, 20));

        assertEquals(1, alerts.size());
    }

    @Test
    void ignoresFailuresWithNoUsernameWhenGroupedByUsername() {
        final List<Alert> alerts = evaluateAll(
                byUsername(),
                failure("10.0.0.1", "", 0),
                failure("10.0.0.2", "", 10),
                failure("10.0.0.3", "", 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void alertEntityIsTheSourceIpWhenGroupedByIp() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 10),
                failure(IP, USER, 20));

        assertEquals(IP, alerts.get(0).getEntity());
    }

    @Test
    void alertEntityIsTheUsernameWhenGroupedByUsername() {
        final List<Alert> alerts = evaluateAll(
                byUsername(),
                failure("10.0.0.1", USER, 0),
                failure("10.0.0.2", USER, 10),
                failure("10.0.0.3", USER, 20));

        assertEquals(USER, alerts.get(0).getEntity());
    }

    @Test
    void alertNamesTheRuleAndWhatItGroupsBy() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 10),
                failure(IP, USER, 20));

        assertEquals("BruteForce (source IP)", alerts.get(0).getRuleName());
    }

    @Test
    void alertSeverityIsHighByDefault() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 10),
                failure(IP, USER, 20));

        assertEquals(Severity.HIGH, alerts.get(0).getSeverity());
    }

    @Test
    void alertSeverityIsCriticalForAKnownBadSource() {
        final List<Alert> alerts = evaluateAll(
                byIp(),
                failure(IP, USER, 0),
                failure(IP, USER, 10),
                failure(IP, USER, 20).
                        withTag(KnownBadIpEnricher.KNOWN_BAD_IP_TAG));

        assertEquals(Severity.CRITICAL, alerts.get(0).getSeverity());
    }

    @Test
    void defaultsToFiveFailuresWithinSixtySeconds() {
        final List<Alert> alerts = evaluateAll(
                new BruteForceRule(BruteForceRule.Target.SOURCE_IP),
                failure(IP, USER, 0),
                failure(IP, USER, 10),
                failure(IP, USER, 20),
                failure(IP, USER, 30),
                failure(IP, USER, 40));

        assertEquals(1, alerts.size());
    }

    @Test
    void fourFailuresDoNotTripTheDefaultThreshold() {
        final List<Alert> alerts = evaluateAll(
                new BruteForceRule(BruteForceRule.Target.SOURCE_IP),
                failure(IP, USER, 0),
                failure(IP, USER, 10),
                failure(IP, USER, 20),
                failure(IP, USER, 30));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void rejectsANullTarget() {
        assertThrows(
                NullPointerException.class,
                () -> new BruteForceRule(null, WINDOW_SECONDS, THRESHOLD));
    }

    @Test
    void rejectsAZeroThreshold() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new BruteForceRule(
                        BruteForceRule.Target.SOURCE_IP, WINDOW_SECONDS, 0));
    }

    private static BruteForceRule byIp() {
        return new BruteForceRule(
                BruteForceRule.Target.SOURCE_IP, WINDOW_SECONDS, THRESHOLD);
    }

    private static BruteForceRule byUsername() {
        return new BruteForceRule(
                BruteForceRule.Target.USERNAME, WINDOW_SECONDS, THRESHOLD);
    }
}
