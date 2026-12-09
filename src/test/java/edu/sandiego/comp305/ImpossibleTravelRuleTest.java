package edu.sandiego.comp305;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static edu.sandiego.comp305.LogEntries.success;
import static edu.sandiego.comp305.LogEntries.failure;
import static edu.sandiego.comp305.LogEntries.connection;

class ImpossibleTravelRuleTest {

    private static final String USER = "alice";

    private static final String NY_IP = "10.0.0.1";

    private static final String LONDON_IP = "10.0.0.2";

    private static final int WINDOW_SECONDS = 3600;

    @Test
    void alertsWhenSameUserLogsInFromDifferentLocationsWithinWindow() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                success(LONDON_IP, USER, 600));

        assertEquals(1, alerts.size());
    }

    @Test
    void doesNotAlertWhenUserLogsInFromSameLocation() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                success(NY_IP, USER, 300));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void doesNotAlertWhenTravelOccursAfterWindowExpires() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                success(LONDON_IP, USER, 3601));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void ignoresFailedLoginsAndConnectionAttempts() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                failure(LONDON_IP, USER, 100),
                connection(LONDON_IP, 22, 200));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void ignoresEntriesWithEmptyUsername() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, "", 0),
                success(LONDON_IP, "", 100));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void ignoresUnknownLocations() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                success("10.0.0.99", USER, 100));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void tracksUsersIndependently() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, "alice", 0),
                success(LONDON_IP, "bob", 100));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void alertEntityIsUsernameAndRuleNameIsImpossibleTravel() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                success(LONDON_IP, USER, 600));

        assertEquals(USER, alerts.get(0).getEntity());
        assertEquals("ImpossibleTravel", alerts.get(0).getRuleName());
    }

    @Test
    void alertSeverityIsHighByDefault() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                success(LONDON_IP, USER, 600));

        assertEquals(Severity.HIGH, alerts.get(0).getSeverity());
    }

    @Test
    void alertSeverityIsCriticalForKnownBadSource() {
        final List<Alert> alerts = evaluateAll(
                rule(),
                success(NY_IP, USER, 0),
                success(LONDON_IP, USER, 600)
                        .withTag(KnownBadIpEnricher.KNOWN_BAD_IP_TAG));

        assertEquals(Severity.CRITICAL, alerts.get(0).getSeverity());
    }

    @Test
    void defaultsToOneHourWindow() {
        final Map<String, String> locations = Map.of(
                NY_IP, "New York",
                LONDON_IP, "London");
        final ImpossibleTravelRule defaultRule = new ImpossibleTravelRule(
                ip -> locations.getOrDefault(ip, "UNKNOWN"));

        final List<Alert> alerts = evaluateAll(
                defaultRule,
                success(NY_IP, USER, 0),
                success(LONDON_IP, USER, 3600));

        assertEquals(1, alerts.size());
    }

    @Test
    void rejectsNullLookupOrNonPositiveWindow() {
        assertThrows(
                NullPointerException.class,
                () -> new ImpossibleTravelRule(null, WINDOW_SECONDS));
        assertThrows(
                IllegalArgumentException.class,
                () -> new ImpossibleTravelRule(ip -> "NY", 0));
    }

    private static ImpossibleTravelRule rule() {
        final Map<String, String> locations = Map.of(
                NY_IP, "New York",
                LONDON_IP, "London");
        final LocationLookup lookup =
                ip -> locations.getOrDefault(ip, "UNKNOWN");
        return new ImpossibleTravelRule(lookup, WINDOW_SECONDS);
    }

    private static List<Alert> evaluateAll(
            final DetectionRule rule, final LogEntry... entries) {
        final ProfileStore profiles = new ProfileStore();
        final List<Alert> alerts = new ArrayList<>();
        for (final LogEntry entry : entries) {
            alerts.addAll(rule.evaluate(entry, profiles));
        }
        return alerts;
    }
}
