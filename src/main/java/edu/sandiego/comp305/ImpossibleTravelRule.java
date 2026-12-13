package edu.sandiego.comp305;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ImpossibleTravelRule implements DetectionRule {

    private static final int DEFAULT_WINDOW_SECONDS = 3600;

    private static final String UNKNOWN_LOCATION = "UNKNOWN";

    private final LocationLookup locationLookup;

    private final int windowSeconds;

    private final Map<String, LoginRecord> lastLoginByUser = new HashMap<>();

    public ImpossibleTravelRule(final LocationLookup locationLookup) {
        this(locationLookup, DEFAULT_WINDOW_SECONDS);
    }

    public ImpossibleTravelRule(
            final LocationLookup locationLookup,
            final int windowSeconds) {
        this.locationLookup = Objects.requireNonNull(
                locationLookup, "locationLookup is required");
        if (windowSeconds <= 0) {
            throw new IllegalArgumentException(
                    "windowSeconds must be positive");
        }
        this.windowSeconds = windowSeconds;
    }

    @Override
    public String getName() {
        return "ImpossibleTravel";
    }

    @Override
    public List<Alert> evaluate(
            final LogEntry entry,
            final ProfileStore profiles) {
        Objects.requireNonNull(entry, "entry is required");
        Objects.requireNonNull(profiles, "profiles is required");

        if (!isEligibleLogin(entry)) {
            return List.of();
        }

        final String currentLocation =
                locationLookup.locate(entry.getSourceIP());
        if (isUnknown(currentLocation)) {
            return List.of();
        }

        return evaluateTravel(entry, currentLocation);
    }

    private static boolean isEligibleLogin(final LogEntry entry) {
        return entry.getEventType() == EventType.LOGIN_SUCCESS
                && !entry.getUsername().isEmpty();
    }

    private List<Alert> evaluateTravel(
            final LogEntry entry,
            final String currentLocation) {
        final String user = entry.getUsername();
        final Instant now = entry.getTimestamp();
        final LoginRecord previous = lastLoginByUser.put(
                user, new LoginRecord(currentLocation, now));

        if (isImpossibleTravel(previous, currentLocation, now)) {
            return List.of(buildAlert(entry, user, now));
        }
        return List.of();
    }

    private boolean isImpossibleTravel(
            final LoginRecord previous,
            final String currentLocation,
            final Instant now) {
        return previous != null
                && !previous.location().equals(currentLocation)
                && Duration.between(previous.timestamp(), now).getSeconds()
                <= windowSeconds;
    }

    private static boolean isUnknown(final String location) {
        return location == null
                || location.isBlank()
                || UNKNOWN_LOCATION.equalsIgnoreCase(location);
    }

    private Alert buildAlert(
            final LogEntry entry,
            final String user,
            final Instant timestamp) {
        return new Alert(
                getName(),
                severityFor(entry),
                user,
                timestamp);
    }

    private Severity severityFor(final LogEntry entry) {
        if (entry.getTags().contains(KnownBadIPEnricher.KNOWN_BAD_IP_TAG)) {
            return Severity.CRITICAL;
        }
        return Severity.HIGH;
    }

    private static record LoginRecord(String location, Instant timestamp) {
    }
}
