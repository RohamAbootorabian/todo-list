package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PasswordHashTest {

    private static final Password PASSWORD = new Password("correct horse");

    @Test
    @DisplayName("Story 1: the stored form does not contain the password")
    void hashHidesThePassword() {
        assertFalse(PasswordHash.of(PASSWORD).value().contains(PASSWORD.value()));
    }

    @Test
    @DisplayName("Story 1: the same password is stored differently for two users")
    void everyHashHasItsOwnSalt() {
        assertNotEquals(PasswordHash.of(PASSWORD), PasswordHash.of(PASSWORD));
    }

    @Test
    @DisplayName("Story 2: only the right password matches")
    void onlyTheRightPasswordMatches() {
        PasswordHash hash = PasswordHash.of(PASSWORD);
        assertTrue(hash.matches("correct horse"));
        assertFalse(hash.matches("correct horse "));
    }
}
