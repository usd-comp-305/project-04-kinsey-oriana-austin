package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
}
