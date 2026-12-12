package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static  org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InMemoryLocationLookupTest {

    private final LocationLookup lookup = new InMemoryLocationLookup(
            Map.of("10.0.0.20", "San Diego"));

    @Test
    void locatesAKnownIP() {
        assertEquals("San Diego", lookup.locate("10.0.0.20"));
    }

    @Test
    void returnsUnknownForAnUnlistedIp() {
        assertEquals("UNKNOWN", lookup.locate("8.8.8.8"));
    }

    @Test
    void rejectsNullLocations() {
        assertThrows(NullPointerException.class,
                () -> new InMemoryLocationLookup(null));
    }
}
