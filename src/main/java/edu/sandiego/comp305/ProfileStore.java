package edu.sandiego.comp305;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ProfileStore {

    private final Map<String, EntityProfile> profiles = new HashMap<>();

    public EntityProfile getProfile(final String entity) {
        Objects.requireNonNull(entity, "entity is required");

        if (entity.isEmpty()) {
            throw new IllegalArgumentException("entity cannot be empty");
        }

        return profiles.computeIfAbsent(entity, key -> new EntityProfile());
    }
}
