package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;

public class LockedAccounts {

    private final Set<String> lockedUsers = new HashSet<>();

    public boolean isLocked(final String username) {
        return lockedUsers.contains(username);
    }

    public void lock(final String username) {
        lockedUsers.add(username);
    }

    public void unlock(final String username) {
        lockedUsers.remove(username);
    }
}
