package edu.sandiego.comp305;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class LockedAccountsTest {

    private static final String USER = "michelle";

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
}

