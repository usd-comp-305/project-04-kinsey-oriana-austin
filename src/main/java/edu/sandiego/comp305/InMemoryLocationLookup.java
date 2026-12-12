package edu.sandiego.comp305;

import java.util.Map;

public final class InMemoryLocationLookup implements LocationLookup {

    private final Map<String, String> locations;

    public InMemoryLocationLookup(final Map<String, String> locations) {
        this.locations = Map.copyOf(locations);
    }

    @Override
    public String locate(final String IP) {
        return locations.getOrDefault(IP, "UNKNOWN");
    }
}
