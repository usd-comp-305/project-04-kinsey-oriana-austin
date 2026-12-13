package edu.sandiego.comp305;

import java.util.Map;
import java.util.Objects;

public final class InMemoryLocationLookup implements LocationLookup {

    private final Map<String, String> locations;

    public InMemoryLocationLookup(final Map<String, String> locations) {
        this.locations = Map.copyOf(
                Objects.requireNonNull(locations, "locations is required"));
    }

    @Override
    public String locate(final String IP) {
        return locations.getOrDefault(IP, "UNKNOWN");
    }
}
