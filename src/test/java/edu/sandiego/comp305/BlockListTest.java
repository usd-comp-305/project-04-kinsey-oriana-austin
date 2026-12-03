package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BlockListTest {

    private static final String IP = "10.0.0.5";

    private final BlockList blockList = new BlockList();

    @Test
    void notBlockedByDefault() {
        assertFalse(blockList.isBlocked(IP));
    }

    @Test
    void blockedAfterBlocking() {
        blockList.block(IP);

        assertTrue(blockList.isBlocked(IP));
    }

    @Test
    void notBlockedAfterUnblocking() {
        blockList.block(IP);

        blockList.unblock(IP);

        assertFalse(blockList.isBlocked(IP));
    }

    @Test
    void blockingOneIpDoesNotBlockAnother() {
        blockList.block(IP);

        assertFalse(blockList.isBlocked("10.0.0.6"));
    }

    @Test
    void blockRejectsNullIp() {
        assertThrows(NullPointerException.class, () -> blockList.block(null));
    }

    @Test
    void blockRejectsBlankIp() {
        assertThrows(IllegalArgumentException.class,
                () -> blockList.block("  "));
    }


}
