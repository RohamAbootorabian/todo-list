package ir.aut.todo.service;

import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Finding the overdue tasks in all lists of the current user (story 12).
 */
public final class OverdueService {

    private static final Comparator<OverdueTask> OLDEST_DEADLINE_FIRST = Comparator
            .comparing((OverdueTask item) -> item.task().deadline().orElseThrow().date())
            .thenComparing(item -> item.task().id().value());

    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final Clock clock;

    public OverdueService(TaskListRepository lists, TaskRepository tasks, Session session,
                          Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.clock = clock;
    }

    /** The overdue tasks, oldest deadline first; equal deadlines are in order of id. */
    public List<OverdueTask> viewOverdueTasks() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(session.requireUser()).stream()
                .flatMap(list -> overdueIn(list, today))
                .sorted(OLDEST_DEADLINE_FIRST)
                .toList();
    }

    private Stream<OverdueTask> overdueIn(TaskList list, LocalDate today) {
        return tasks.findByList(list.id()).stream()
                .filter(task -> task.isOverdue(today))
                .map(task -> new OverdueTask(task, list.name()));
    }
}
