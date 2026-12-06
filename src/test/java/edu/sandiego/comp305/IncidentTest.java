package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

public class IncidentTest {

    private static final String ID = "INC-001";

    private static final String ENTITY = "10.0.0.5";

    private static final String OTHER_ENTITY = "10.0.0.6";

    private static final String RULE_NAME = "BruteForce";

    private static final String OTHER_RULE_NAME = "PortScan";

    private static final Instant TIME =
            Instant.parse("2026-12-01T10:15:30Z");

    @Test
    void returnCorrectId() {
        final Incident incident = new Incident(ID, ENTITY);

        assertEquals(ID, incident.getID());
    }

    @Test
    void returnCorrectEntity() {
        final Incident incident = new Incident(ID, ENTITY);

        assertEquals(ENTITY, incident.getEntity());
    }

    @Test
    void startWithEmptyAlerts() {
        final Incident incident = new Incident(ID, ENTITY);

        assertTrue(incident.getAlerts().isEmpty());
    }

    @Test
    void startWithNewState() {
        final Incident incident = new Incident(ID, ENTITY);

        assertInstanceOf(NewState.class, incident.getState());
    }

    @Test
    void addAlertStoresTheAlert() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert alert =
                new Alert(RULE_NAME, Severity.LOW, ENTITY, TIME);

        incident.addAlert(alert);

