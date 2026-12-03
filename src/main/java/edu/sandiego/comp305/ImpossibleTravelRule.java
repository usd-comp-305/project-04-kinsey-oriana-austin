package edu.sandiego.comp305;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ImpossibleTravelRule implements DetectionRule {

    private final LocationLookup locationLookup;

    private final int windowSeconds;

    private final Map<String, String> lastLocationByUser = new HashMap<>();

    public ImpossibleTravelRule(
            final LocationLookup locationLookup,
            final int windowSeconds) {
        this.locationLookup = Objects.requireNonNull(
                locationLookup, "locationLookup is required");
        this.windowSeconds = windowSeconds;
    }

    @Override
    public List<Alert> evaluate(
            final LogEntry entry,
            final ProfileStore profiles) {
        final String user = entry.getUsername();
        final String currentLocation =
                locationLookup.locate(entry.getSourceIP());
        final String previousLocation =
                lastLocationByUser.put(user, currentLocation);

        if (previousLocation != null
                && !previousLocation.equals(currentLocation)) {
            return List.of(new Alert(
                    getName(),
                    Severity.HIGH,
                    user,
                    entry.getTimestamp()));
        }
        return List.of();
    }

    @Override
    public String getName() {
        return "ImpossibleTravel";
    }
}
