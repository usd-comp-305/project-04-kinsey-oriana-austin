package edu.sandiego.comp305;

public class ContainedState implements IncidentState {

    @Override
    public IncidentState next(final Incident incident) {
        return new ResolvedState();
    }

    @Override
    public boolean allowsResponse() {
        return false;
    }

    @Override
    public String getName() {
        return "Contained";
    }
}
