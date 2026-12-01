package edu.sandiego.comp305;

public class InvestigatingState implements IncidentState {

    @Override
    public IncidentState next(final Incident incident) {
        return new ContainedState();
    }

    @Override
    public boolean allowsResponse() {
        return true;
    }

    @Override
    public String getName() {
        return "Investigating";
    }
}
