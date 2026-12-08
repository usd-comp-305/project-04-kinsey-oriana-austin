package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import static org.mockito.Mockito.mock;

public class ResolvedStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new ResolvedState();

        assertEquals("Resolved", state.getName());
    }

    @Test
    void doesNotAllowResponse() {
        final IncidentState state = new ResolvedState();

        assertFalse(state.allowsResponse());
    }

    @Test
    void stayInResolvedState() {
        final IncidentState state = new ResolvedState();
        final Incident incident = mock(Incident.class);

        final IncidentState nextState = state.next(incident);

        assertSame(state, nextState);
    }

}
