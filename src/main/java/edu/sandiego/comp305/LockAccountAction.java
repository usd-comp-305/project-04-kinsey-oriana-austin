package edu.sandiego.comp305;

import java.util.Objects;

public final class LockAccountAction implements ResponseAction {

    private final LockedAccounts lockedAccounts;

    private final String username;

    public LockAccountAction(
            final LockedAccounts lockedAccounts, final String username) {
        this.lockedAccounts = Objects.requireNonNull(
                lockedAccounts, "locked account is required");

        Objects.requireNonNull(username, "username is required");

        if (username.isBlank()) {
            throw new IllegalArgumentException("username cannot be blank");
        }

        this.username = username;
    }

    @Override
    public void execute(final Incident incident) {
        lockedAccounts.lock(username);
    }

    @Override
    public void undo() {
        lockedAccounts.unlock(username);
    }

    @Override
    public String describe() {
        return "Lock account " + username;
    }
}
