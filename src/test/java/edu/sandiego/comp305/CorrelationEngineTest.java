package edu.sandiego.comp305;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

public class CorrelationEngineTest {

    private static final int EXPECTED_INCIDENT_COUNT = 2;

    private static final int EXPECTED_NOTIFICATION_COUNT = 2;

    private static final int SINGLE_INCIDENT = 1;

    private static final String ENTITY = "10.0.0.5";

    private static final String OTHER_ENTITY = "10.0.0.6";

    private static final String RULE_NAME = "BruteForce";

    private static final String OTHER_RULE_NAME = "PortScan";

    private static final Instant TIME =
            Instant.parse("2026-12-01T10:15:30Z");

    @Test
    void startWithNoOpenIncidents() {
        final CorrelationEngine engine = new CorrelationEngine();

        assertTrue(engine.getOpenIncidents().isEmpty());
    }

    @Test
    void createIncidentForFirstAlert() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);

        assertEquals(SINGLE_INCIDENT, engine.getOpenIncidents().size());
        assertEquals(ENTITY,
                engine.getOpenIncidents().getFirst().getEntity());
    }

    @Test
    void storeAlertInCreatedIncident() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        assertEquals(List.of(alert), incident.getAlerts());
    }

    @Test
    void groupAlertsWithSameEntity() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.onAlert(firstAlert);
        engine.onAlert(secondAlert);

        assertEquals(SINGLE_INCIDENT, engine.getOpenIncidents().size());

        final Incident incident =
                engine.getOpenIncidents().getFirst();

        assertEquals(List.of(firstAlert, secondAlert),
                incident.getAlerts());
    }

    @Test
    void createSeparateIncidentsForDifferentEntities() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                RULE_NAME, Severity.HIGH, OTHER_ENTITY, TIME);

        engine.onAlert(firstAlert);
        engine.onAlert(secondAlert);

        assertEquals(EXPECTED_INCIDENT_COUNT,
                engine.getOpenIncidents().size());
    }

    @Test
    void assignUniqueIncidentIDs() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                RULE_NAME, Severity.HIGH, OTHER_ENTITY, TIME);

        engine.onAlert(firstAlert);
        engine.onAlert(secondAlert);
        final List<Incident> incidents = engine.getOpenIncidents();

        assertNotEquals(incidents.getFirst().getID(),
                incidents.getLast().getID());
    }

    @Test
    void assignFirstIncidentID() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);

        assertEquals("INC-001",
                engine.getOpenIncidents().getFirst().getID());
    }

    @Test
    void rejectNullAlert() {
        final CorrelationEngine engine = new CorrelationEngine();

        assertThrows(NullPointerException.class, () ->
                engine.onAlert(null));
    }

    @Test
    void doesNotStoreDuplicateAlerts() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);
        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        assertEquals(List.of(alert), incident.getAlerts());
    }

    @Test
    void increaseIncidentSeverity() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.onAlert(firstAlert);
        engine.onAlert(secondAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        assertEquals(Severity.HIGH, incident.getSeverity());
    }

    @Test
    void doesNotDecreaseIncidentSeverity() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.LOW, ENTITY, TIME);

        engine.onAlert(firstAlert);
        engine.onAlert(secondAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        assertEquals(Severity.HIGH, incident.getSeverity());
    }

    @Test
    void notifyListenerWhenIncidentIsCreated() {
        final CorrelationEngine engine = new CorrelationEngine();
        final IncidentListener listener = mock(IncidentListener.class);
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.addListener(listener);
        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        verify(listener).onIncidentUpdated(incident);
    }

    @Test
    void notifyListenerWhenIncidentIsUpdated() {
        final CorrelationEngine engine = new CorrelationEngine();
        final IncidentListener listener = mock(IncidentListener.class);
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.addListener(listener);
        engine.onAlert(firstAlert);
        engine.onAlert(secondAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        verify(listener, times(EXPECTED_NOTIFICATION_COUNT))
                .onIncidentUpdated(incident);
    }

    @Test
    void notifyMultipleListeners() {
        final CorrelationEngine engine = new CorrelationEngine();
        final IncidentListener firstListener = mock(IncidentListener.class);
        final IncidentListener secondListener = mock(IncidentListener.class);
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.addListener(firstListener);
        engine.addListener(secondListener);
        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        verify(firstListener).onIncidentUpdated(incident);
        verify(secondListener).onIncidentUpdated(incident);
    }

    @Test
    void rejectNullListener() {
        final CorrelationEngine engine = new CorrelationEngine();

        assertThrows(NullPointerException.class, () ->
                engine.addListener(null));
    }

    @Test
    void doesNotAddDuplicateListeners() {
        final CorrelationEngine engine = new CorrelationEngine();
        final IncidentListener listener = mock(IncidentListener.class);
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.addListener(listener);
        engine.addListener(listener);
        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        verify(listener).onIncidentUpdated(incident);
    }

    @Test
    void doesNotNotifyListenerForDuplicateAlert() {
        final CorrelationEngine engine = new CorrelationEngine();
        final IncidentListener listener = mock(IncidentListener.class);
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.addListener(listener);
        engine.onAlert(alert);
        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        verify(listener).onIncidentUpdated(incident);
    }

    @Test
    void advanceNewIncidentToInvestigating() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();

        assertInstanceOf(InvestigatingState.class,
                incident.getState());
    }

    @Test
    void includeContainedIncidents() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();

        assertEquals(List.of(incident), engine.getOpenIncidents());
    }

    @Test
    void excludeResolvedIncidents() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();
        incident.advanceState();

        assertTrue(engine.getOpenIncidents().isEmpty());
    }

    @Test
    void reopenResolvedIncident() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.onAlert(firstAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();
        incident.advanceState();
        engine.onAlert(secondAlert);

        assertEquals(SINGLE_INCIDENT, engine.getOpenIncidents().size());
        assertInstanceOf(InvestigatingState.class,
                incident.getState());
    }

    @Test
    void keepSameIncidentIDWhenReopening() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.onAlert(firstAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        final String originalID = incident.getID();
        incident.advanceState();
        incident.advanceState();
        engine.onAlert(secondAlert);

        assertEquals(originalID,
                engine.getOpenIncidents().getFirst().getID());
    }

    @Test
    void keepPreviousAlertsWhenReopening() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.onAlert(firstAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();
        incident.advanceState();
        engine.onAlert(secondAlert);

        assertEquals(List.of(firstAlert, secondAlert),
                engine.getOpenIncidents().getFirst().getAlerts());
    }

    @Test
    void keepSameSeverityWhenReopening() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.CRITICAL, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.LOW, ENTITY, TIME);

        engine.onAlert(firstAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();
        incident.advanceState();
        engine.onAlert(secondAlert);

        assertEquals(Severity.CRITICAL,
                engine.getOpenIncidents().getFirst().getSeverity());
    }

    @Test
    void notifyListenerWhenIncidentIsReopened() {
        final CorrelationEngine engine = new CorrelationEngine();
        final IncidentListener listener = mock(IncidentListener.class);
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.addListener(listener);
        engine.onAlert(firstAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();
        incident.advanceState();
        engine.onAlert(secondAlert);

        verify(listener, times(EXPECTED_NOTIFICATION_COUNT))
                .onIncidentUpdated(incident);
    }

    @Test
    void doesNotReopenIncidentForDuplicateAlert() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert alert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);

        engine.onAlert(alert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();
        incident.advanceState();
        engine.onAlert(alert);

        assertInstanceOf(ResolvedState.class,
                incident.getState());
        assertTrue(engine.getOpenIncidents().isEmpty());
    }

    @Test
    void returnedOpenIncidentsStayUnchanged() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                RULE_NAME, Severity.HIGH, OTHER_ENTITY, TIME);

        engine.onAlert(firstAlert);
        final List<Incident> originalIncidents =
                engine.getOpenIncidents();
        engine.onAlert(secondAlert);

        assertEquals(SINGLE_INCIDENT, originalIncidents.size());
        assertEquals(EXPECTED_INCIDENT_COUNT, engine.getOpenIncidents().size());
    }

    @Test
    void groupAlertsWithSameUsername() {
        final CorrelationEngine engine = new CorrelationEngine();
        final String username = "alice";
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, username, TIME);
        final Alert secondAlert = new Alert(
                RULE_NAME, Severity.HIGH, username, TIME);

        engine.onAlert(firstAlert);
        engine.onAlert(secondAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        assertEquals(List.of(firstAlert, secondAlert),
                incident.getAlerts());
    }

    @Test
    void keepContainedIncidentWhenAddingAlert() {
        final CorrelationEngine engine = new CorrelationEngine();
        final Alert firstAlert = new Alert(
                RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert = new Alert(
                OTHER_RULE_NAME, Severity.MEDIUM, ENTITY, TIME);

        engine.onAlert(firstAlert);
        final Incident incident =
                engine.getOpenIncidents().getFirst();
        incident.advanceState();
        engine.onAlert(secondAlert);

        assertInstanceOf(ContainedState.class,
                incident.getState());
    }
}