        assertEquals(List.of(alert), incident.getAlerts());
    }

    @Test
    void addMultipleAlerts() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert firstAlert =
                new Alert(RULE_NAME, Severity.LOW, ENTITY, TIME);
        final Alert secondAlert =
                new Alert(OTHER_RULE_NAME, Severity.LOW, ENTITY, TIME);

        incident.addAlert(firstAlert);
        incident.addAlert(secondAlert);

        assertEquals(List.of(firstAlert, secondAlert),
                incident.getAlerts());
    }

    @Test
    void rejectNullId() {
        assertThrows(NullPointerException.class, () ->
                new Incident(null, ENTITY));
    }

    @Test
    void rejectBlankId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Incident("  ", ENTITY));
    }

    @Test
    void rejectNullEntity() {
        assertThrows(NullPointerException.class, () ->
                new Incident(ID, null));
    }

    @Test
    void rejectBlankEntity() {
        assertThrows(IllegalArgumentException.class, () ->
                new Incident(ID, "  "));
    }

    @Test
    void rejectEmptyId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Incident("", ENTITY));
    }

    @Test
    void rejectEmptyEntity() {
        assertThrows(IllegalArgumentException.class, () ->
                new Incident(ID, ""));
    }

    @Test
    void rejectNullAlert() {
        final Incident incident = new Incident(ID, ENTITY);

        assertThrows(NullPointerException.class, () ->
                incident.addAlert(null));
        assertTrue(incident.getAlerts().isEmpty());
    }

    @Test
    void preventAlertsFromBeingModifiedExternally() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert alert =
                new Alert(RULE_NAME, Severity.LOW, ENTITY, TIME);

        incident.addAlert(alert);

        assertThrows(UnsupportedOperationException.class, () ->
                incident.getAlerts().clear());
    }

    @Test
    void returnedAlertsStaysUnchanged() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert firstAlert =
                new Alert(RULE_NAME, Severity.LOW, ENTITY, TIME);
        final Alert secondAlert =
                new Alert(OTHER_RULE_NAME, Severity.HIGH, ENTITY, TIME);

        incident.addAlert(firstAlert);
        final List<Alert> previousAlerts = incident.getAlerts();
        incident.addAlert(secondAlert);

        assertEquals(List.of(firstAlert), previousAlerts);
        assertEquals(List.of(firstAlert, secondAlert),
                incident.getAlerts());
    }

    @Test
    void startWithLowSeverity() {
        final Incident incident = new Incident(ID, ENTITY);

        assertEquals(Severity.LOW, incident.getSeverity());
    }

    @Test
    void increaseSeverityWhenAddingHigherSeverityAlert() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert alert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY, TIME);

        incident.addAlert(alert);

        assertEquals(Severity.HIGH, incident.getSeverity());
    }

    @Test
    void doesNotDecreaseSeverity() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert firstAlert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert =
                new Alert(OTHER_RULE_NAME, Severity.LOW, ENTITY, TIME);

        incident.addAlert(firstAlert);
        incident.addAlert(secondAlert);

        assertEquals(Severity.HIGH, incident.getSeverity());
    }

    @Test
    void increaseSeverityToCritical() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert firstAlert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert =
                new Alert(OTHER_RULE_NAME, Severity.CRITICAL, ENTITY, TIME);

        incident.addAlert(firstAlert);
        incident.addAlert(secondAlert);

        assertEquals(Severity.CRITICAL, incident.getSeverity());
    }

    @Test
    void sameSeverityDoesNotChangeIncidentSeverity() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert firstAlert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert =
                new Alert(OTHER_RULE_NAME, Severity.HIGH, ENTITY, TIME);

        incident.addAlert(firstAlert);
        incident.addAlert(secondAlert);

        assertEquals(Severity.HIGH, incident.getSeverity());
    }

    @Test
    void rejectAlertWithDifferentEntity() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert alert =
                new Alert(RULE_NAME, Severity.HIGH, OTHER_ENTITY, TIME);

        assertThrows(IllegalArgumentException.class, () ->
                incident.addAlert(alert));
        assertTrue(incident.getAlerts().isEmpty());
        assertEquals(Severity.LOW, incident.getSeverity());
    }

    @Test
    void doesNotStoreDuplicateAlerts() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert alert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY, TIME);

        incident.addAlert(alert);
        incident.addAlert(alert);

        assertEquals(List.of(alert), incident.getAlerts());
    }

    @Test
    void storeSeparateAlertsFromSameRule() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert firstAlert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY, TIME);
        final Alert secondAlert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY,
                        TIME.plusSeconds(1));

        incident.addAlert(firstAlert);
        incident.addAlert(secondAlert);

        assertEquals(List.of(firstAlert, secondAlert),
                incident.getAlerts());
    }

    @Test
    void advanceToInvestigatingState() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.advanceState();

        assertInstanceOf(InvestigatingState.class,
                incident.getState());
    }

    @Test
    void advanceToContainedState() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.advanceState();
        incident.advanceState();

        assertInstanceOf(ContainedState.class,
                incident.getState());
    }

    @Test
    void advanceToResolvedState() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.advanceState();
        incident.advanceState();
        incident.advanceState();

        assertInstanceOf(ResolvedState.class,
                incident.getState());
    }

    @Test
    void stayInResolvedState() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.advanceState();
        incident.advanceState();
        incident.advanceState();
        final IncidentState resolvedState = incident.getState();
        incident.advanceState();

        assertSame(resolvedState, incident.getState());
    }

    @Test
    void advancingDoesNotChangeAlertsOrSeverity() {
        final Incident incident = new Incident(ID, ENTITY);
        final Alert alert =
                new Alert(RULE_NAME, Severity.HIGH, ENTITY, TIME);

        incident.addAlert(alert);
        incident.advanceState();

        assertEquals(List.of(alert), incident.getAlerts());
        assertEquals(Severity.HIGH, incident.getSeverity());
    }

    @Test
    void reopenResolvedIncident() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.advanceState();
        incident.advanceState();
        incident.advanceState();
        incident.reopenIncident();

        assertInstanceOf(InvestigatingState.class,
                incident.getState());
    }

    @Test
    void doesNotReopenNewIncident() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.reopenIncident();

        assertInstanceOf(NewState.class, incident.getState());
    }

    @Test
    void doesNotReopenInvestigatingIncident() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.advanceState();
        final IncidentState originalState = incident.getState();
        incident.reopenIncident();

        assertSame(originalState, incident.getState());
    }

    @Test
    void doesNotReopenContainedIncident() {
        final Incident incident = new Incident(ID, ENTITY);

        incident.advanceState();
        incident.advanceState();
        incident.reopenIncident();

        assertInstanceOf(ContainedState.class,
                incident.getState());
    }
}
