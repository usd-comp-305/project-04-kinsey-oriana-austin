package edu.sandiego.comp305;

import java.util.Objects;

public final class BlockIPAction implements ResponseAction {

    private final BlockList blockList;

    private final String IP;

    public BlockIPAction(final BlockList blockList, final String IP) {
        this.blockList = Objects.requireNonNull(
                blockList, "block list is required");
        Objects.requireNonNull(IP, "IP is required");

        if (IP.isBlank()) {
            throw new IllegalArgumentException("IP cannot be blank");
        }

        this.IP = IP;
    }

    @Override
    public void execute(final Incident incident) {
        blockList.block(IP);
    }

    @Override
    public void undo() {
        blockList.unblock(IP);
    }

    @Override
    public String describe() {
        return "Block IP " + IP;
    }
}

