package edu.sandiego.comp305;

import java.util.HashSet;
import java.util.Set;

public class EntityProfile {

    private static final int MAX_PORT = 65535;

    private static final int FAILED_LOGIN_WEIGHT = 2;

    private static final int UNIQUE_PORT_WEIGHT = 1;

    private int failedLogins;

    private final Set<Integer> portsTouched = new HashSet<>();

    public void recordFailedLogin() {
        failedLogins++;
    }

    public void recordPort(final int port) {
        if (port < 0 || port > MAX_PORT) {
            throw new IllegalArgumentException("invalid port: " + port);
        }

        portsTouched.add(port);
    }

    public int getFailedLogins() {
        return failedLogins;
    }

    public Set<Integer> getPortsTouched() {
        return Set.copyOf(portsTouched);
    }

    public int getRiskScore() {
        return failedLogins * FAILED_LOGIN_WEIGHT
                + portsTouched.size() * UNIQUE_PORT_WEIGHT;
    }
}
