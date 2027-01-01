package ir.aut.todo.model;

/**
 * The name a user logs in with. Surrounding spaces are removed, so " sara " and "sara"
 * are the same name.
 *
 * @param value the trimmed name
 */
public record Username(String value) {

    public Username {
        value = value == null ? "" : value.strip();
        if (value.isEmpty()) {
            throw new RuleViolationException("A username is required.");
        }
    }
}
