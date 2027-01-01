package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValueObjectTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    @Test
    @DisplayName("Story 1: usernames that differ only in surrounding spaces are equal")
    void usernameIsTrimmed() {
        assertEquals(new Username("sara"), new Username("  sara "));
    }

    @Test
    @DisplayName("Story 1: a username cannot be blank")
    void usernameIsRequired() {
        assertThrows(RuleViolationException.class, () -> new Username(" "));
        assertThrows(RuleViolationException.class, () -> new Username(null));
    }

    @Test
    @DisplayName("Story 1: a password has at least 8 characters and never prints itself")
    void passwordRules() {
        assertThrows(RuleViolationException.class, () -> new Password("1234567"));
        assertFalse(new Password("12345678").toString().contains("12345678"));
    }

    @Test
    @DisplayName("Story 4: a list name has 1 to 40 characters")
    void listNameLength() {
        assertThrows(RuleViolationException.class, () -> new ListName("  "));
        assertDoesNotThrow(() -> new ListName(" " + "a".repeat(40) + " "));
        assertThrows(RuleViolationException.class, () -> new ListName("a".repeat(41)));
    }

    @Test
    @DisplayName("Story 7: a title has 1 to 80 characters, and an emoji counts as one")
    void taskTitleLength() {
        assertThrows(RuleViolationException.class, () -> new TaskTitle(""));
        assertDoesNotThrow(() -> new TaskTitle("🍞".repeat(80)));
        assertThrows(RuleViolationException.class, () -> new TaskTitle("a".repeat(81)));
    }

    @Test
    @DisplayName("Story 7: a deadline can be today but not yesterday")
    void deadlineIsNotInThePast() {
        assertEquals(TODAY, Deadline.notBefore(TODAY, TODAY).date());
        assertThrows(RuleViolationException.class,
                () -> Deadline.notBefore(TODAY.minusDays(1), TODAY));
        assertTrue(new Deadline(TODAY.minusDays(1)).isBefore(TODAY));
    }
}
