package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

public class LockedAccounts {

    private final Set<String> lockedUsers = new HashSet<>();

    public boolean isLocked(final String username) {
        return lockedUsers.contains(username);
    }

    public void lock(final String username) {
        Objects.requireNonNull(username, "username is required");

        if (username.isBlank()) {
            throw new IllegalArgumentException("username cannot be blank");
        }

        lockedUsers.add(username);
    }

    public void unlock(final String username) {
        lockedUsers.remove(username);
    }
}
