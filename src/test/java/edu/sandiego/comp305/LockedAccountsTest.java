package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LockedAccountsTest {

    private static final String USER = "michelle";

    private static final String OTHER_USER = "bob";

    private final LockedAccounts lockedAccounts = new LockedAccounts();

    @Test
    void notLockedByDefault() {
        assertFalse(lockedAccounts.isLocked(USER));
    }

    @Test
    void lockedAfterLocking() {
        lockedAccounts.lock(USER);

        assertTrue(lockedAccounts.isLocked(USER));
    }

    @Test
    void notLockedAfterUnlocking() {
        lockedAccounts.lock(USER);

        lockedAccounts.unlock(USER);

        assertFalse(lockedAccounts.isLocked(USER));
    }

    @Test
    void lockingAUserDoesNotLockAnother() {
        lockedAccounts.lock(USER);

        assertFalse(lockedAccounts.isLocked(OTHER_USER));
    }

    @Test
    void lockRejectsNullUsername() {
        assertThrows(NullPointerException.class,
                () -> lockedAccounts.lock(null));
    }

    @Test
    void lockRejectsBlankUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> lockedAccounts.lock("  "));
    }

    @Test
    void unlockingOneAccountDoesNotUnlockAnother () {
        lockedAccounts.lock(USER);
        lockedAccounts.lock(OTHER_USER);

        lockedAccounts.unlock(USER);

        assertTrue(lockedAccounts.isLocked(OTHER_USER));
    }

    @Test
    void rejectsEmptyUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> new LockAccountAction(lockedAccounts, ""));
    }
}
