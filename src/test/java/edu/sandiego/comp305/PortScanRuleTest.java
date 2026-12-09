package edu.sandiego.comp305;

import java.util.List;

import org.junit.jupiter.api.Test;

import static edu.sandiego.comp305.LogEntries.connection;
import static edu.sandiego.comp305.LogEntries.failure;
import static edu.sandiego.comp305.LogEntries.success;
import static edu.sandiego.comp305.LogEntries.evaluateAll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PortScanRuleTest {

    private static final String IP = "10.0.0.5";

    private static final int WINDOW_SECONDS = 60;

    private static final int THRESHOLD = 3;

    @Test
    void alertsWhenOneIpContactsThresholdDistinctPortsInWindow() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 22, 0),
                connection(IP, 80, 10),
                connection(IP, 443, 20));

        assertEquals(1, alerts.size());
    }

    @Test
    void doesNotAlertBelowThreshold() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 22, 0),
                connection(IP, 80, 10));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void doesNotAlertWhenAttemptsSpreadBeyondWindow() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 22, 0),
                connection(IP, 80, 30),
                connection(IP, 443, 61));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void countsEachSourceIpSeparately() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection("10.0.0.1", 22, 0),
                connection("10.0.0.2", 80, 10),
                connection("10.0.0.3", 443, 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void repeatedConnectionsToSamePortDoNotTriggerAlert() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 80, 0),
                connection(IP, 80, 10),
                connection(IP, 80, 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void expiredPortCanBeCountedAgainInNewWindow() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 22, 0),
                connection(IP, 80, 40),
                connection(IP, 443, 50),
                connection(IP, 22, 65));

        assertEquals(1, alerts.size());
    }

    @Test
    void loginEventsDoNotCount() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                failure(IP, "alice", 0),
                success(IP, "alice", 10),
                connection(IP, 443, 20));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void alertEntityIsSourceIpAndRuleNameIsPortScan() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 22, 0),
                connection(IP, 80, 10),
                connection(IP, 443, 20));

        assertEquals(IP, alerts.get(0).getEntity());
        assertEquals("PortScan", alerts.get(0).getRuleName());
    }

    @Test
    void alertSeverityIsMediumByDefault() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 22, 0),
                connection(IP, 80, 10),
                connection(IP, 443, 20));

        assertEquals(Severity.MEDIUM, alerts.get(0).getSeverity());
    }

    @Test
    void alertSeverityIsHighForKnownBadSource() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                connection(IP, 22, 0),
                connection(IP, 80, 10),
                connection(IP, 443, 20)
                        .withTag(KnownBadIpEnricher.KNOWN_BAD_IP_TAG));

        assertEquals(Severity.HIGH, alerts.get(0).getSeverity());
    }

    @Test
    void defaultsToTenDistinctPortsWithinSixtySeconds() {
        final List<Alert> alerts = evaluateAll(
                new PortScanRule(),
                connection(IP, 21, 0),
                connection(IP, 22, 5),
                connection(IP, 23, 10),
                connection(IP, 25, 15),
                connection(IP, 53, 20),
                connection(IP, 80, 25),
                connection(IP, 110, 30),
                connection(IP, 143, 35),
                connection(IP, 443, 40),
                connection(IP, 3389, 45));

        assertEquals(1, alerts.size());
    }

    @Test
    void rejectsZeroThreshold() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PortScanRule(WINDOW_SECONDS, 0));
    }

    private static PortScanRule rule() {
        return new PortScanRule(WINDOW_SECONDS, THRESHOLD);
    }
}
