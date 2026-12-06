package edu.sandiego.comp305;

import java.util.List;

public class DetectionEngine {

    public DetectionEngine(
            final List<Enricher> enrichers,
            final List<DetectionRule> rules) {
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
        return List.of();
    }
}
