package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class LogEntryTest {

    private static final int PORT = 22;

    private static final String IP = "10.0.0.5";

    private static final String USER = "alice";

    private static final Instant TIME = Instant.parse("2026-12-01T10:15:30Z");

    private static final EventType TYPE = EventType.LOGIN_FAILURE;

    private static final String KNOWN_BAD_IP_TAG = "KNOWN_BAD_IP";

    @Test
    void returnsTimestampItWasCreatedWith() {
        final Instant time = TIME;

        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);

        assertEquals(time, entry.getTimestamp());
    }

    @Test
    void returnsSourceIpItWasCreatedWith() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);
        assertEquals("10.0.0.5", entry.getSourceIP());
    }

    @Test
    void returnsUsernameItWasCreatedWith() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);
        assertEquals("alice", entry.getUsername());
    }

    @Test
    void returnsEventTypeItWasCreatedWith() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);
        assertEquals(EventType.LOGIN_FAILURE, entry.getEventType());
    }

    @Test
    void returnsPortItWasCreatedWith() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);
        assertEquals(22, entry.getPort());
    }

    @Test
    void rejectsNullTimestamp() {
        assertThrows(
                NullPointerException.class,
                ()-> new LogEntry(null, IP, USER, TYPE, PORT));
    }

    @Test
    void rejectsNullSourceIp() {
        assertThrows(
                NullPointerException.class,
                ()-> new LogEntry(TIME, null, USER, TYPE, PORT));
    }

    @Test
    void rejectsNullUsername() {
        assertThrows(
                NullPointerException.class,
                ()-> new LogEntry(TIME, IP, null, TYPE, PORT));
    }

    @Test
    void rejectsNullEventType() {
        assertThrows(
                NullPointerException.class,
                ()-> new LogEntry(TIME, IP, USER, null, PORT));
    }

    @Test
    void rejectsPortAboveMaximum() {
        assertThrows(
                IllegalArgumentException.class,
                ()-> new LogEntry(TIME, IP, USER, TYPE, 65536));
    }

    @Test
    void rejectsNegativePort() {
        assertThrows(
                IllegalArgumentException.class,
                ()-> new LogEntry(TIME, IP, USER, TYPE, -1));
    }

    @Test
    void acceptsLowestPort() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, 0);
        assertEquals(0, entry.getPort());
    }

    @Test
    void acceptsHighestPort() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, 65535);
        assertEquals(65535, entry.getPort());
    }

    @Test
    void hasNoTagsByDefault() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);

        assertTrue(entry.getTags().isEmpty());
    }

    @Test
    void returnsTagsItWasCreatedWith() {
        final LogEntry entry = new LogEntry(
                TIME, IP, USER, TYPE, PORT, Set.of(KNOWN_BAD_IP_TAG));

        assertEquals(Set.of(KNOWN_BAD_IP_TAG), entry.getTags());
    }

    @Test
    void rejectsNullTags() {
        assertThrows(
                NullPointerException.class,
                () -> new LogEntry(TIME, IP, USER, TYPE, PORT, null));
    }

    @Test
    void ignoresLaterChangesToTheSetItWasGiven() {
        final Set<String> tags = new HashSet<>();
        tags.add(KNOWN_BAD_IP_TAG);
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT, tags);

        tags.add("other");

        assertEquals(Set.of(KNOWN_BAD_IP_TAG), entry.getTags());
    }

    @Test
    void doesNotAllowTagsToBeChangedThroughTheGetter() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);
        final Set<String> tags = entry.getTags();

        assertThrows(
                UnsupportedOperationException.class,
                () -> tags.add(KNOWN_BAD_IP_TAG));
    }

    @Test
    void withTagAddsTheTag() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);

        assertEquals(Set.of(KNOWN_BAD_IP_TAG),
                entry.withTag(KNOWN_BAD_IP_TAG).getTags());
    }

    @Test
    void withTagKeepsExistingTags() {
        final LogEntry entry = new LogEntry(
                TIME, IP, USER, TYPE, PORT, Set.of("first"));

        assertEquals(
                Set.of("first", "second"),
                entry.withTag("second").getTags());
    }

    @Test
    void withTagReturnsANewEntry() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);

        assertNotSame(entry, entry.withTag(KNOWN_BAD_IP_TAG));
    }

    @Test
    void withTagCopiesTheOtherFields() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);

        final LogEntry tagged = entry.withTag(KNOWN_BAD_IP_TAG);

        assertAll(
                () -> assertEquals(TIME, tagged.getTimestamp()),
                () -> assertEquals(IP, tagged.getSourceIP()),
                () -> assertEquals(USER, tagged.getUsername()),
                () -> assertEquals(TYPE, tagged.getEventType()),
                () -> assertEquals(PORT, tagged.getPort()));
    }

    @Test
    void withTagRejectsNullTag() {
        final LogEntry entry = new LogEntry(TIME, IP, USER, TYPE, PORT);

        assertThrows(
                NullPointerException.class,
                () -> assertNotNull(entry.withTag(null)));
    }

    @Test
    void withTagIgnoresADuplicateTag() {
        final LogEntry entry = new LogEntry(
                TIME, IP, USER, TYPE, PORT, Set.of(KNOWN_BAD_IP_TAG));

        assertEquals(Set.of(KNOWN_BAD_IP_TAG),
                entry.withTag(KNOWN_BAD_IP_TAG).getTags());
    }
}
