package ir.aut.todo.model;

import java.time.LocalDate;
import java.util.Optional;

/**
 * One thing to do, kept in one list.
 *
 * <p>A task object never changes. {@link #edit} and {@link #changeStatus} return a new
 * object with the same identity, so a refused change cannot leave a stored task half
 * changed.
 */
public final class Task {

    private final TaskId id;
    private final ListId listId;
    private final TaskTitle title;
    private final Priority priority;
    private final Optional<Deadline> deadline;
    private final TaskStatus status;

    private Task(TaskId id, ListId listId, TaskTitle title, Priority priority,
                 Optional<Deadline> deadline, TaskStatus status) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
    }

    /** Creates a new task, which starts open. */
    public static Task create(TaskId id, ListId listId, TaskTitle title, Priority priority,
                              Optional<Deadline> deadline) {
        return new Task(id, listId, title, priority, deadline, TaskStatus.OPEN);
    }

    public TaskId id() {
        return id;
    }

    public ListId listId() {
        return listId;
    }

    public TaskTitle title() {
        return title;
    }

    public Priority priority() {
        return priority;
    }

    public Optional<Deadline> deadline() {
        return deadline;
    }

    public TaskStatus status() {
        return status;
    }

    public boolean isOpen() {
        return status == TaskStatus.OPEN;
    }

    /** An open task whose deadline was before today. A deadline of today is not overdue. */
    public boolean isOverdue(LocalDate today) {
        return isOpen() && deadline.isPresent() && deadline.get().isBefore(today);
    }

    /**
     * Applies all the changes of an edit, or none of them.
     *
     * @param edit the new values
     * @param today the current date, which a new deadline is checked against
     * @return the edited task
     * @throws RuleViolationException if the task is done or the new deadline is in the past
     */
    public Task edit(TaskEdit edit, LocalDate today) {
        if (!isOpen()) {
            throw new RuleViolationException("Only a task that is not done can be edited.");
        }
        return new Task(id, listId, edit.title().orElse(title), edit.priority().orElse(priority),
                edit.deadline().applyTo(deadline, today), status);
    }

    /**
     * Moves the task to the other status.
     *
     * @param newStatus the status to record
     * @return the task in its new status
     * @throws RuleViolationException if the task is already in that status
     */
    public Task changeStatus(TaskStatus newStatus) {
        if (newStatus == status) {
            throw new RuleViolationException("The task is already " + status.label() + ".");
        }
        return new Task(id, listId, title, priority, deadline, newStatus);
    }
}
