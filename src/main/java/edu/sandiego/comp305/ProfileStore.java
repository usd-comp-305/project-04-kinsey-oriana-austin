package edu.sandiego.comp305;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ProfileStore {

    private final Map<String, EntityProfile> profiles = new HashMap<>();

    public EntityProfile getProfile(final String entity) {
        Objects.requireNonNull(entity, "entity is required");

        if (entity.isBlank()) {
            throw new IllegalArgumentException("entity cannot be blank");
        }

        return profiles.computeIfAbsent(entity, key -> new EntityProfile());
    }

    public static String createIpKey(final String ip) {
        return "ip:" + ip;
    }

    public static String createUserKey(final String username) {
        return "user:" + username;
    }
}
