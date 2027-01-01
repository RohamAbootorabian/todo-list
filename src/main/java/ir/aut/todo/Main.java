package ir.aut.todo;

import ir.aut.todo.cli.AccountMenu;
import ir.aut.todo.cli.Console;
import ir.aut.todo.cli.ListMenu;
import ir.aut.todo.cli.TaskMenu;
import ir.aut.todo.cli.TodoCli;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.security.Pbkdf2PasswordHasher;
import ir.aut.todo.service.AccountService;
import ir.aut.todo.service.OverdueService;
import ir.aut.todo.service.PasswordHasher;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Builds the program and starts it. This is the only place that knows which implementation
 * stands behind each interface.
 */
public final class Main {

    private static final String DEMO_OPTION = "--demo";

    private Main() {
    }

    public static void main(String[] args) {
        // UTF-8 no matter what the terminal's default is, because names and titles may be Persian.
        PrintStream screen = new PrintStream(
                new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        boolean demo = List.of(args).contains(DEMO_OPTION);
        createCli(System.in, screen, Clock.systemDefaultZone(), demo).run();
    }

    /** Connects the parts, starting without any data. */
    static TodoCli createCli(InputStream input, PrintStream output, Clock clock) {
        return createCli(input, output, clock, false);
    }

    /** Connects the parts. The clock is a parameter so that a test can choose the date. */
    static TodoCli createCli(InputStream input, PrintStream output, Clock clock, boolean demo) {
        UserRepository users = new InMemoryUserRepository();
        InMemoryTaskRepository tasks = new InMemoryTaskRepository();
        TaskListRepository lists = new InMemoryTaskListRepository();
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        if (demo) {
            new DemoData(lists, tasks, LocalDate.now(clock)).store(users, hasher);
        }

        Session session = new Session();
        AccountService accountService = new AccountService(users, hasher, session);
        TaskListService listService = new TaskListService(lists, tasks, session);
        TaskService taskService = new TaskService(tasks, lists, session, clock);
        OverdueService overdueService = new OverdueService(lists, tasks, session, clock);

        Console console = new Console(input, output);
        return new TodoCli(accountService, List.of(
                new AccountMenu(accountService, console),
                new ListMenu(listService, console),
                new TaskMenu(listService, taskService, overdueService, console)), console);
    }
}
