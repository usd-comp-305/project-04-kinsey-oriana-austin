package edu.sandiego.comp305;

import java.util.HashMap;
import java.util.Map;

public class ProfileStore {

    private final Map<String, EntityProfile> profiles = new HashMap<>();

    public EntityProfile getProfile(final String entity) {
        return profiles.computeIfAbsent(entity, key -> new EntityProfile());
    }
}
