package ir.aut.todo.model;

/**
 * How important a task is.
 */
public enum Priority {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    /** The word the user knows this priority by. */
    public String label() {
        return label;
    }
}
