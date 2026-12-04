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
        watchlist.watch(IP);
    }

    @Override
    public void undo() {
        watchlist.unwatch(IP);
    }

    @Override
    public String describe() {
        return "Watch IP " + IP;
    }
}
