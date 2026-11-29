package edu.sandiego.comp305;

import java.util.Objects;

public final class BlockIpAction implements ResponseAction {

    private final BlockList blockList;

    private final String ip;

    public BlockIpAction(final BlockList blockList, final String ip) {
        this.blockList = Objects.requireNonNull(
                blockList, "block list is required");
        this.ip = Objects.requireNonNull(ip, "ip is required");
    }

    @Override
    public void undo() {
        blockList.unblock(ip);
    }

    @Override
    public String describe() {
        return "Block IP " + ip;
    }

    @Override
    public void execute(final Incident incident) {
        blockList.block(ip);
    }
}

