package edu.sandiego.comp305;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ResponseManagerTest {

    private static final String ID = "INC-001";

    private static final Instant TIME = Instant.parse("2026-12-01T10:00:00Z");

    private static final Instant AFTER_EXPIRY =
            TIME.plus(Duration.ofMinutes(31));

    private static final Instant BEFORE_EXPIRY =
            TIME.plus(Duration.ofMinutes(10));

    private static final String IP = "10.0.0.5";

    private static final String USER = "michelle";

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

    @Test
    void highSeverityIpIncidentBlocksTheIp() {
        manager.respondTo(investigatingIncident(IP, Severity.HIGH));

        assertTrue(blockList.isBlocked(IP));
    }

    private Incident investigatingIncident(final String entity) {
        final Incident incident = new Incident(ID, entity);
        incident.advanceState();
        return incident;
    }

    private Incident investigatingIncident(
            final String entity, final Severity severity) {
        final Incident incident = investigatingIncident(entity);
        incident.addAlert(new Alert("TestRule", severity, entity, TIME));
        return incident;
    }

    @Test
    void highSeverityUsernameIncidentLocksTheAccount() {
        manager.respondTo(investigatingIncident(USER, Severity.HIGH));

        assertTrue(lockedAccounts.isLocked(USER));
    }

    @Test
    void doesNotRespondWhenIncidentIsNotInvestigating() {
        final Incident incident = new Incident(ID, IP);
        incident.addAlert(new Alert("TestRule", Severity.HIGH, IP, TIME));

        manager.respondTo(incident);

        assertFalse(blockList.isBlocked(IP));
    }

    @Test
    void respondingMovesIncidentToContained() {
        final Incident incident = investigatingIncident(IP, Severity.HIGH);

        manager.respondTo(incident);

        assertInstanceOf(ContainedState.class, incident.getState());
    }

    @Test
    void incidentUpdateTriggersResponse() {
        manager.onIncidentUpdated(investigatingIncident(IP, Severity.HIGH));

        assertTrue(blockList.isBlocked(IP));
    }

    @Test
    void rejectsNullBlockList() {
        assertThrows(NullPointerException.class,
                () -> new ResponseManager(null, lockedAccounts, watchlist));
    }

    @Test
    void rejectsNullLockedAccounts() {
        assertThrows(NullPointerException.class,
                () -> new ResponseManager(blockList, null, watchlist));
    }

    @Test
    void rejectsNullWatchlist() {
        assertThrows(NullPointerException.class,
                () -> new ResponseManager(blockList, lockedAccounts, null));
    }

    @Test
    void rollbackUndoesExpiredResponse() {
        manager.respondTo(investigatingIncident(IP, Severity.HIGH));

        manager.rollbackExpired(AFTER_EXPIRY);

        assertFalse(blockList.isBlocked(IP));
    }

    @Test
    void rollbackMovesIncidentToResolved() {
        final Incident incident = investigatingIncident(IP, Severity.HIGH);

        manager.respondTo(incident);
        manager.rollbackExpired(AFTER_EXPIRY);

        assertInstanceOf(ResolvedState.class, incident.getState());
    }

    @Test
    void rollbackKeepsResponseThatHasNotExpired() {
        manager.respondTo(investigatingIncident(IP, Severity.HIGH));

        manager.rollbackExpired(BEFORE_EXPIRY);

        assertTrue(blockList.isBlocked(IP));
    }

    @Test
    void rollbackRejectsNullTime() {
        assertThrows(NullPointerException.class,
                () -> manager.rollbackExpired(null));
    }

    @Test
    void respondingRecordsTheActionTaken() {
        manager.respondTo(investigatingIncident(IP, Severity.HIGH));

        assertEquals(List.of("Block IP 10.0.0.5"), manager.getActionsTaken());
    }

    @Test
    void rollbackRecordsTheUndo() {
        manager.respondTo(investigatingIncident(IP, Severity.HIGH));

        manager.rollbackExpired(AFTER_EXPIRY);

        assertEquals(List.of("Block IP 10.0.0.5", "Undo Block IP 10.0.0.5"),
                manager.getActionsTaken());
    }

}
