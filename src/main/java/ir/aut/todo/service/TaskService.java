package ir.aut.todo.service;

import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskEdit;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Adding, viewing, changing and deleting the tasks of the current user (stories 7 to 11).
 */
public final class TaskService {

    private final TaskRepository tasks;
    private final TaskListRepository lists;
    private final Session session;
    private final Clock clock;

    public TaskService(TaskRepository tasks, TaskListRepository lists, Session session,
                       Clock clock) {
        this.tasks = tasks;
        this.lists = lists;
        this.session = session;
        this.clock = clock;
    }

    public Task addTask(ListId listId, String title, Priority priority,
                        Optional<LocalDate> deadline) {
        TaskList list = ownedList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        Optional<Deadline> checked = deadline.map(date -> Deadline.notBefore(date, today()));
        Task task = Task.create(tasks.nextId(list.ownerId()), list.id(), taskTitle, priority, checked);
        tasks.save(task);
        return task;
    }

    public List<Task> viewTasks(ListId listId) {
        return tasks.findByList(ownedList(listId).id());
    }

    /**
     * Gives one of the current user's tasks.
     *
     * @param number the number of the task among the user's own
     * @throws NotFoundException if the user has no task with this number
     */
    public Task getTask(long number) {
        return ownedTask(new TaskId(session.requireUser(), number));
    }

    /** Applies all the changes, or none of them when one is refused. */
    public Task editTask(TaskId id, TaskEdit edit) {
        Task edited = ownedTask(id).edit(edit, today());
        tasks.save(edited);
        return edited;
    }

    public Task changeStatus(TaskId id, TaskStatus status) {
        Task changed = ownedTask(id).changeStatus(status);
        tasks.save(changed);
        return changed;
    }

    public void deleteTask(TaskId id) {
        tasks.delete(ownedTask(id).id());
    }

    private Task ownedTask(TaskId id) {
        session.requireUser();
        Task task = tasks.findById(id).orElseThrow(NotFoundException::new);
        ownedList(task.listId());
        return task;
    }

    private TaskList ownedList(ListId id) {
        return lists.findOwned(id, session.requireUser()).orElseThrow(NotFoundException::new);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
