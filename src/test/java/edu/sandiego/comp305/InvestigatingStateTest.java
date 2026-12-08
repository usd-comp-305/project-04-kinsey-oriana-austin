package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import static org.mockito.Mockito.mock;

public class InvestigatingStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new InvestigatingState();

        assertEquals("Investigating", state.getName());
    }

    @Test
    void allowsResponse() {
        final IncidentState state = new InvestigatingState();

        assertTrue(state.allowsResponse());
    }

    @Test
    void transitionToContainedState() {
        final IncidentState state = new InvestigatingState();
        final Incident incident = mock(Incident.class);

        final IncidentState nextState = state.next(incident);

        assertInstanceOf(ContainedState.class, nextState);
    }
}
