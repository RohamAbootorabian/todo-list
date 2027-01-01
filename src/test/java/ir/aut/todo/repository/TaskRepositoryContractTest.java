package ir.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.model.UserId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * What every {@link TaskRepository} and the {@link TaskCounts} over the same data have to
 * do. A new implementation extends this class.
 */
abstract class TaskRepositoryContractTest {

    private static final UserId SARA = new UserId(1);
    private static final UserId ALI = new UserId(2);
    private static final ListId HOME = new ListId(SARA, 1);
    private static final ListId WORK = new ListId(SARA, 2);

    private final TaskRepository tasks = createRepository();
    private final TaskCounts counts = countsOver(tasks);

    abstract TaskRepository createRepository();

    abstract TaskCounts countsOver(TaskRepository repository);

    private Task save(ListId list, String title) {
        Task task = Task.create(tasks.nextId(list.owner()), list, new TaskTitle(title), Priority.LOW,
                Optional.empty());
        tasks.save(task);
        return task;
    }

    @Test
    @DisplayName("Contract: ids grow, also after a deletion")
    void idsGrow() {
        TaskId first = save(HOME, "bread").id();
        tasks.delete(first);
        assertTrue(tasks.nextId(SARA).number() > first.number());
    }

    @Test
    @DisplayName("Contract: the numbers of every owner start at 1 and go on across their lists")
    void everyOwnerStartsAtOne() {
        assertEquals(new TaskId(SARA, 1), save(HOME, "bread").id());
        assertEquals(new TaskId(SARA, 2), save(WORK, "report").id());
        Task ofAli = save(new ListId(ALI, 1), "bread");
        assertEquals(new TaskId(ALI, 1), ofAli.id());
        assertEquals(List.of(ofAli), tasks.findByList(new ListId(ALI, 1)));
    }

    @Test
    @DisplayName("Contract: a missing task gives an empty result")
    void missingTaskGivesEmpty() {
        assertEquals(Optional.empty(), tasks.findById(new TaskId(SARA, 99)));
    }

    @Test
    @DisplayName("Contract: saving under the same id replaces the task")
    void savingReplaces() {
        Task bread = save(HOME, "bread");
        Task done = bread.changeStatus(TaskStatus.DONE);
        tasks.save(done);
        assertEquals(List.of(done), tasks.findByList(HOME));
        assertEquals(Optional.of(done), tasks.findById(bread.id()));
    }

    @Test
    @DisplayName("Contract: the tasks of a list come in order of id and cannot be modified")
    void tasksOfAListAreOrdered() {
        Task bread = save(HOME, "bread");
        save(WORK, "report");
        Task milk = save(HOME, "a comes first by title");

        List<Task> found = tasks.findByList(HOME);

        assertEquals(List.of(bread, milk), found);
        assertThrows(UnsupportedOperationException.class, () -> found.remove(0));
    }

    @Test
    @DisplayName("Contract: a list without tasks gives an empty list and zero counts")
    void emptyListGivesEmptyResults() {
        assertEquals(List.of(), tasks.findByList(WORK));
        assertEquals(0, counts.countAll(WORK));
        assertEquals(0, counts.countOpen(WORK));
    }

    @Test
    @DisplayName("Contract: counts follow status changes and deletions")
    void countsFollowTheTasks() {
        Task bread = save(HOME, "bread");
        save(HOME, "milk");
        tasks.save(bread.changeStatus(TaskStatus.DONE));
        assertEquals(2, counts.countAll(HOME));
        assertEquals(1, counts.countOpen(HOME));

        tasks.delete(bread.id());
        tasks.delete(bread.id());
        assertEquals(1, counts.countAll(HOME));
    }
}
