package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import static org.mockito.Mockito.mock;

public class NewStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new NewState();

        assertEquals("New", state.getName());
    }

    @Test
    void doesNotAllowResponse() {
        final IncidentState state = new NewState();

        assertFalse(state.allowsResponse());
    }

    @Test
    void transitionToInvestigatingState() {
        final IncidentState state = new NewState();
        final Incident incident = mock(Incident.class);

        final IncidentState nextState = state.next(incident);

        assertInstanceOf(InvestigatingState.class, nextState);
    }
}
