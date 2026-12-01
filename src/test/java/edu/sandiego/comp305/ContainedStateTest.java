package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ContainedStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new ContainedState();

        assertEquals("Contained", state.getName());
    }
}
