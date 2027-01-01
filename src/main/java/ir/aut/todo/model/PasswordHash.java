package ir.aut.todo.model;

/**
 * The stored, one-way form of a password. The model does not know how it was made.
 *
 * @param value the text produced by the password hasher
 */
public record PasswordHash(String value) {
}
