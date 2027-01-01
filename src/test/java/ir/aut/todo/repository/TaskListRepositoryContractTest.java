package ir.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.UserId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * What every {@link TaskListRepository} has to do. A new implementation extends this class.
 */
abstract class TaskListRepositoryContractTest {

    private static final UserId SARA = new UserId(1);
    private static final UserId ALI = new UserId(2);

    private final TaskListRepository lists = createRepository();

    abstract TaskListRepository createRepository();

    private TaskList save(UserId owner, String name) {
        TaskList list = new TaskList(lists.nextId(owner), new ListName(name));
        lists.save(list);
        return list;
    }

    @Test
    @DisplayName("Contract: ids grow, also after a deletion")
    void idsGrow() {
        ListId first = save(SARA, "home").id();
        lists.delete(first);
        assertTrue(lists.nextId(SARA).number() > first.number());
    }

    @Test
    @DisplayName("Contract: the numbers of every owner start at 1")
    void everyOwnerStartsAtOne() {
        assertEquals(new ListId(SARA, 1), save(SARA, "home").id());
        assertEquals(new ListId(SARA, 2), save(SARA, "work").id());
        assertEquals(new ListId(ALI, 1), save(ALI, "home").id());
    }

    @Test
    @DisplayName("Contract: someone else's list and a missing one both give an empty result")
    void onlyTheOwnerFindsAList() {
        TaskList home = save(SARA, "home");
        assertEquals(Optional.of(home), lists.findOwned(home.id(), SARA));
        assertEquals(Optional.empty(), lists.findOwned(home.id(), ALI));
        assertEquals(Optional.empty(), lists.findOwned(new ListId(SARA, 99), SARA));
    }

    @Test
    @DisplayName("Contract: the lists of an owner come in order of id and cannot be modified")
    void listsOfAnOwnerAreOrdered() {
        TaskList home = save(SARA, "home");
        save(ALI, "home");
        TaskList work = save(SARA, "a comes first by name");

        List<TaskList> found = lists.findByOwner(SARA);

        assertEquals(List.of(home, work), found);
        assertThrows(UnsupportedOperationException.class, () -> found.remove(0));
    }

    @Test
    @DisplayName("Contract: an owner without lists gives an empty list")
    void noListsGivesEmptyList() {
        assertEquals(List.of(), lists.findByOwner(ALI));
    }

    @Test
    @DisplayName("Contract: a deleted list is gone and deleting it again does nothing")
    void deletedListIsGone() {
        TaskList home = save(SARA, "home");
        lists.delete(home.id());
        lists.delete(home.id());
        assertEquals(List.of(), lists.findByOwner(SARA));
    }
}
