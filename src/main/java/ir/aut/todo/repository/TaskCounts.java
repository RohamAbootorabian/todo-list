package ir.aut.todo.repository;

import ir.aut.todo.model.ListId;

/**
 * How many tasks a list has. This is all that managing lists needs to know about tasks, so
 * it is kept apart from {@link TaskRepository}, which can also change them.
 */
public interface TaskCounts {

    /**
     * Counts the tasks of a list, whatever their status.
     *
     * @param listId the list to look in, never null
     * @return the number of tasks, zero when the list has none or does not exist
     * @throws DataAccessException if the tasks could not be counted; zero is never used to
     *         report a failure
     */
    long countAll(ListId listId);

    /**
     * Counts the tasks of a list that still have to be done.
     *
     * @param listId the list to look in, never null
     * @return the number of open tasks, zero when there are none or the list does not exist
     * @throws DataAccessException if the tasks could not be counted; zero is never used to
     *         report a failure
     */
    long countOpen(ListId listId);
}
