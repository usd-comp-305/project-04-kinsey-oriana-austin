package edu.sandiego.comp305;

public class LockAccountAction implements ResponseAction {

    private final LockedAccounts lockedAccounts;

    private final String username;

    public LockAccountAction(
            final LockedAccounts lockedAccounts, final String username) {
        this.lockedAccounts = lockedAccounts;
        this.username = username;
    }

    @Override
    public void execute(final Incident incident) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public String describe() {
        return "Lock account " + username;
    }
}
