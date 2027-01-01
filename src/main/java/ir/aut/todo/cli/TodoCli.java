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
            output.println("=== مدیریت کارهای روزانه ===");
            boolean running = true;
            while (running) {
                running = handleOneChoice();
            }
            output.println("خدانگهدار.");
        } catch (EndOfInput end) {
            output.println();
        }
    }

    private boolean handleOneChoice() {
        showMenu();
        String choice = toLatinDigits(ask("گزینه").strip());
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
                default -> output.println("خطا: گزینه نامعتبر است.");
            }
        } catch (TodoException refusal) {
            output.println("خطا: " + refusal.getMessage());
        }
        return true;
    }

    private void showMenu() {
        output.println();
        output.println("کاربر: "
                + service.currentUsername().map(name -> name.value()).orElse("مهمان"));
        output.println(" 1) ثبت‌نام          2) ورود              3) خروج از حساب");
        output.println(" 4) ایجاد فهرست      5) مشاهدهٔ فهرست‌ها    6) حذف فهرست");
        output.println(" 7) افزودن کار       8) کارهای یک فهرست   9) ویرایش کار");
        output.println("10) تغییر وضعیت کار  11) حذف کار          12) کارهای عقب‌افتاده");
        output.println(" 0) پایان برنامه");
    }

    // ---- account -------------------------------------------------------------------

    private void register() {
        String username = ask("نام کاربری");
        service.register(username, ask("رمز عبور (دست‌کم ۸ نویسه)"));
        output.println("حساب ساخته شد. اکنون وارد شوید.");
    }

    private void logIn() {
        String username = ask("نام کاربری");
        service.logIn(username, ask("رمز عبور"));
        output.println("وارد شدید.");
    }

    private void logOut() {
        service.logOut();
        output.println("از حساب خارج شدید.");
    }

    // ---- lists ---------------------------------------------------------------------

    private void createList() {
        requireLogin();
        TaskList list = service.createList(ask("نام فهرست"));
        output.println("فهرست با شناسهٔ " + list.id().value() + " ساخته شد.");
    }

    private void viewLists() {
        List<ListOverview> overviews = service.viewLists();
        if (overviews.isEmpty()) {
            output.println("هنوز فهرستی ندارید.");
        }
        for (ListOverview overview : overviews) {
            output.println("[" + overview.list().id().value() + "] "
                    + overview.list().name().value()
                    + " | کارهای باقی‌مانده: " + overview.openTasks());
        }
    }

    private void deleteList() {
        requireLogin();
        service.deleteList(askListId());
        output.println("فهرست حذف شد.");
    }

    // ---- tasks ---------------------------------------------------------------------

    private void addTask() {
        requireLogin();
        ListId listId = service.getList(askListId()).id();
        String title = ask("عنوان");
        String priority = ask("اولویت (1 کم، 2 متوسط، 3 زیاد)");
        String deadline = ask("مهلت به شکل YYYY-MM-DD (خالی: بدون مهلت)");
        Task task = service.addTask(listId, title, parsePriority(priority),
                deadline.isBlank() ? Optional.empty() : Optional.of(parseDate(deadline)));
        output.println("کار با شناسهٔ " + task.id().value() + " افزوده شد.");
    }

    private void viewTasks() {
        requireLogin();
        List<Task> tasks = service.viewTasks(askListId());
        if (tasks.isEmpty()) {
            output.println("این فهرست خالی است.");
        }
        for (Task task : tasks) {
            output.println(describe(task));
        }
    }

    private void editTask() {
        requireLogin();
        Task task = service.getTask(askTaskId());
        output.println(describe(task));
        String title = ask("عنوان تازه (خالی: بدون تغییر)");
        String priority = ask("اولویت تازه (1 کم، 2 متوسط، 3 زیاد؛ خالی: بدون تغییر)");
        String deadline = ask("مهلت تازه به شکل YYYY-MM-DD (خالی: بدون تغییر، -: حذف مهلت)");
        TaskEdit edit = new TaskEdit(
                title.isEmpty() ? Optional.empty() : Optional.of(new TaskTitle(title)),
                priority.isBlank() ? Optional.empty() : Optional.of(parsePriority(priority)),
                parseDeadlineChange(deadline));
        output.println("ویرایش شد: " + describe(service.editTask(task.id(), edit)));
    }

    private void changeStatus() {
        requireLogin();
        TaskId id = service.getTask(askTaskId()).id();
        String status = ask("وضعیت تازه (1 انجام‌شده، 2 انجام‌نشده)");
        service.changeStatus(id, parseStatus(status));
        output.println("وضعیت کار تغییر کرد.");
    }

    private void deleteTask() {
        requireLogin();
        Task task = service.getTask(askTaskId());
        output.println(describe(task));
        String answer = toLatinDigits(ask("این کار حذف شود؟ (1 بله، 2 خیر)").strip());
        if (answer.equals("1")) {
            service.deleteTask(task.id());
            output.println("کار حذف شد.");
        } else {
            output.println("حذف انجام نشد؛ کار در فهرست ماند.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> overdue = service.viewOverdueTasks();
        if (overdue.isEmpty()) {
            output.println("کار عقب‌افتاده‌ای ندارید.");
        }
        for (OverdueTask item : overdue) {
            output.println(describe(item.task()) + " | فهرست: " + item.listName().value());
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
                + " | اولویت: " + task.priority().label()
                + " | مهلت: " + task.deadline().map(d -> d.date().toString()).orElse("بدون مهلت")
                + " | وضعیت: " + task.status().label();
    }

    private ListId askListId() {
        return new ListId(parseId(ask("شناسهٔ فهرست")));
    }

    private TaskId askTaskId() {
        return new TaskId(parseId(ask("شناسهٔ کار")));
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
            default -> throw new RuleViolationException("اولویت باید کم، متوسط یا زیاد باشد.");
        };
    }

    private TaskStatus parseStatus(String typed) {
        return switch (toLatinDigits(typed.strip())) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.OPEN;
            default -> throw new RuleViolationException("وضعیت باید انجام‌شده یا انجام‌نشده باشد.");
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
            throw new RuleViolationException("تاریخ نامعتبر است؛ نمونهٔ درست: 2027-03-21");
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
