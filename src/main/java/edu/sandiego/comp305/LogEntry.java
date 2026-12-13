package edu.sandiego.comp305;

import java.time.Instant;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;

public final class LogEntry {

    private final Instant timestamp;

    private final String sourceIP;

    private final String username;

    private final EventType eventType;

    private final int port;

    private final Set<String> tags;

    public LogEntry(
            final Instant timestamp,
            final String sourceIP,
            final String username,
            final EventType eventType,
            final int port) {
        this(timestamp, sourceIP, username, eventType, port, Set.of());
    }

    public LogEntry(
            final Instant timestamp,
            final String sourceIP,
            final String username,
            final EventType eventType,
            final int port,
            final Set<String> tags) {
        this.timestamp = Objects.requireNonNull(
                timestamp, "timestamp is required");
        this.sourceIP = Objects.requireNonNull(
                sourceIP, "source IP is required");
        this.username = Objects.requireNonNull(
                username, "username is required");
        this.eventType = Objects.requireNonNull(
                eventType, "event type is required");
        this.port = validatePort(port);
        this.tags = Set.copyOf(Objects.requireNonNull(
                tags, "tags are required"));
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getSourceIP() {
        return sourceIP;
    }

    public String getUsername() {
        return username;
    }

    public EventType getEventType() {
        return eventType;
    }

    public int getPort() {
        return port;
    }

    public Set<String> getTags() {
        return tags;
    }

    public LogEntry withTag(final String tag) {
        Objects.requireNonNull(tag, "tag is required");

        final Set<String> updateTags = new HashSet<>(this.tags);

        updateTags.add(tag);

        return new LogEntry(
                this.timestamp,
                this.sourceIP,
                this.username,
                this.eventType,
                this.port,
                updateTags);
    }

    private static int validatePort(final int port) {
        if (port < 0 || port > PortConstants.MAX_PORT) {
            throw new IllegalArgumentException(
                    "port must be between 0 and " + PortConstants.MAX_PORT);
        }
        return port;
    }
}
