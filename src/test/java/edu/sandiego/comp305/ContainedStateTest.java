package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;

public class ContainedStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new ContainedState();

        assertEquals("Contained", state.getName());
    }

    @Test
    void doesNotAllowResponse() {
        final IncidentState state = new ContainedState();

        assertFalse(state.allowsResponse());
    }

    @Test
    void transitionToResolvedState() {
        final IncidentState state = new ContainedState();
        final Incident incident = mock(Incident.class);

        final IncidentState nextState = state.next(incident);

        assertInstanceOf(ResolvedState.class, nextState);
    }
}
