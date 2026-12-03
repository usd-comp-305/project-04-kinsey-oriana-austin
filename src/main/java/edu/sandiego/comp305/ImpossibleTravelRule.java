package edu.sandiego.comp305;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ImpossibleTravelRule implements DetectionRule {

    private record LoginRecord(String location, Instant timestamp) {
    }

    private final LocationLookup locationLookup;

    private final int windowSeconds;

    private final Map<String, LoginRecord> lastLoginByUser = new HashMap<>();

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
        if (entry.getEventType() != EventType.LOGIN_SUCCESS
        || entry.getUsername().isEmpty()) {
            return List.of();
        }
        final String user = entry.getUsername();
        final String currentLocation =
                locationLookup.locate(entry.getSourceIP());
        if (currentLocation == null
        || currentLocation.isBlank()
        || "UNKNOWN".equalsIgnoreCase(currentLocation)) {
            return List.of();
        }
        final Instant now = entry.getTimestamp();
        final LoginRecord previous =
                lastLoginByUser.put(user,
                        new LoginRecord(currentLocation, now));

        if (previous != null
                && !previous.equals(currentLocation)
        && Duration.between(previous.timestamp(), now).getSeconds()
        <= windowSeconds) {
            return List.of(new Alert(
                    getName(),
                    Severity.HIGH,
                    user,
                    now));
        }
        return List.of();
    }

    @Override
    public String getName() {
        return "ImpossibleTravel";
    }
}
