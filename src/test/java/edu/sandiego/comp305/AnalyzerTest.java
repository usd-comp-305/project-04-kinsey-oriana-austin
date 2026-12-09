package edu.sandiego.comp305;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalyzerTest {

    private static final List<String> BRUTE_FORCE_LINES = List.of(
            "2026-12-01T10:00:00Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:01Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:02Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:03Z 10.0.0.5 - LOGIN_FAILURE 22",
            "2026-12-01T10:00:04Z 10.0.0.5 - LOGIN_FAILURE 22");

    @Test
    void emptyLogReportsNothing() {
        final String expected = "ALERTS\n  none\n\n"
                + "INCIDENTS\n  none\n\n"
                + "ACTIONS\n  none\n\n";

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

    @Test
    void bruteForceOnUsernameLocksTheAccount() {
        final List<String> lines = List.of(
                "2026-12-01T10:00:00Z 10.0.0.1 michelle LOGIN_FAILURE 22",
                "2026-12-01T10:00:01Z 10.0.0.2 michelle LOGIN_FAILURE 22",
                "2026-12-01T10:00:02Z 10.0.0.3 michelle LOGIN_FAILURE 22",
                "2026-12-01T10:00:03Z 10.0.0.4 michelle LOGIN_FAILURE 22",
                "2026-12-01T10:00:04Z 10.0.0.5 michelle LOGIN_FAILURE 22");

        final String report = Analyzer.analyze(lines);

        assertTrue(report.contains("Lock account michelle"));
    }

    @Test
    void portScanWatchesTheIp() {
        final List<String> lines = List.of(
                "2026-12-01T10:00:00Z 10.0.0.9 - CONNECTION_ATTEMPT 20",
                "2026-12-01T10:00:01Z 10.0.0.9 - CONNECTION_ATTEMPT 21",
                "2026-12-01T10:00:02Z 10.0.0.9 - CONNECTION_ATTEMPT 22",
                "2026-12-01T10:00:03Z 10.0.0.9 - CONNECTION_ATTEMPT 23",
                "2026-12-01T10:00:04Z 10.0.0.9 - CONNECTION_ATTEMPT 24",
                "2026-12-01T10:00:05Z 10.0.0.9 - CONNECTION_ATTEMPT 25",
                "2026-12-01T10:00:06Z 10.0.0.9 - CONNECTION_ATTEMPT 26",
                "2026-12-01T10:00:07Z 10.0.0.9 - CONNECTION_ATTEMPT 27",
                "2026-12-01T10:00:08Z 10.0.0.9 - CONNECTION_ATTEMPT 28",
                "2026-12-01T10:00:09Z 10.0.0.9 - CONNECTION_ATTEMPT 29");

        final String report = Analyzer.analyze(lines);

        assertTrue(report.contains("[MEDIUM] PortScan on 10.0.0.9"));
        assertTrue(report.contains("Watch IP 10.0.0.9"));
    }

    @Test
    void passwordSprayShowsUpInAlerts() {
        final List<String> lines = List.of(
                "2026-12-01T10:00:00Z 10.0.0.7 alice LOGIN_FAILURE 22",
                "2026-12-01T10:00:01Z 10.0.0.7 bob LOGIN_FAILURE 22",
                "2026-12-01T10:00:02Z 10.0.0.7 carol LOGIN_FAILURE 22",
                "2026-12-01T10:00:03Z 10.0.0.7 dave LOGIN_FAILURE 22",
                "2026-12-01T10:00:04Z 10.0.0.7 erin LOGIN_FAILURE 22");

        final String report = Analyzer.analyze(lines);

        assertTrue(report.contains("[HIGH] PasswordSpray on 10.0.0.7"));
    }

    @Test
    void knownBadIpMakesBruteForceCritical() {
        final List<String> lines = List.of(
                "2026-12-01T10:00:00Z 203.0.113.66 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:01Z 203.0.113.66 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:02Z 203.0.113.66 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:03Z 203.0.113.66 - LOGIN_FAILURE 22",
                "2026-12-01T10:00:04Z 203.0.113.66 - LOGIN_FAILURE 22");

        final String report = Analyzer.analyze(lines);

        assertTrue(report.contains(
                "[CRITICAL] BruteForce (source IP) on 203.0.113.66"));
    }

    @Test
    void expiredBlockIsUndone() {
        final List<String> lines = new ArrayList<>(BRUTE_FORCE_LINES);
        lines.add("2026-12-01T10:40:00Z 10.0.0.8 - LOGIN_SUCCESS 22");

        final String report = Analyzer.analyze(lines);

        assertTrue(report.contains("Undo Block IP 10.0.0.5"));
    }

    @Test
    void analyzeFileReadsTheLogFile() throws IOException {
        final String report = Analyzer.analyzeFile(
                Path.of("src/test/resources/auth.log"));

        assertTrue(report.contains("Block IP 10.0.0.5"));
    }
}
