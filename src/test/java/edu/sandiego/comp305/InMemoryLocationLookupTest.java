package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryLocationLookupTest {

    private final LocationLookup lookup = new InMemoryLocationLookup(
            Map.of("10.0.0.20", "San Diego"));

    @Test
    void locatesAKnownIP() {
        assertEquals("San Diego", lookup.locate("10.0.0.20"));
    }

    @Test
    void returnsUnknownForAnUnlistedIP() {
        assertEquals("UNKNOWN", lookup.locate("8.8.8.8"));
    }

    @Test
    void rejectsNullLocations() {
        assertThrows(NullPointerException.class,
                () -> new InMemoryLocationLookup(null));
    }

    @Test
    void impossibleTravelLocksAccount() {
        final List<String> lines = List.of(
                "2026-12-01T10:00:00Z 10.0.0.20 michelle LOGIN_SUCCESS 22",
                "2026-12-01T10:10:00Z 198.51.100.7 michelle LOGIN_SUCCESS 22");

        final String report = Analyzer.analyze(lines);

        assertTrue(report.contains("[HIGH] ImpossibleTravel on michelle"));
        assertTrue(report.contains("Lock account michelle"));
    }
}
