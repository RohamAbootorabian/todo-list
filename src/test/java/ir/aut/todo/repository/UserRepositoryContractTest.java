package ir.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * What every {@link UserRepository} has to do. A new implementation extends this class.
 */
abstract class UserRepositoryContractTest {

    private final UserRepository users = createRepository();

    abstract UserRepository createRepository();

    @Test
    @DisplayName("Contract: ids do not repeat")
    void idsDoNotRepeat() {
        assertNotEquals(users.nextId(), users.nextId());
    }

    @Test
    @DisplayName("Contract: an unknown username gives an empty result")
    void unknownUsernameGivesEmpty() {
        assertEquals(Optional.empty(), users.findByUsername(new Username("nobody")));
    }

    @Test
    @DisplayName("Contract: a saved account is found by its username")
    void savedAccountIsFound() {
        User sara = new User(users.nextId(), new Username("sara"), new PasswordHash("x"));
        users.save(sara);
        assertSame(sara, users.findByUsername(new Username("sara")).orElseThrow());
    }
}
