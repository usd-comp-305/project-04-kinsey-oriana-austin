package edu.sandiego.comp305;

import java.util.List;

public class Analyzer {

    private Analyzer() {
    }

    public static String analyze(final List<String> lines) {
        return "ALERTS\n  none\n"
                + "INCIDENTS\n  none\n"
                + "ACTIONS\n  none\n";
    }

    public static void main(final String[] args) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
