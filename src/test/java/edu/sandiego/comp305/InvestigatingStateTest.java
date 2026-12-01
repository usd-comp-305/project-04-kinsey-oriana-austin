package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InvestigatingStateTest {

    @Test
    void returnCorrectName() {
        final IncidentState state = new InvestigatingState();

        assertEquals("Investigating", state.getName());
    }
}
