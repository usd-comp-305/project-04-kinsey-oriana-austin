package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LockAccountActionTest {

    private static final String USER = "michelle";

    private static final String ID = "INC-001";

    private final LockedAccounts lockedAccounts = new LockedAccounts();

    private final LockAccountAction action =
            new LockAccountAction(lockedAccounts, USER);

    @Test
    void describeNamesTheLockedAccount() {
        assertEquals("Lock account michelle", action.describe());
    }

    @Test
    void executeLocksAccount() {
        action.execute(new Incident(ID,USER));

        assertTrue(lockedAccounts.isLocked(USER));
    }

    @Test
    void undoLockedAccount() {
        action.execute(new Incident(ID,USER));

        action.undo();

        assertFalse(lockedAccounts.isLocked(USER));
    }

    @Test
    void rejectsNullLockedAccounts() {
        assertThrows(NullPointerException.class,
                () -> new LockAccountAction(null, USER));
    }

    @Test
    void rejectsNullUsername() {
        assertThrows(NullPointerException.class,
                () -> new LockAccountAction(lockedAccounts,null));
    }

    @Test
    void rejectsBlankUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> new LockAccountAction(lockedAccounts, " "));
    }
}
