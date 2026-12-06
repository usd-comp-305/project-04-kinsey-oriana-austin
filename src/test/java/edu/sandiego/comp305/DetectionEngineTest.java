package edu.sandiego.comp305;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static edu.sandiego.comp305.LogEntries.failure;

import java.util.List;
import org.junit.jupiter.api.Test;

class DetectionEngineTest {
    @Test
    void returnsNoAlertsWhenNoRulesAreConfigured() {
        final DetectionEngine engine =
                new DetectionEngine(List.of(), List.of());

        final List<Alert> alerts =
                engine.process(failure("10.0.0.5", "alice", 0));

        assertTrue(alerts.isEmpty());
    }
}
