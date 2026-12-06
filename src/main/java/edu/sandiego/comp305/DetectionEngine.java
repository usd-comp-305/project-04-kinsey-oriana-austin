package edu.sandiego.comp305;

import java.util.ArrayList;
import java.util.List;

public class DetectionEngine {

    private final List<DetectionRule> rules;

    private final ProfileStore profiles = new ProfileStore();

    public DetectionEngine(
            final List<Enricher> enrichers,
            final List<DetectionRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public void registerRule(final DetectionRule rule) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void addEnricher(final Enricher enricher) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void addListener(final AlertListener listener) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Alert> process(final LogEntry entry) {
        final List<Alert> alerts = new ArrayList<>();
        for (final DetectionRule rule : rules) {
            alerts.addAll(rule.evaluate(entry, profiles));
        }
        return List.copyOf(alerts);
    }
}
