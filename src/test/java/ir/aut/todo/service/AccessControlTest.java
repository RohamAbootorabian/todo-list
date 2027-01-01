package ir.aut.todo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ir.aut.todo.model.DeadlineChange;
import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.RuleViolationException;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskEdit;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.UserId;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.security.Pbkdf2PasswordHasher;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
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
    private final TaskReportService reports =
            new TaskReportService(listData, taskData, guest, clock);

    @TestFactory
    @DisplayName("Story 3: a guest cannot use stories 4 to 12 or see unfinished tasks")
    Stream<DynamicTest> guestIsTurnedAway() {
        ListId list = new ListId(new UserId(1), 1);
        TaskId task = new TaskId(new UserId(1), 1);
        TaskEdit edit = new TaskEdit(Optional.empty(), Optional.empty(), DeadlineChange.keep());
        return Stream.of(
                refused("Story 4 create list", () -> lists.createList("home")),
                refused("Story 5 view lists", lists::viewLists),
                refused("Story 6 delete list", () -> lists.deleteList(1)),
                refused("Story 7 add task",
                        () -> tasks.addTask(list, "bread", Priority.LOW, Optional.empty())),
                refused("Story 8 view tasks", () -> tasks.viewTasks(list)),
                refused("Story 9 edit task", () -> tasks.editTask(task, edit)),
                refused("Story 10 change status", () -> tasks.changeStatus(task, TaskStatus.DONE)),
                refused("Story 11 delete task", () -> tasks.deleteTask(task)),
                refused("Story 12 view overdue tasks", reports::viewOverdueTasks),
                refused("view unfinished tasks", reports::viewOpenTasks));
    }

    @Test
    @DisplayName("Stories 7 to 11: the services refuse the id of someone else's list or task")
    void otherUsersAreKeptOut() {
        Session session = new Session();
        AccountService accounts = new AccountService(
                new InMemoryUserRepository(), new Pbkdf2PasswordHasher(), session);
        TaskListService userLists = new TaskListService(listData, taskData, session);
        TaskService userTasks = new TaskService(taskData, listData, session, clock);
        accounts.register("sara", "password-1");
        accounts.register("ali", "password-1");
        accounts.logIn("sara", "password-1");
        ListId list = userLists.createList("home").id();
        Task task = userTasks.addTask(list, "bread", Priority.LOW, Optional.empty());
        accounts.logOut();
        accounts.logIn("ali", "password-1");

        TaskEdit edit = new TaskEdit(Optional.empty(), Optional.empty(), DeadlineChange.keep());
        for (Executable attempt : List.<Executable>of(
                () -> userTasks.addTask(list, "milk", Priority.LOW, Optional.empty()),
                () -> userTasks.viewTasks(list),
                () -> userTasks.editTask(task.id(), edit),
                () -> userTasks.changeStatus(task.id(), TaskStatus.DONE),
                () -> userTasks.deleteTask(task.id()))) {
            assertThrows(NotFoundException.class, attempt);
        }
        assertEquals(List.of(task), taskData.findByList(list));
    }

    @Test
    @DisplayName("Stories 1 and 2: a logged-in user has to log out before registering or logging in")
    void userIsNotAGuest() {
        Session session = new Session();
        AccountService accounts = new AccountService(
                new InMemoryUserRepository(), new Pbkdf2PasswordHasher(), session);
        accounts.register("sara", "password-1");
        accounts.logIn("sara", "password-1");
        assertThrows(RuleViolationException.class, () -> accounts.register("ali", "password-1"));
        assertThrows(RuleViolationException.class, () -> accounts.logIn("sara", "password-1"));
    }

    private static DynamicTest refused(String story, Executable operation) {
        return DynamicTest.dynamicTest(story,
                () -> assertThrows(NotLoggedInException.class, operation));
    }
}
