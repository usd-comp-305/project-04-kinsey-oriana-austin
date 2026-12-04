package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WatchlistActionTest {
    private static final String IP = "10.0.0.5";

    private final Watchlist watchlist = new Watchlist();

    private final WatchlistAction action = new WatchlistAction(watchlist, IP);

    @Test
    void describeIncludesTheIp() {
        assertEquals("Watch IP " + IP, action.describe());
    }

}
