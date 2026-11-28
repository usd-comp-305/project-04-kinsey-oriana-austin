package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;

public class ProfileStoreTest {

    private static final String ENTITY = "ip:10.0.0.5";
    private static final String OTHER_ENTITY = "ip:10.0.0.6";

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
}
