package edu.sandiego.comp305;

public class PasswordSprayRule extends WindowedRule {

    public PasswordSprayRule(final int windowSeconds, final int threshold) {
        super(windowSeconds, threshold);
    }

    @Override
    public String getName() {
        return "PasswordSpray";
    }

    @Override
    protected boolean countsTowardsWindowEntry(
            final LogEntry entry,
            final ProfileStore profiles) {
        return true;
    }

    @Override
    protected Alert buildAlert(final LogEntry entry) {
        return new Alert(
                getName(),
                Severity.HIGH,
                entry.getSourceIP(),
        entry.getTimestamp());
    }
}
