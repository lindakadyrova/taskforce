package at.fhj.taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void constructorSetsAllFields() {
        User user = new User(1, "mona", "hash123", true);

        assertEquals(1, user.getId());
        assertEquals("mona", user.getUsername());
        assertEquals("hash123", user.getPasswordHash());
        assertTrue(user.isAdmin());
    }

    @Test
    void newUserIsNoAdmin() {
        User user = new User();
        user.setUsername("linda");
        user.setPasswordHash("hash456");

        assertEquals("linda", user.getUsername());
        assertEquals("hash456", user.getPasswordHash());
        assertFalse(user.isAdmin());
    }
}
