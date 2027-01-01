package ir.aut.todo.model;

/**
 * Someone with an account.
 */
public final class User {

    private final UserId id;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(UserId id, Username username, PasswordHash passwordHash) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public UserId id() {
        return id;
    }

    public Username username() {
        return username;
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }
}
