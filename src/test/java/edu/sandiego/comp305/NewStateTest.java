package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NewStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new NewState();

        assertEquals("New", state.getName());
    }
}
