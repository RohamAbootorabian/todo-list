package ir.aut.todo.repository;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.UserId;
import java.util.List;
import java.util.Optional;

/**
 * Where tasks are kept.
 *
 * <p>The caller checks that the task or list belongs to the user who asks. Arguments
 * are never null. Every method throws {@link DataAccessException} when the storage cannot
 * be reached, and then changes nothing.
 */
public interface TaskRepository {

    /**
     * Gives out an identity for a new task. The numbers of each owner start at 1.
     *
     * @param owner whose task it will be
     * @return an identity with a number greater than any returned before for this owner,
     *         also after tasks are deleted
     * @throws DataAccessException if the storage cannot be reached
     */
    TaskId nextId(UserId owner);

    /**
     * Stores a task, replacing the one with the same id if there is one.
     *
     * @param task the task to store
     * @throws DataAccessException if the storage cannot be reached
     */
    void save(Task task);

    /**
     * Looks up a task.
     *
     * @param id the task to look for
     * @return the task, or an empty Optional when it does not exist; never null
     * @throws DataAccessException if the search could not be carried out
     */
    Optional<Task> findById(TaskId id);

    /**
     * Collects all tasks of one list, whatever their status.
     *
     * @param listId the list to look in
     * @return the tasks in ascending order of id, in an unmodifiable list that is empty
     *         when the list has no tasks or does not exist; never null
     * @throws DataAccessException if the search could not be carried out
     */
    List<Task> findByList(ListId listId);

    /**
     * Removes a task. Removing one that is not stored does nothing.
     *
     * @param id the task to remove
     * @throws DataAccessException if the storage cannot be reached
     */
    void delete(TaskId id);
}
