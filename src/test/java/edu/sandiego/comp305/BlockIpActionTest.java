package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlockIpActionTest {

    private static final String IP = "10.0.0.5";

    private static final String ID = "INC-001";

    private final BlockList blockList = new BlockList();

    private final BlockIpAction action = new BlockIpAction(blockList, IP);

    @Test
    void describeNamesTheBlockedIp() {
        assertEquals("Block IP 10.0.0.5", action.describe());
    }

    @Test
    void executeBlocksTheIp() {
        action.execute(new Incident(ID, "ip:" + IP));

        assertTrue(blockList.isBlocked(IP));
    }

    @Test
    void undoUnblocksTheIp() {
        action.execute(new Incident(ID, "ip:" + IP));

        action.undo();

        assertFalse(blockList.isBlocked(IP));
    }

    @Test
    void constructorRejectsNullBlockList() {
        assertThrows(NullPointerException.class,
                () -> new BlockIpAction(null, IP));
    }

    @Test
    void constructorRejectsNullIp() {
        assertThrows(NullPointerException.class,
                () -> new BlockIpAction(blockList, null));
    }
}
