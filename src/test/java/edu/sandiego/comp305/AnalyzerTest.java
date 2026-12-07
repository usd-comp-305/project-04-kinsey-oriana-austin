package edu.sandiego.comp305;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalyzerTest {

    @Test
    void emptyLogReportsNothing() {
        final String expected = "ALERTS\n  none\n"
                + "INCIDENTS\n  none\n"
                + "ACTIONS\n  none\n";

        assertEquals(expected, Analyzer.analyze(List.of()));
    }

}
