package edu.sandiego.comp305;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ProfileStore {

    private final Map<String, EntityProfile> profiles = new HashMap<>();

    public EntityProfile getProfile(final String entity) {
        validateString(entity, "entity");

        return profiles.computeIfAbsent(entity, key -> new EntityProfile());
    }

    public static String createIpKey(final String ip) {
        validateString(ip, "ip");

        return "ip:" + ip;
    }

    public static String createUserKey(final String username) {
        validateString(username, "username");

        return "user:" + username;
    }

    private static void validateString(
            final String value, final String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be blank");
        }
    }
}
