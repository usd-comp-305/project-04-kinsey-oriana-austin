package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LockAccountActionTest {

    private static final String USER = "michelle";

    private final LockedAccounts lockedAccounts = new LockedAccounts();

    private final LockAccountAction action =
            new LockAccountAction(lockedAccounts, USER);

    @Test
    void describeNamesTheLockedAccount() {
        assertEquals("Lock account michelle", action.describe());
    }

    @Test
    void executeLocksAccount() {
        action.execute(new Incident());
        assertTrue(lockedAccounts.isLocked(USER));
    }
}
