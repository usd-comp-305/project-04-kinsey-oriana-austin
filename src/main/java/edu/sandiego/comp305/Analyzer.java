package edu.sandiego.comp305;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

public class Analyzer {

    private Analyzer() {
    }

    public static String analyze(final List<String> lines) {
        final LogParser parser = new AuthLogParser();
        final DetectionEngine detectionEngine = new DetectionEngine(
                List.of(),
                List.of(new BruteForceRule(BruteForceRule.Target.SOURCE_IP)));

        final List<Alert> alerts = new ArrayList<>();
        for (final String line : lines) {
            final Optional<LogEntry> entry = parser.parse(line);
            if (entry.isPresent()) {
                alerts.addAll(detectionEngine.process(entry.get()));
            }
        }

        final StringBuilder report = new StringBuilder("ALERTS\n");
        if (alerts.isEmpty()) {
            report.append("  none\n");
        }
        for (final Alert alert : alerts) {
            report.append("  [").append(alert.getSeverity()).append("] ")
                    .append(alert.getRuleName()).append(" on ")
                    .append(alert.getEntity()).append("\n");
        }
        report.append("INCIDENTS\n  none\n");
        report.append("ACTIONS\n  none\n");
        return report.toString();
    }

    public static void main(final String[] args) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
