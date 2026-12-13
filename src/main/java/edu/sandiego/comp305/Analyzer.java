package edu.sandiego.comp305;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Analyzer {

    private static final Set<String> KNOWN_BAD_IPS =
            Set.of("203.0.113.66");

    private static final Map<String, String> LOCATIONS = Map.of(
            "10.0.0.20", "San Diego",
            "198.51.100.7", "China");

    private Analyzer() {
    }

    public static String analyze(final List<String> lines) {
        final LogParser parser = new AuthLogParser();
        final DetectionEngine detectionEngine = createDetectionEngine();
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

                responseManager.rollbackExpired(entry.get().getTimestamp());
            }
        }

        return formatReport(alerts,
                correlationEngine.getOpenIncidents(),
                responseManager.getActionsTaken());
    }

    public static String analyzeFile(final Path path) throws IOException {
        return analyze(Files.readAllLines(path));
    }

    private static DetectionEngine createDetectionEngine() {
        return new DetectionEngine(
                List.of(new KnownBadIPEnricher(KNOWN_BAD_IPS)),
                List.of(
                        new BruteForceRule(BruteForceRule.Target.SOURCE_IP),
                        new BruteForceRule(BruteForceRule.Target.USERNAME),
                        new PortScanRule(),
                        new PasswordSprayRule(),
                        new ImpossibleTravelRule(
                                new InMemoryLocationLookup(LOCATIONS))));
    }

    private static String formatReport(final List<Alert> alerts,
                                       final List<Incident> incidents,
                                       final List<String> actions) {
        final List<String> alertLines = new ArrayList<>();

        for (final Alert alert : alerts) {
            alertLines.add(formatAlert(alert));
        }

        final List<String> incidentLines = new ArrayList<>();

        for (final Incident incident : incidents) {
            incidentLines.add(formatIncident(incident));
        }

        final StringBuilder report = new StringBuilder();
        appendSection(report, "ALERTS", alertLines);
        appendSection(report, "INCIDENTS", incidentLines);
        appendSection(report, "ACTIONS", actions);

        return report.toString();
    }

    private static void appendSection(final StringBuilder report,
                                      final String title,
                                      final List<String> items) {
        report.append(title).append("\n");

        if (items.isEmpty()) {
            report.append("  none\n");
        }

        for (final String item : items) {
            report.append("  ").append(item).append("\n");
        }

        report.append("\n");
    }

    private static String formatAlert(final Alert alert) {
        return "[" + alert.getSeverity() + "] " + alert.getRuleName()
                + " on " + alert.getEntity();
    }

    private static String formatIncident(final Incident incident) {
        return incident.getID() + " " + incident.getEntity() + " "
                + incident.getSeverity() + " "
                + incident.getState().getName();
    }

    public static void main(final String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println(
                    "Usage: ./gradlew run --args=\"<log file>\"");
            return;
        }

        final Path path = Path.of(args[0]);

        if (!Files.exists(path)) {
            System.out.println("Could not read " + args[0]);
            return;
        }

        System.out.print(analyzeFile(path));
    }
}
