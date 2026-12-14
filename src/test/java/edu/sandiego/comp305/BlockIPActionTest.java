package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlockIPActionTest {

    private static final String IP = "10.0.0.5";

    private static final String ID = "INC-001";

    private final BlockList blockList = new BlockList();

    private final BlockIPAction action = new BlockIPAction(blockList, IP);

    @Test
    void describeNamesTheBlockedIP() {
        assertEquals("Block IP 10.0.0.5", action.describe());
    }

    @Test
    void executeBlocksTheIP() {
        action.execute(new Incident(ID, IP));

        assertTrue(blockList.isBlocked(IP));
    }

    @Test
    void undoUnblocksTheIP() {
        action.execute(new Incident(ID, IP));

        action.undo();

        assertFalse(blockList.isBlocked(IP));
    }

    @Test
    void constructorRejectsNullBlockList() {
        assertThrows(NullPointerException.class,
                () -> new BlockIPAction(null, IP));
    }

    @Test
    void rejectsBlankIP() {
        assertThrows(IllegalArgumentException.class,
                () -> new BlockIPAction(blockList, "   "));
    }

    @Test
    void constructorRejectsNullIP() {
        assertThrows(NullPointerException.class,
                () -> new BlockIPAction(blockList, null));
    }
}
