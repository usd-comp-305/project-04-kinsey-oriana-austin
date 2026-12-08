package edu.sandiego.comp305;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalyzerTest {

    private static final List<String> BRUTE_FORCE_LINES = List.of(
            "2026-12-01T10:00:00Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:01Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:02Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:03Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:04Z 10.0.0.5 - LOGIN_FAILURE 22");

    @Test
    void emptyLogReportsNothing() {
        final String expected = "ALERTS\n  none\n"
                + "INCIDENTS\n  none\n"
                + "ACTIONS\n  none\n";

        assertEquals(expected, Analyzer.analyze(List.of()));
    }

    @Test
    void bruteForceShowsUpInAlerts() {
        final String report = Analyzer.analyze(BRUTE_FORCE_LINES);

        assertTrue(report.contains(
                "[HIGH] BruteForce (source IP) on 10.0.0.5"));
    }

    @Test
    void bruteForceCreatesContainedIncident() {
        final String report = Analyzer.analyze(BRUTE_FORCE_LINES);

        assertTrue(report.contains("INC-001 10.0.0.5 HIGH Contained"));
    }

    @Test
    void bruteForceBlocksTheIp() {
        final String report = Analyzer.analyze(BRUTE_FORCE_LINES);

        assertTrue(report.contains("Block IP 10.0.0.5"));
    }
}
