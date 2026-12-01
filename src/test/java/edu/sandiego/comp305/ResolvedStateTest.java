package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

}
