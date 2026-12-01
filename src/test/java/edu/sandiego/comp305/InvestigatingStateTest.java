package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
