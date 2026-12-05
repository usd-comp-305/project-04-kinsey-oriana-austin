package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ResponseManagerTest {
    private static final String ID = "INC-001";

    private static final String IP = "10.0.0.5";

    private final BlockList blockList = new BlockList();

    private final Watchlist watchlist = new Watchlist();

    private final LockedAccounts lockedAccounts = new LockedAccounts();

    private final ResponseManager manager =
            new ResponseManager(blockList, lockedAccounts, watchlist);

    @Test
    void lowSeverityIncidentPutsEntityOnWatch() {
        manager.respondTo(investigatingIncident(IP));

        assertTrue(watchlist.isWatched(IP));
    }

    private Incident investigatingIncident(final String entity) {
        final Incident incident = new Incident(ID, entity);
        incident.advanceState();
        return incident;
    }

}
