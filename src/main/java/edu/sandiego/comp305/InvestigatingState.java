package edu.sandiego.comp305;

public class InvestigatingState implements IncidentState {

    @Override
    public IncidentState next(final Incident incident) {
        throw new UnsupportedOperationException("Not implemented yet");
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
