package ir.aut.todo.model;

import java.util.Optional;

/**
 * The new values of an edit. What is empty stays as it was.
 *
 * @param title the new title, if it changes
 * @param priority the new priority, if it changes
 * @param deadline what happens to the deadline
 */
public record TaskEdit(Optional<TaskTitle> title, Optional<Priority> priority,
                       DeadlineChange deadline) {
}
