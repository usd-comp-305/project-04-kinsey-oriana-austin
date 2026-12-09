package edu.sandiego.comp305;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static edu.sandiego.comp305.LogEntries.failure;

class DetectionEngineTest {

    @Test
    void returnsNoAlertsWhenNoRulesAreConfigured() {
        final DetectionEngine engine =
                new DetectionEngine(List.of(), List.of());

        final List<Alert> alerts =
                engine.process(failure("10.0.0.5", "alice", 0));

        assertTrue(alerts.isEmpty());
    }

    @Test
    void evaluatesRuleAcrossEntriesAndReturnsTriggeredAlerts() {
        final DetectionRule bruteForce =
                new BruteForceRule(BruteForceRule.Target.SOURCE_IP, 60, 2);
        final DetectionEngine engine =
                new DetectionEngine(List.of(), List.of(bruteForce));

        assertTrue(engine.process(failure("10.0.0.5", "alice", 0)).isEmpty());

        final List<Alert> alerts =
                engine.process(failure("10.0.0.5", "alice", 10));

        assertEquals(1, alerts.size());
        assertEquals("BruteForce (source IP)", alerts.get(0).getRuleName());
    }

    @Test
    void enrichesEntryBeforeEvaluatingRules() {
        final Enricher enricher =
                new KnownBadIpEnricher(Set.of("10.0.0.5"));
        final DetectionRule bruteForce =
                new BruteForceRule(BruteForceRule.Target.SOURCE_IP, 60, 2);
        final DetectionEngine engine =
                new DetectionEngine(List.of(enricher), List.of(bruteForce));

        engine.process(failure("10.0.0.5", "alice", 0));
        final List<Alert> alerts =
                engine.process(failure("10.0.0.5", "alice", 10));

        assertEquals(1, alerts.size());
        assertEquals(Severity.CRITICAL, alerts.get(0).getSeverity());
    }

    @Test
    void collectsAlertsFromMultipleMatchingRules() {
        final DetectionRule byIp =
                new BruteForceRule(BruteForceRule.Target.SOURCE_IP, 60, 2);
        final DetectionRule byUser =
                new BruteForceRule(BruteForceRule.Target.USERNAME, 60, 2);
        final DetectionEngine engine =
                new DetectionEngine(List.of(), List.of(byIp, byUser));

        engine.process(failure("10.0.0.5", "alice", 0));
        final List<Alert> alerts =
                engine.process(failure("10.0.0.5", "alice", 10));

        assertEquals(2, alerts.size());
    }

    @Test
    void processAllEvaluatesEntriesInOrderAndAggregatesAlerts() {
        final DetectionRule bruteForce =
                new BruteForceRule(BruteForceRule.Target.SOURCE_IP, 60, 2);
        final DetectionEngine engine = new DetectionEngine(
                List.of(), List.of(bruteForce));

        final List<Alert> alerts = engine.processAll(List.of(
                failure("10.0.0.5", "alice", 0),
                failure("10.0.0.5", "alice", 10)));

        assertEquals(1, alerts.size());
    }

    @Test
    void sharesProfileStoreAcrossEvaluations() {
        final List<ProfileStore> seenProfiles = new ArrayList<>();
        final DetectionRule spyRule = new DetectionRule() {
            @Override
            public List<Alert> evaluate(
                    final LogEntry entry, final ProfileStore profiles) {
                seenProfiles.add(profiles);
                return List.of();
            }

            @Override
            public String getName() {
                return "SpyRule";
            }
        };
        final DetectionEngine engine =
                new DetectionEngine(List.of(), List.of(spyRule));

        engine.process(failure("10.0.0.5", "alice", 0));
        engine.process(failure("10.0.0.5", "alice", 10));

        assertEquals(2, seenProfiles.size());
        assertSame(seenProfiles.get(0), seenProfiles.get(1));
    }

    @Test
    void rejectsNullArguments() {
        final DetectionEngine engine =
                new DetectionEngine(List.of(), List.of());

        assertThrows(
                NullPointerException.class,
                () -> new DetectionEngine(null, List.of()));
        assertThrows(
                NullPointerException.class,
                () -> new DetectionEngine(List.of(), null));
        assertThrows(
                NullPointerException.class,
                () -> engine.process(null));
        assertThrows(
                NullPointerException.class,
                () -> engine.processAll(null));
    }
}
