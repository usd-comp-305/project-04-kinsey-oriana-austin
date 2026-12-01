package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

public class BlockList {

    private final Set<String> blockedIPs = new HashSet<>();

    public boolean isBlocked(final String IP) {
        return blockedIPs.contains(IP);
    }

    public void block(final String ip) {
        blockedIPs.add(validateIp(ip));
    }

    private static String validateIp(final String IP) {
        Objects.requireNonNull(IP, "IP is required");

        if (IP.isBlank()) {
            throw new IllegalArgumentException("IP cannot be blank");
        }

        return IP;
    }

    public void unblock(final String IP) {
        blockedIPs.remove(IP);
    }
}
