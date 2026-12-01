package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EntityProfileTest {

    private static final int PORT = 44;

    private static final int OTHER_PORT = 444;

    private static final int MAX_PORT = 65535;

    private static final int ABOVE_MAX_PORT = 65536;

    @Test
    void startWithZeroFailedLogins() {
        final EntityProfile profile = new EntityProfile();

        assertEquals(0, profile.getFailedLogins());
    }

    @Test
    void recordFailedLogin() {
        final EntityProfile profile = new EntityProfile();

        profile.recordFailedLogin();

        assertEquals(1, profile.getFailedLogins());
    }

    @Test
    void recordMultipleFailedLogins() {
        final EntityProfile profile = new EntityProfile();

        profile.recordFailedLogin();
        profile.recordFailedLogin();
        profile.recordFailedLogin();
        profile.recordFailedLogin();

        assertEquals(4, profile.getFailedLogins());
    }

    @Test
    void startWithEmptyPortsTouched() {
        final EntityProfile profile = new EntityProfile();

        assertTrue(profile.getPortsTouched().isEmpty());
    }

    @Test
    void recordPortStoresThePort() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(PORT);

        assertEquals(Set.of(PORT), profile.getPortsTouched());
    }

    @Test
    void recordMultipleDifferentPorts() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(PORT);
        profile.recordPort(OTHER_PORT);

        assertEquals(
                Set.of(PORT, OTHER_PORT),
                profile.getPortsTouched());
    }

    @Test
    void doesNotRecordDuplicatePorts() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(PORT);
        profile.recordPort(PORT);
        profile.recordPort(PORT);
        profile.recordPort(PORT);

        assertEquals(Set.of(PORT), profile.getPortsTouched());
    }

    @Test
    void rejectNegativePorts() {
        final EntityProfile profile = new EntityProfile();

        assertThrows(IllegalArgumentException.class, () ->
                profile.recordPort(-1));
    }

    @Test
    void rejectPortsAboveItsMaximum() {
        final EntityProfile profile = new EntityProfile();

        assertThrows(IllegalArgumentException.class, () ->
                profile.recordPort(ABOVE_MAX_PORT));
    }

    @Test
    void recordLowestPort() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(0);

        assertEquals(Set.of(0), profile.getPortsTouched());
    }

    @Test
    void recordHighestPort() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(MAX_PORT);

        assertEquals(Set.of(MAX_PORT), profile.getPortsTouched());
    }

    @Test
    void failedLoginIncreasesRiskScore() {
        final EntityProfile profile = new EntityProfile();

        profile.recordFailedLogin();

        assertEquals(2, profile.getRiskScore());
    }

    @Test
    void uniquePortIncreasesRiskScore() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(PORT);

        assertEquals(1, profile.getRiskScore());
    }

    @Test
    void calculateRiskScoreFromFailedLoginsAndUniquePorts() {
        final EntityProfile profile = new EntityProfile();

        profile.recordFailedLogin();
        profile.recordFailedLogin();
        profile.recordFailedLogin();
        profile.recordFailedLogin();
        profile.recordPort(PORT);
        profile.recordPort(OTHER_PORT);

        assertEquals(10, profile.getRiskScore());
    }

    @Test
    void duplicatePortDoesNotIncreaseRiskScore() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(PORT);
        profile.recordPort(PORT);
        profile.recordPort(PORT);

        assertEquals(1, profile.getRiskScore());
    }

    @Test
    void invalidPortDoesNotChangeProfile() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(PORT);

        assertThrows(IllegalArgumentException.class, () ->
                profile.recordPort(-1));
        assertEquals(Set.of(PORT), profile.getPortsTouched());
        assertEquals(1, profile.getRiskScore());
    }

    @Test
    void preventPortsFromBeingModifiedExternally() {
        final EntityProfile profile = new EntityProfile();

        profile.recordPort(PORT);

        assertThrows(UnsupportedOperationException.class, () ->
                profile.getPortsTouched().add(OTHER_PORT));
        assertEquals(Set.of(PORT), profile.getPortsTouched());
    }

    @Test
    void invalidPortMessageIncludesPort() {
        final EntityProfile profile = new EntityProfile();

        final IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () ->
                        profile.recordPort(-1));

        assertEquals("invalid port: -1", exception.getMessage());
    }

    @Test
    void startWithZeroRiskScore() {
        final EntityProfile profile = new EntityProfile();

        assertEquals(0, profile.getRiskScore());
    }

    @Test
    void returnedPortsRemainUnchanged() {
        final EntityProfile profile = new EntityProfile();
        profile.recordPort(PORT);
        final Set<Integer> snapshot = profile.getPortsTouched();

        profile.recordPort(OTHER_PORT);

        assertEquals(Set.of(PORT), snapshot);
        assertEquals(Set.of(PORT, OTHER_PORT),
                profile.getPortsTouched());
    }
}
