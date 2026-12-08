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

        final CorrelationEngine correlationEngine = new CorrelationEngine();
        final ResponseManager responseManager = new ResponseManager(
                new BlockList(), new LockedAccounts(), new Watchlist());
        correlationEngine.addListener(responseManager);

        final List<Alert> alerts = new ArrayList<>();
        for (final String line : lines) {
            final Optional<LogEntry> entry = parser.parse(line);
            if (entry.isPresent()) {
                final List<Alert> found = detectionEngine.process(entry.get());
                alerts.addAll(found);
                for (final Alert alert : found) {
                    correlationEngine.onAlert(alert);
                }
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
        report.append("INCIDENTS\n");
        final List<Incident> incidents = correlationEngine.getOpenIncidents();
        if (incidents.isEmpty()) {
            report.append("  none\n");
        }
        for (final Incident incident : incidents) {
            report.append("  ").append(incident.getID()).append(" ")
                    .append(incident.getEntity()).append(" ")
                    .append(incident.getSeverity()).append(" ")
                    .append(incident.getState().getName()).append("\n");
        }
        report.append("ACTIONS\n");
        final List<String> actions = responseManager.getActionsTaken();
        if (actions.isEmpty()) {
            report.append("  none\n");
        }
        for (final String action : actions) {
            report.append("  ").append(action).append("\n");
        }
        return report.toString();
    }

    public static void main(final String[] args) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
