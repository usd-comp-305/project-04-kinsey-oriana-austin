package edu.sandiego.comp305;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalyzerTest {

    @Test
    void emptyLogReportsNothing() {
        final String expected = "ALERTS\n  none\n"
                + "INCIDENTS\n  none\n"
                + "ACTIONS\n  none\n";

        assertEquals(expected, Analyzer.analyze(List.of()));
    }

    @Test
    void bruteForceShowsUpInAlerts() {
        final List<String> lines = List.of(
                "2026-12-01T10:00:00Z 10.0.0.5 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:01Z 10.0.0.5 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:02Z 10.0.0.5 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:03Z 10.0.0.5 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:04Z 10.0.0.5 - LOGIN_FAILURE 22");
        final String report = Analyzer.analyze(lines);

        assertTrue(report.contains(
                "[HIGH] BruteForce (source IP) on 10.0.0.5"));
    }
}
