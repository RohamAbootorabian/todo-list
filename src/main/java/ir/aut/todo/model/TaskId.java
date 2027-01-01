package ir.aut.todo.model;

/**
 * The identity of a task. Every user has their own numbers, starting at 1, so it takes the
 * owner and the number together to be unique.
 *
 * @param owner whose task it is
 * @param number the number shown to the user
 */
public record TaskId(UserId owner, long number) {
}
