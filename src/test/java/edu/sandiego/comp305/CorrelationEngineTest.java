package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CorrelationEngineTest {

    @Test
    void startWithNoOpenIncidents() {
        final CorrelationEngine engine = new CorrelationEngine();

        assertTrue(engine.getOpenIncidents().isEmpty());
    }
}
