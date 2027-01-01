package ir.aut.todo.model;

/**
 * The name of a task list, 1 to 40 characters once surrounding spaces are removed.
 *
 * @param value the trimmed name
 */
public record ListName(String value) {

    private static final int MAX_LENGTH = 40;

    public ListName {
        value = TrimmedText.of("The list name", value, MAX_LENGTH);
    }
}
