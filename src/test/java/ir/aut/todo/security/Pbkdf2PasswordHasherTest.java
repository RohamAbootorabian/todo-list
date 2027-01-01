package ir.aut.todo.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class Pbkdf2PasswordHasherTest {

    private static final Password PASSWORD = new Password("correct horse");

    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();

    @Test
    @DisplayName("Story 1: the stored form does not contain the password")
    void hashHidesThePassword() {
        assertFalse(hasher.hash(PASSWORD).value().contains(PASSWORD.value()));
    }

    @Test
    @DisplayName("Story 1: the same password is stored differently for two users")
    void everyHashHasItsOwnSalt() {
        assertNotEquals(hasher.hash(PASSWORD), hasher.hash(PASSWORD));
    }

    @Test
    @DisplayName("Story 2: only the right password matches")
    void onlyTheRightPasswordMatches() {
        PasswordHash hash = hasher.hash(PASSWORD);
        assertTrue(hasher.matches("correct horse", hash));
        assertFalse(hasher.matches("correct horse ", hash));
    }
}
