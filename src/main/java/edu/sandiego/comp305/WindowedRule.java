package edu.sandiego.comp305;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.List;
import java.util.Objects;
import java.util.HashMap;

public abstract class WindowedRule implements DetectionRule {

    private final int windowSeconds;

    private final int threshold;

    private final Map<String, Deque<LogEntry>> recentEntries =
            new HashMap<>();

    protected WindowedRule(final int windowSeconds, final int threshold) {
        this.windowSeconds = validatePositive(windowSeconds, "windowSeconds");
        this.threshold = validatePositive(threshold, "threshold");
    }

    @Override
    @SuppressWarnings("removal")
    protected final void finalize() {
        // Intentionally empty: stops subclasses from adding a
        // finalizer, which keeps a half-built object (constructor threw)
        // from escaping.
    }

    private static int validatePositive(final int value, final String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive");
        }

        return value;
    }

    @Override
    public List<Alert> evaluate(
            final LogEntry entry,
            final ProfileStore profiles) {
        validateInputs(entry, profiles);

        if (!countsTowardsWindowEntry(entry, profiles)) {
            return List.of();
        }

        final Deque<LogEntry> entries = getEntriesForGroup(entry);
        recordEntry(entries, entry);

        if (hasReachedThreshold(entries)) {
            return triggerAlert(entries, entry);
        }

        return List.of();
    }

    private void validateInputs(final LogEntry entry,
                                final ProfileStore profiles) {
        Objects.requireNonNull(entry, "entry is required");
        Objects.requireNonNull(profiles, "profiles is required");
    }

    private Deque<LogEntry> getEntriesForGroup(final LogEntry entry) {
        return recentEntries.computeIfAbsent(
                groupKey(entry), key -> new ArrayDeque<>());
    }

    private void recordEntry(final Deque<LogEntry> entries,
                             final LogEntry entry) {
        evictExpiredEntries(entries, entry.getTimestamp());
        entries.addLast(entry);
    }

    private void evictExpiredEntries(final Deque<LogEntry> entries,
                                     final Instant now) {
        final Instant cutoff = now.minusSeconds(windowSeconds);
        while (!entries.isEmpty()
                && entries.peekFirst().getTimestamp().isBefore(cutoff)) {
            entries.removeFirst();
        }
    }

    private boolean hasReachedThreshold(final Deque<LogEntry> entries) {
        return countIn(List.copyOf(entries)) >= threshold;
    }

    private List<Alert> triggerAlert(final Deque<LogEntry> entries,
                                     final LogEntry entry) {
        entries.clear();
        return List.of(buildAlert(entry));
    }

    protected abstract boolean countsTowardsWindowEntry(
            final LogEntry entry,
            final ProfileStore profiles);

    protected abstract Alert buildAlert(final LogEntry entry);

    protected String groupKey(final LogEntry entry) {
        return entry.getSourceIP();
    }

    protected int countIn(final List<LogEntry> window) {
        return window.size();
    }
}
