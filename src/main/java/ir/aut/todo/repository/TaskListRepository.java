package ir.aut.todo.repository;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.UserId;
import java.util.List;
import java.util.Optional;

/**
 * Where task lists are kept.
 *
 * <p>Every search asks for the owner, so a list cannot be read without saying whose it is.
 * Arguments are never null. Every method throws {@link DataAccessException} when the
 * storage cannot be reached, and then changes nothing.
 */
public interface TaskListRepository {

    /**
     * Gives out an identity for a new list. The numbers of each owner start at 1.
     *
     * @param owner whose list it will be
     * @return an identity with a number greater than any returned before for this owner,
     *         also after lists are deleted
     * @throws DataAccessException if the storage cannot be reached
     */
    ListId nextId(UserId owner);

    /**
     * Stores a list, replacing the one with the same id if there is one. Keeping names
     * unique is up to the caller.
     *
     * @param list the list to store
     * @throws DataAccessException if the storage cannot be reached
     */
    void save(TaskList list);

    /**
     * Looks up a list of one owner.
     *
     * @param id the list to look for
     * @param owner whose list it has to be
     * @return the list, or an empty Optional when it does not exist or belongs to someone
     *         else; the two cases are deliberately not told apart; never null
     * @throws DataAccessException if the search could not be carried out
     */
    Optional<TaskList> findOwned(ListId id, UserId owner);

    /**
     * Collects all lists of one owner.
     *
     * @param owner whose lists to collect
     * @return the lists in ascending order of id, in an unmodifiable list that is empty
     *         when the owner has none; never null
     * @throws DataAccessException if the search could not be carried out
     */
    List<TaskList> findByOwner(UserId owner);

    /**
     * Removes a list. Removing one that is not stored does nothing. The caller makes sure
     * that the list has no tasks.
     *
     * @param id the list to remove
     * @throws DataAccessException if the storage cannot be reached
     */
    void delete(ListId id);
}
