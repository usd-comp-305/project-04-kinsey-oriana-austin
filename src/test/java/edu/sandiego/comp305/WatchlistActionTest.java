package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WatchlistActionTest {

    private static final String IP = "10.0.0.5";

    private static final String ID = "INC-001";

    private final Watchlist watchlist = new Watchlist();

    private final WatchlistAction action = new WatchlistAction(watchlist, IP);

    @Test
    void executeAddsTheIPToWatchList() {
        action.execute(new Incident(ID, IP));

        assertTrue(watchlist.isWatched(IP));
    }

    @Test
    void undoRemovesIPFromWatchlist() {
        action.execute(new Incident(ID, IP));

        action.undo();

        assertFalse(watchlist.isWatched(IP));
    }

    @Test
    void rejectsNullWatchlist() {
        assertThrows(NullPointerException.class,
                () -> new WatchlistAction(null, IP));
    }

    @Test
    void rejectsNullIP() {
        assertThrows(NullPointerException.class,
                () -> new WatchlistAction(watchlist, null));
    }

    @Test
    void rejectsBlankIP() {
        assertThrows(IllegalArgumentException.class,
                () -> new WatchlistAction(watchlist, "  "));
    }

    @Test
    void rejectsEmptyIP() {
        assertThrows(IllegalArgumentException.class,
                () -> new WatchlistAction(watchlist, ""));
    }

    @Test
    void describesIncludesEntity() {
        assertEquals("Watch " + IP, action.describe());
    }

    @Test
    void describeWorksForAUsername() {
        final WatchlistAction userAction =
                new WatchlistAction(watchlist, "michelle");

        assertEquals("Watch michelle", userAction.describe());
    }
}
