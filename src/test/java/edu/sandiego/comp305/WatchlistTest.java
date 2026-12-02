package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class WatchlistTest {
    private static final String IP = "10.0.0.5";

    private final Watchlist watchlist = new Watchlist();

    @Test
    void isEmptyWhenCreated () {
        assertFalse(watchlist.isWatched(IP));
    }
}
