package ir.aut.todo.repository.memory;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.UserId;
import ir.aut.todo.repository.TaskCounts;
import ir.aut.todo.repository.TaskRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps tasks for as long as the program runs, and counts them.
 */
public final class InMemoryTaskRepository implements TaskRepository, TaskCounts {

    private final Map<TaskId, Task> tasks = new HashMap<>();
    private final Map<UserId, Long> lastNumbers = new HashMap<>();

    @Override
    public TaskId nextId(UserId owner) {
        return new TaskId(owner, lastNumbers.merge(owner, 1L, Long::sum));
    }

    @Override
    public void save(Task task) {
        tasks.put(task.id(), task);
    }

    @Override
    public Optional<Task> findById(TaskId id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByList(ListId listId) {
        return tasks.values().stream()
                .filter(task -> task.listId().equals(listId))
                .sorted(Comparator.comparing(task -> task.id().number()))
                .toList();
    }

    @Override
    public void delete(TaskId id) {
        tasks.remove(id);
    }

    @Override
    public long countAll(ListId listId) {
        return findByList(listId).size();
    }

    @Override
    public long countOpen(ListId listId) {
        return findByList(listId).stream().filter(Task::isOpen).count();
    }
}
