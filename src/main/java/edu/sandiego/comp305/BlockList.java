package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

public class BlockList {

    private final Set<String> blockedIps = new HashSet<>();

    public boolean isBlocked(final String ip) {
        return blockedIps.contains(ip);
    }

    public void block(final String ip) {
        Objects.requireNonNull(ip, "ip is required");
        blockedIps.add(ip);
    }

    public void unblock(final String ip) {
        blockedIps.remove(ip);
    }



}
