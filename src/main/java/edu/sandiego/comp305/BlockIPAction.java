package edu.sandiego.comp305;

import java.util.Objects;

public final class BlockIPAction implements ResponseAction {

    private final BlockList blockList;

    private final String IP;

    public BlockIPAction(final BlockList blockList, final String IP) {
        this.blockList = Objects.requireNonNull(
                blockList, "block list is required");
        this.IP = Objects.requireNonNull(IP, "IP is required");
    }

    @Override
    public void undo() {
        blockList.unblock(IP);
    }

    @Override
    public String describe() {
        return "Block IP " + IP;
    }

    @Override
    public void execute(final Incident incident) {
        blockList.block(IP);
    }
}

