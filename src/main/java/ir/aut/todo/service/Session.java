package ir.aut.todo.service;

import ir.aut.todo.model.RuleViolationException;
import ir.aut.todo.model.User;
import ir.aut.todo.model.UserId;
import ir.aut.todo.model.Username;
import java.util.Optional;

/**
 * Who is using the program now. All services share one session, and each of them asks it
 * for the user before touching any list or task.
 */
public final class Session {

    private Optional<User> user = Optional.empty();

    void open(User loggedIn) {
        user = Optional.of(loggedIn);
    }

    void close() {
        user = Optional.empty();
    }

    Optional<Username> username() {
        return user.map(User::username);
    }

    /**
     * Gives the identity of the current user.
     *
     * @throws NotLoggedInException if the program is used by a guest
     */
    UserId requireUser() {
        return user.orElseThrow(NotLoggedInException::new).id();
    }

    /**
     * Makes sure nobody is logged in.
     *
     * @throws RuleViolationException if somebody is
     */
    void requireGuest() {
        if (user.isPresent()) {
            throw new RuleViolationException("Log out of the current account first.");
        }
    }
}
