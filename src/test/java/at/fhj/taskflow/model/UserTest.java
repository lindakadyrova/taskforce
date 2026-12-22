package at.fhj.taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void defaultConstructorCreatesUser() {
        User user = new User();

        assertEquals(0, user.getId());
        assertEquals(null, user.getUsername());
        assertEquals(null, user.getPasswordHash());
        assertFalse(user.isAdmin());
    }

    @Test
    void fullConstructorStoresAllValues() {
        User user = new User(1, "alice", "secretHash", true);

        assertEquals(1, user.getId());
        assertEquals("alice", user.getUsername());
        assertEquals("secretHash", user.getPasswordHash());
        assertTrue(user.isAdmin());
    }

    @Test
    void settersUpdateValues() {
        User user = new User();

        user.setId(10);
        user.setUsername("bob");
        user.setPasswordHash("hash123");
        user.setAdmin(true);

        assertEquals(10, user.getId());
        assertEquals("bob", user.getUsername());
        assertEquals("hash123", user.getPasswordHash());
        assertTrue(user.isAdmin());
    }
}
