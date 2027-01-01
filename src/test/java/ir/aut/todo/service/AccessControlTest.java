package ir.aut.todo.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import ir.aut.todo.model.DeadlineChange;
import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.TaskEdit;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import java.time.Clock;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.function.Executable;

/**
 * Story 3: the services themselves turn a guest away, whatever the menu does.
 */
class AccessControlTest {

    private final InMemoryTaskRepository taskData = new InMemoryTaskRepository();
    private final InMemoryTaskListRepository listData = new InMemoryTaskListRepository();
    private final Session guest = new Session();
    private final Clock clock = Clock.systemUTC();
    private final TaskListService lists = new TaskListService(listData, taskData, guest);
    private final TaskService tasks = new TaskService(taskData, listData, guest, clock);
    private final OverdueService overdue = new OverdueService(listData, taskData, guest, clock);

    @TestFactory
    @DisplayName("Story 3: a guest cannot use stories 4 to 12")
    Stream<DynamicTest> guestIsTurnedAway() {
        ListId list = new ListId(1);
        TaskId task = new TaskId(1);
        TaskEdit edit = new TaskEdit(Optional.empty(), Optional.empty(), DeadlineChange.keep());
        return Stream.of(
                refused("4 create list", () -> lists.createList("home")),
                refused("5 view lists", lists::viewLists),
                refused("6 delete list", () -> lists.deleteList(list)),
                refused("7 add task",
                        () -> tasks.addTask(list, "bread", Priority.LOW, Optional.empty())),
                refused("8 view tasks", () -> tasks.viewTasks(list)),
                refused("9 edit task", () -> tasks.editTask(task, edit)),
                refused("10 change status", () -> tasks.changeStatus(task, TaskStatus.DONE)),
                refused("11 delete task", () -> tasks.deleteTask(task)),
                refused("12 view overdue tasks", overdue::viewOverdueTasks));
    }

    private static DynamicTest refused(String story, Executable operation) {
        return DynamicTest.dynamicTest("Story " + story,
                () -> assertThrows(NotLoggedInException.class, operation));
    }
}
