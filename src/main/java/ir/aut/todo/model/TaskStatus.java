package ir.aut.todo.model;

/**
 * Whether a task still has to be done.
 */
public enum TaskStatus {
    OPEN("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    /** The word the user knows this status by. */
    public String label() {
        return label;
    }
}
