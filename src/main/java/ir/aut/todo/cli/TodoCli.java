package ir.aut.todo.cli;

import ir.aut.todo.model.DeadlineChange;
import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.RuleViolationException;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskEdit;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.model.TodoException;
import ir.aut.todo.service.ListOverview;
import ir.aut.todo.service.NotFoundException;
import ir.aut.todo.service.NotLoggedInException;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.TodoService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * The menu, the questions and the answers on the screen.
 *
 * <p>The number of each menu entry is the number of its user story.
 */
public class TodoCli {

    private final TodoService service;
    private final BufferedReader input;
    private final PrintStream output;

    public TodoCli(TodoService service, InputStream input, PrintStream output) {
        this.service = service;
        this.input = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        this.output = output;
    }

    /** Shows the menu and carries out choices until the user leaves or the input ends. */
    public void run() {
        try {
            output.println("=== To-Do List ===");
            boolean running = true;
            while (running) {
                running = handleOneChoice();
            }
            output.println("Goodbye.");
        } catch (EndOfInput end) {
            output.println();
        }
    }

    private boolean handleOneChoice() {
        showMenu();
        String choice = toLatinDigits(ask("Choice").strip());
        try {
            switch (choice) {
                case "1" -> register();
                case "2" -> logIn();
                case "3" -> logOut();
                case "4" -> createList();
                case "5" -> viewLists();
                case "6" -> deleteList();
                case "7" -> addTask();
                case "8" -> viewTasks();
                case "9" -> editTask();
                case "10" -> changeStatus();
                case "11" -> deleteTask();
                case "12" -> viewOverdueTasks();
                case "0" -> {
                    return false;
                }
                default -> output.println("Error: there is no such option.");
            }
        } catch (TodoException refusal) {
            output.println("Error: " + refusal.getMessage());
        }
        return true;
    }

    private void showMenu() {
        output.println();
        output.println("User: "
                + service.currentUsername().map(name -> name.value()).orElse("guest"));
        output.println("1) Register   2) Log in   3) Log out");
        output.println("4) Create list   5) View lists   6) Delete list");
        output.println("7) Add task   8) View tasks   9) Edit task   "
                + "10) Change status   11) Delete task   12) Overdue tasks");
        output.println("0) Exit");
    }

    // ---- account -------------------------------------------------------------------

    private void register() {
        String username = ask("Username");
        service.register(username, ask("Password (at least 8 characters)"));
        output.println("Account created. You can log in now.");
    }

    private void logIn() {
        String username = ask("Username");
        service.logIn(username, ask("Password"));
        output.println("You are logged in.");
    }

    private void logOut() {
        service.logOut();
        output.println("You are logged out.");
    }

    // ---- lists ---------------------------------------------------------------------

    private void createList() {
        requireLogin();
        TaskList list = service.createList(ask("List name"));
        output.println("List " + list.id().value() + " created.");
    }

    private void viewLists() {
        List<ListOverview> overviews = service.viewLists();
        if (overviews.isEmpty()) {
            output.println("You have no lists yet.");
        }
        for (ListOverview overview : overviews) {
            output.println("[" + overview.list().id().value() + "] "
                    + overview.list().name().value()
                    + " | Remaining tasks: " + overview.openTasks());
        }
    }

    private void deleteList() {
        requireLogin();
        service.deleteList(askListId());
        output.println("List deleted.");
    }

    // ---- tasks ---------------------------------------------------------------------

    private void addTask() {
        requireLogin();
        ListId listId = service.getList(askListId()).id();
        String title = ask("Title");
        String priority = ask("Priority (1 low, 2 medium, 3 high)");
        String deadline = ask("Deadline as YYYY-MM-DD (blank: no deadline)");
        Task task = service.addTask(listId, title, parsePriority(priority),
                deadline.isBlank() ? Optional.empty() : Optional.of(parseDate(deadline)));
        output.println("Task " + task.id().value() + " added.");
    }

    private void viewTasks() {
        requireLogin();
        List<Task> tasks = service.viewTasks(askListId());
        if (tasks.isEmpty()) {
            output.println("This list is empty.");
        }
        for (Task task : tasks) {
            output.println(describe(task));
        }
    }

