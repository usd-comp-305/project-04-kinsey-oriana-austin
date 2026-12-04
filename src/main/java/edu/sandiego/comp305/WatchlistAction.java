package edu.sandiego.comp305;



public class WatchlistAction implements ResponseAction {

    private final Watchlist watchlist;

    private final String IP;

    public WatchlistAction(final Watchlist watchlist, final String IP) {
        this.watchlist = watchlist;
        this.IP = IP;
    }
    @Override
    public void execute(final Incident incident) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public String describe() {
        return "Watch IP " + IP;
    }
}
