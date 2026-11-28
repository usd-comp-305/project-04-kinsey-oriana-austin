package edu.sandiego.comp305;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ProfileStoreTest {

    private static final String ENTITY = "ip:10.0.0.5";

    @Test
    void createProfileForNewEntity() {
        final ProfileStore store = new ProfileStore();

        final EntityProfile profile = store.getProfile(ENTITY);

        assertNotNull(profile);
    }
}
