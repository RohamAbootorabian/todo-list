package ir.aut.todo.service;

import ir.aut.todo.model.Task;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Collecting tasks from all lists of the current user: the overdue ones (story 12) and all
 * that are not done yet.
 */
public final class TaskReportService {

    /** Oldest deadline first, tasks without one last; equal deadlines are in order of id. */
    private static final Comparator<ListedTask> BY_DEADLINE = Comparator
            .comparing((ListedTask item) -> item.task().deadline()
                    .map(deadline -> deadline.date()).orElse(LocalDate.MAX))
            .thenComparing(item -> item.task().id().number());

    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final Clock clock;

    public TaskReportService(TaskListRepository lists, TaskRepository tasks, Session session,
                             Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.clock = clock;
    }

    /** The overdue tasks, oldest deadline first; equal deadlines are in order of id. */
    public List<ListedTask> viewOverdueTasks() {
        LocalDate today = LocalDate.now(clock);
        return collect(task -> task.isOverdue(today));
    }

    /** All tasks that are not done, in the same order; those without a deadline come last. */
    public List<ListedTask> viewOpenTasks() {
        return collect(Task::isOpen);
    }

    private List<ListedTask> collect(Predicate<Task> wanted) {
        return lists.findByOwner(session.requireUser()).stream()
                .flatMap(list -> tasks.findByList(list.id()).stream()
                        .filter(wanted)
                        .map(task -> new ListedTask(task, list.name())))
                .sorted(BY_DEADLINE)
                .toList();
    }
}
