package ir.aut.todo.diagrams;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.User;
import ir.aut.todo.model.UserId;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.security.Pbkdf2PasswordHasher;
import ir.aut.todo.service.AccountService;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskReportService;
import ir.aut.todo.service.TaskService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Reaches the state of the object diagram by using the services, and compares the values.
 */
class ObjectDiagramTest {

    private static final Path DIAGRAM = Path.of("docs/diagrams/02-object-diagram.puml");

    private final InMemoryUserRepository users = new InMemoryUserRepository();
    private final InMemoryTaskListRepository listData = new InMemoryTaskListRepository();
    private final InMemoryTaskRepository taskData = new InMemoryTaskRepository();
    private final Session session = new Session();

    private static Clock on(String date) {
        return Clock.fixed(LocalDate.parse(date).atStartOfDay().toInstant(ZoneOffset.UTC),
                ZoneOffset.UTC);
    }

    @Test
    @DisplayName("The object diagram shows a state the program can reach")
    void valuesMatch() throws IOException {
        AccountService accounts = new AccountService(users, new Pbkdf2PasswordHasher(), session);
        TaskListService lists = new TaskListService(listData, taskData, session);
        TaskService tasks = new TaskService(taskData, listData, session, on("2027-01-10"));

        accounts.register("sara", "password-1");
        accounts.logIn("sara", "password-1");
        TaskList home = lists.createList("Home");
        TaskList university = lists.createList("University");
        Task bill = tasks.addTask(home.id(), "Pay the bill", Priority.HIGH,
                Optional.of(LocalDate.parse("2027-01-12")));
        Task homework = tasks.addTask(university.id(), "Design homework", Priority.MEDIUM,
                Optional.of(LocalDate.parse("2027-01-11")));
        homework = tasks.changeStatus(homework.id(), TaskStatus.DONE);
        Task bread = tasks.addTask(home.id(), "Buy bread", Priority.LOW, Optional.empty());
        User sara = users.findByUsername(new Username("sara")).orElseThrow();

        assertEquals(List.of(
                "id = " + text(sara.id()),
                "username = Username(\"" + sara.username().value() + "\")",
                "passwordHash = PasswordHash(\"…\")"), drawn("user1"));
        assertEquals(values(home), drawn("list1"));
        assertEquals(values(university), drawn("list2"));
        assertEquals(values(bill), drawn("task1"));
        assertEquals(values(homework), drawn("task2"));
        assertEquals(values(bread), drawn("task3"));

        TaskReportService overdue =
                new TaskReportService(listData, taskData, session, on("2027-01-13"));
        assertEquals(List.of(bill),
                overdue.viewOverdueTasks().stream().map(item -> item.task()).toList());
    }

    private static String text(UserId id) {
        return "UserId(" + id.value() + ")";
    }

    private static String text(ListId id) {
        return "ListId(" + text(id.owner()) + ", " + id.number() + ")";
    }

    private static List<String> values(TaskList list) {
        return List.of("id = " + text(list.id()),
                "name = ListName(\"" + list.name().value() + "\")");
    }

    private static List<String> values(Task task) {
        return List.of("id = TaskId(" + text(task.id().owner()) + ", " + task.id().number() + ")",
                "listId = " + text(task.listId()),
                "title = TaskTitle(\"" + task.title().value() + "\")",
                "priority = " + task.priority(),
                "deadline = " + task.deadline().map(d -> "Deadline(" + d.date() + ")")
                        .orElse("empty"),
                "status = " + task.status());
    }

    private static List<String> drawn(String object) throws IOException {
        Matcher block = Pattern.compile(" as " + object + " \\{\\n(.*?)\\n\\}", Pattern.DOTALL)
                .matcher(Files.readString(DIAGRAM));
        if (!block.find()) {
            throw new AssertionError("Not in the diagram: " + object);
        }
        return block.group(1).lines().map(String::strip).toList();
    }
}
