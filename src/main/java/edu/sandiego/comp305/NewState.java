package edu.sandiego.comp305;

public class NewState implements IncidentState {

    @Override
    public IncidentState next(final Incident incident) {
        return new InvestigatingState();
    }

    @Override
    public boolean allowsResponse() {
        return false;
    }

    @Override
    public String getName() {
        return "New";
    }
}