    private void editTask() {
        requireLogin();
        Task task = service.getTask(askTaskId());
        output.println(describe(task));
        String title = ask("New title (blank: no change)");
        String priority = ask("New priority (1 low, 2 medium, 3 high; blank: no change)");
        String deadline = ask("New deadline as YYYY-MM-DD (blank: no change, -: remove it)");
        TaskEdit edit = new TaskEdit(
                title.isEmpty() ? Optional.empty() : Optional.of(new TaskTitle(title)),
                priority.isBlank() ? Optional.empty() : Optional.of(parsePriority(priority)),
                parseDeadlineChange(deadline));
        output.println("Saved: " + describe(service.editTask(task.id(), edit)));
    }

    private void changeStatus() {
        requireLogin();
        TaskId id = service.getTask(askTaskId()).id();
        String status = ask("New status (1 done, 2 not done)");
        service.changeStatus(id, parseStatus(status));
        output.println("Status changed.");
    }

    private void deleteTask() {
        requireLogin();
        Task task = service.getTask(askTaskId());
        output.println(describe(task));
        String answer = toLatinDigits(ask("Delete this task? (1 yes, 2 no)").strip());
        if (answer.equals("1")) {
            service.deleteTask(task.id());
            output.println("Task deleted.");
        } else {
            output.println("Not deleted; the task stays in the list.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> overdue = service.viewOverdueTasks();
        if (overdue.isEmpty()) {
            output.println("You have no overdue tasks.");
        }
        for (OverdueTask item : overdue) {
            output.println(describe(item.task()) + " | List: " + item.listName().value());
        }
    }

    // ---- reading and writing -------------------------------------------------------

    /** Stops a guest before the questions start. The service checks again on its own. */
    private void requireLogin() {
        if (service.currentUsername().isEmpty()) {
            throw new NotLoggedInException();
        }
    }

    private String describe(Task task) {
        return "[" + task.id().value() + "] " + task.title().value()
                + " | Priority: " + task.priority().label()
                + " | Deadline: " + task.deadline().map(d -> d.date().toString()).orElse("no deadline")
                + " | Status: " + task.status().label();
    }

    private ListId askListId() {
        return new ListId(parseId(ask("List id")));
    }

    private TaskId askTaskId() {
        return new TaskId(parseId(ask("Task id")));
    }

    private long parseId(String typed) {
        try {
            return Long.parseLong(toLatinDigits(typed.strip()));
        } catch (NumberFormatException notANumber) {
            throw new NotFoundException();
        }
    }

    private Priority parsePriority(String typed) {
        return switch (toLatinDigits(typed.strip())) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new RuleViolationException("The priority must be low, medium or high.");
        };
    }

    private TaskStatus parseStatus(String typed) {
        return switch (toLatinDigits(typed.strip())) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.OPEN;
            default -> throw new RuleViolationException("The status must be done or not done.");
        };
    }

    private DeadlineChange parseDeadlineChange(String typed) {
        if (typed.isBlank()) {
            return DeadlineChange.keep();
        }
        if (typed.strip().equals("-")) {
            return DeadlineChange.remove();
        }
        return DeadlineChange.replaceWith(parseDate(typed));
    }

    private LocalDate parseDate(String typed) {
        try {
            return LocalDate.parse(toLatinDigits(typed.strip()));
        } catch (DateTimeParseException invalid) {
            throw new RuleViolationException("Not a valid date; write it like 2027-03-21.");
        }
    }

    private String ask(String question) {
        output.print(question + ": ");
        output.flush();
        try {
            String line = input.readLine();
            if (line == null) {
                throw new EndOfInput();
            }
            return line;
        } catch (IOException cause) {
            throw new UncheckedIOException(cause);
        }
    }

    /** Lets numbers and dates be typed on a Persian keyboard. */
    private static String toLatinDigits(String text) {
        StringBuilder latin = new StringBuilder();
        for (char c : text.toCharArray()) {
            latin.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return latin.toString();
    }

    /** Signals that there is nothing left to read. */
    private static final class EndOfInput extends RuntimeException {
    }
}
