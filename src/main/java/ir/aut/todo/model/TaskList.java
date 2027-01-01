package ir.aut.todo.model;

/**
 * A named list of tasks that belongs to one user.
 */
public final class TaskList {

    private final ListId id;
    private final UserId ownerId;
    private final ListName name;

    public TaskList(ListId id, UserId ownerId, ListName name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }

    public ListId id() {
        return id;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public ListName name() {
        return name;
    }

    public boolean isOwnedBy(UserId user) {
        return ownerId.equals(user);
    }
}
