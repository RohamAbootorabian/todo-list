package ir.aut.todo.repository.memory;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.UserId;
import ir.aut.todo.repository.TaskListRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps task lists for as long as the program runs.
 */
public final class InMemoryTaskListRepository implements TaskListRepository {

    private final Map<ListId, TaskList> lists = new HashMap<>();
    private final Map<UserId, Long> lastNumbers = new HashMap<>();

    @Override
    public ListId nextId(UserId owner) {
        return new ListId(owner, lastNumbers.merge(owner, 1L, Long::sum));
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.id(), list);
    }

    @Override
    public Optional<TaskList> findOwned(ListId id, UserId owner) {
        return Optional.ofNullable(lists.get(id)).filter(list -> list.isOwnedBy(owner));
    }

    @Override
    public List<TaskList> findByOwner(UserId owner) {
        return lists.values().stream()
                .filter(list -> list.isOwnedBy(owner))
                .sorted(Comparator.comparing(list -> list.id().number()))
                .toList();
    }

    @Override
    public void delete(ListId id) {
        lists.remove(id);
    }
}
