package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ProfileStoreTest {

    private static final String ENTITY = "ip:10.0.0.5";

    private static final String OTHER_ENTITY = "ip:10.0.0.6";

    private static final String USER_ENTITY = "user:10.0.0.5";

    private static final String IP = "10.0.0.5";

    private static final String USERNAME = "10.0.0.5";

    private static final int PORT = 44;

    @Test
    void createProfileForNewEntity() {
        final ProfileStore store = new ProfileStore();

        final EntityProfile profile = store.getProfile(ENTITY);

        assertNotNull(profile);
    }

    @Test
    void returnSameProfileForExistingEntity() {
        final ProfileStore store = new ProfileStore();

        final EntityProfile firstProfile = store.getProfile(ENTITY);
        final EntityProfile secondProfile = store.getProfile(ENTITY);

        assertSame(firstProfile, secondProfile);
    }

    @Test
    void returnDifferentProfilesForDifferentEntities() {
        final ProfileStore store = new ProfileStore();

        final EntityProfile firstProfile = store.getProfile(ENTITY);
        final EntityProfile secondProfile = store.getProfile(OTHER_ENTITY);

        assertNotSame(firstProfile, secondProfile);
    }

    @Test
    void createProfileWithNoRecordedActivity() {
        final ProfileStore store = new ProfileStore();

        final EntityProfile profile = store.getProfile(ENTITY);

        assertEquals(0, profile.getFailedLogins());
        assertTrue(profile.getPortsTouched().isEmpty());
        assertEquals(0, profile.getRiskScore());
    }

    @Test
    void preservePreviouslyRecordedActivity() {
        final ProfileStore store = new ProfileStore();

        final EntityProfile profile = store.getProfile(ENTITY);
        profile.recordFailedLogin();
        profile.recordFailedLogin();
        profile.recordPort(PORT);
        final int expectedRiskScore = profile.getRiskScore();
        final EntityProfile retrievedProfile = store.getProfile(ENTITY);

        assertEquals(2, retrievedProfile.getFailedLogins());
        assertEquals(Set.of(PORT), retrievedProfile.getPortsTouched());
        assertEquals(expectedRiskScore, retrievedProfile.getRiskScore());
    }

    @Test
    void recordingActivityDoesNotAffectOtherProfiles() {
        final ProfileStore store = new ProfileStore();

        final EntityProfile firstProfile = store.getProfile(ENTITY);
        final EntityProfile secondProfile = store.getProfile(OTHER_ENTITY);
        firstProfile.recordFailedLogin();
        firstProfile.recordPort(PORT);

        assertEquals(0, secondProfile.getFailedLogins());
        assertTrue(secondProfile.getPortsTouched().isEmpty());
        assertEquals(0, secondProfile.getRiskScore());
    }

    @Test
    void rejectNullEntity() {
        final ProfileStore store = new ProfileStore();

        assertThrows(NullPointerException.class, () ->
                store.getProfile(null));
    }

    @Test
    void rejectEmptyEntity() {
        final ProfileStore store = new ProfileStore();

        assertThrows(IllegalArgumentException.class, () ->
                store.getProfile(""));
    }

    @Test
    void differentStoresDoNotShareProfiles() {
        final ProfileStore firstStore = new ProfileStore();
        final ProfileStore secondStore = new ProfileStore();

        final EntityProfile firstProfile = firstStore.getProfile(ENTITY);
        final EntityProfile secondProfile = secondStore.getProfile(ENTITY);

        assertNotSame(firstProfile, secondProfile);
    }

    @Test
    void recordingIpActivityDoesNotAffectUsernameProfile() {
        final ProfileStore store = new ProfileStore();
        final EntityProfile ipProfile =
                store.getProfile(ProfileStore.createIpKey(IP));
        final EntityProfile userProfile =
                store.getProfile(ProfileStore.createUserKey(USERNAME));

        ipProfile.recordFailedLogin();
        ipProfile.recordPort(PORT);

        assertNotSame(ipProfile, userProfile);
        assertEquals(0, userProfile.getFailedLogins());
        assertTrue(userProfile.getPortsTouched().isEmpty());
        assertEquals(0, userProfile.getRiskScore());
    }

    @Test
    void rejectBlankEntity() {
        final ProfileStore store = new ProfileStore();

        assertThrows(IllegalArgumentException.class, () ->
                store.getProfile("  "));
    }

    @Test
    void createPrefixedEntity() {
        assertEquals(ENTITY, ProfileStore.createIpKey(IP));
    }

    @Test
    void createPrefixedUserKey() {
        assertEquals(USER_ENTITY, ProfileStore.createUserKey(USERNAME));
    }

    @Test
    void rejectNullIp() {
        assertThrows(NullPointerException.class, () ->
                ProfileStore.createIpKey(null));
    }

    @Test
    void rejectBlankIp() {
        assertThrows(IllegalArgumentException.class, () ->
                ProfileStore.createIpKey("  "));
    }

    @Test
    void rejectNullUsername() {
        assertThrows(NullPointerException.class, () ->
                ProfileStore.createUserKey(null));
    }

    @Test
    void rejectBlankUsername() {
        assertThrows(IllegalArgumentException.class, () ->
                ProfileStore.createUserKey("  "));
    }
}
