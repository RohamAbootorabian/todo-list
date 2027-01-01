package ir.aut.todo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TodoException;
import ir.aut.todo.model.User;
import ir.aut.todo.model.UserId;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.repository.TaskCounts;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A storage that cannot be reached must never look like one that holds nothing.
 */
class StorageFailureTest {

    private final Session session = new Session();

    @BeforeEach
    void logIn() {
        session.open(new User(new UserId(1), new Username("sara"), new PasswordHash("x")));
    }

    /** A repository whose every method fails the way its contract describes. */
    private static <T> T broken(Class<T> repository) {
        return repository.cast(Proxy.newProxyInstance(repository.getClassLoader(),
                new Class<?>[] {repository}, (proxy, method, arguments) -> {
                    throw new DataAccessException(new IOException("disk is gone"));
                }));
    }

    @Test
    @DisplayName("Story 2: a failed search is not reported as wrong credentials")
    void logInReportsTheFailure() {
        session.close();
        AccountService accounts = new AccountService(
                broken(UserRepository.class), new NoHasher(), session);
        assertThrows(DataAccessException.class, () -> accounts.logIn("sara", "password-1"));
        assertTrue(accounts.currentUsername().isEmpty());
    }

    @Test
    @DisplayName("Story 5: a failed search is not reported as having no lists")
    void viewListsReportsTheFailure() {
        TaskListService lists = new TaskListService(
                broken(TaskListRepository.class), broken(TaskCounts.class), session);
        assertThrows(DataAccessException.class, lists::viewLists);
    }

    @Test
    @DisplayName("Story 6: a list stays when its tasks cannot be counted")
    void deleteListNeedsACount() {
        TaskListRepository stored = new InMemoryTaskListRepository();
        TaskListService lists = new TaskListService(stored, broken(TaskCounts.class), session);
        TaskList home = lists.createList("home");

        assertThrows(DataAccessException.class, () -> lists.deleteList(home.id()));
        assertEquals(List.of(home), stored.findByOwner(new UserId(1)));
    }

    @Test
    @DisplayName("Stories 8 to 12: a failed search is not reported as not found")
    void tasksReportTheFailure() {
        TaskService tasks = new TaskService(broken(TaskRepository.class),
                broken(TaskListRepository.class), session, Clock.systemUTC());
        TodoException failure = assertThrows(DataAccessException.class,
                () -> tasks.getTask(new TaskId(1)));
        assertNotEquals(new NotFoundException().getMessage(), failure.getMessage());
        assertThrows(DataAccessException.class, () -> tasks.viewTasks(new ListId(1)));
    }

    /** Never reached, because the search for the account fails first. */
    private static final class NoHasher implements PasswordHasher {

        @Override
        public PasswordHash hash(Password password) {
            throw new AssertionError();
        }

        @Override
        public boolean matches(String typed, PasswordHash hash) {
            throw new AssertionError();
        }
    }
}
