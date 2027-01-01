package ir.aut.todo.model;

/**
 * The title of a task, 1 to 80 characters once surrounding spaces are removed.
 *
 * @param value the trimmed title
 */
public record TaskTitle(String value) {

    private static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = TrimmedText.of("The task title", value, MAX_LENGTH);
    }
}
