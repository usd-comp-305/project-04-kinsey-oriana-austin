package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WatchlistTest {

    private static final String IP = "10.0.0.5";

    private static final String OTHER_IP = "10.0.0.6";

    private final Watchlist watchlist = new Watchlist();

    @Test
    void isEmptyWhenCreated() {
        assertFalse(watchlist.isWatched(IP));
    }

    @Test
    void watchAddsIpToWatchlist() {
        watchlist.watch(IP);

        assertTrue(watchlist.isWatched(IP));
    }

    @Test
    void unwatchRemovesIpFromWatchlist() {
        watchlist.watch(IP);

        watchlist.unwatch(IP);

        assertFalse(watchlist.isWatched(IP));
    }

    @Test
    void watchingOneIPDoesNotWatchAnother() {
        watchlist.watch(IP);

        assertFalse(watchlist.isWatched(OTHER_IP));
    }

    @Test
    void unwatchingOneIPDoesNotUnwatchAnother() {
        watchlist.watch(IP);
        watchlist.watch(OTHER_IP);

        watchlist.unwatch(IP);

        assertTrue(watchlist.isWatched(OTHER_IP));
    }

    @Test
    void watchRejectsANullIp() {
        assertThrows(NullPointerException.class,
                () -> watchlist.watch(null));
    }

    @Test
    void watchRejectsBlankIp() {
        assertThrows(IllegalArgumentException.class,
                () -> watchlist.watch("  "));
    }

    @Test
    void watchRejectsAnEmptyIp() {
        assertThrows(IllegalArgumentException.class,
                () -> watchlist.watch(""));
    }
}
