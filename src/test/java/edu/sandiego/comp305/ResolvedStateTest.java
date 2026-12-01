package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ResolvedStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new ResolvedState();

        assertEquals("Resolved", state.getName());
    }

}
