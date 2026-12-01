package edu.sandiego.comp305;

public class ResolvedState implements IncidentState {

    @Override
    public IncidentState next(final Incident incident) {
        return this;
    }

    @Override
    public boolean allowsResponse() {
        return false;
    }

    @Override
    public String getName() {
        return "Resolved";
    }
}
