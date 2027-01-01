package ir.aut.todo.repository;

import ir.aut.todo.model.User;
import ir.aut.todo.model.UserId;
import ir.aut.todo.model.Username;
import java.util.Optional;

/**
 * Where user accounts are kept.
 *
 * <p>Arguments are never null. Every method throws {@link DataAccessException} when the
 * storage cannot be reached, and then changes nothing.
 */
public interface UserRepository {

    /**
     * Gives out an identity for a new account.
     *
     * @return an identity that no earlier call has returned
     * @throws DataAccessException if the storage cannot be reached
     */
    UserId nextId();

    /**
     * Stores an account, replacing the one with the same id if there is one. Keeping
     * usernames unique is up to the caller.
     *
     * @param user the account to store
     * @throws DataAccessException if the storage cannot be reached
     */
    void save(User user);

    /**
     * Looks up an account by its exact username.
     *
     * @param username the name to look for
     * @return the account, or an empty Optional when nobody has that name; never null
     * @throws DataAccessException if the search could not be carried out, which says
     *         nothing about whether the account exists
     */
    Optional<User> findByUsername(Username username);
}
