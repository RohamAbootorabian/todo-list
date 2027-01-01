package ir.aut.todo.cli;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskEdit;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.service.OverdueService;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;
import java.util.List;
import java.util.Optional;

/**
 * Working with tasks on the screen (stories 7 to 12).
 */
public final class TaskMenu implements MenuSection {

    private static final String YES = "1";

    private final TaskListService lists;
    private final TaskService tasks;
    private final OverdueService overdue;
    private final Console console;

    public TaskMenu(TaskListService lists, TaskService tasks, OverdueService overdue,
                    Console console) {
        this.lists = lists;
        this.tasks = tasks;
        this.overdue = overdue;
        this.console = console;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem(7, "افزودن کار", true, this::addTask),
                new MenuItem(8, "کارهای یک فهرست", true, this::viewTasks),
                new MenuItem(9, "ویرایش کار", true, this::editTask),
                new MenuItem(10, "تغییر وضعیت کار", true, this::changeStatus),
                new MenuItem(11, "حذف کار", true, this::deleteTask),
                new MenuItem(12, "کارهای عقب‌افتاده", true, this::viewOverdueTasks));
    }

    private void addTask() {
        ListId listId = lists.getList(askListId()).id();
        String title = console.ask("عنوان");
        String priority = console.ask("اولویت (1 کم، 2 متوسط، 3 زیاد)");
        String deadline = console.ask("مهلت به شکل YYYY-MM-DD (خالی: بدون مهلت)");
        Task task = tasks.addTask(listId, title, InputParser.priority(priority),
                InputParser.deadline(deadline));
        console.show("کار با شناسهٔ " + task.id().value() + " افزوده شد.");
    }

    private void viewTasks() {
        List<Task> found = tasks.viewTasks(askListId());
        if (found.isEmpty()) {
            console.show("این فهرست خالی است.");
        }
        for (Task task : found) {
            console.show(TaskText.of(task));
        }
    }

    private void editTask() {
        Task task = tasks.getTask(askTaskId());
        console.show(TaskText.of(task));
        String title = console.ask("عنوان تازه (خالی: بدون تغییر)");
        String priority = console.ask("اولویت تازه (1 کم، 2 متوسط، 3 زیاد؛ خالی: بدون تغییر)");
        String deadline = console.ask(
                "مهلت تازه به شکل YYYY-MM-DD (خالی: بدون تغییر، -: حذف مهلت)");
        TaskEdit edit = new TaskEdit(
                title.isEmpty() ? Optional.empty() : Optional.of(new TaskTitle(title)),
                priority.isBlank() ? Optional.empty()
                        : Optional.of(InputParser.priority(priority)),
                InputParser.deadlineChange(deadline));
        console.show("ویرایش شد: " + TaskText.of(tasks.editTask(task.id(), edit)));
    }

    private void changeStatus() {
        TaskId id = tasks.getTask(askTaskId()).id();
        String status = console.ask("وضعیت تازه (1 انجام‌شده، 2 انجام‌نشده)");
        tasks.changeStatus(id, InputParser.status(status));
        console.show("وضعیت کار تغییر کرد.");
    }

    private void deleteTask() {
        Task task = tasks.getTask(askTaskId());
        console.show(TaskText.of(task));
        String answer = InputParser.choice(console.ask("این کار حذف شود؟ (1 بله، 2 خیر)"));
        if (answer.equals(YES)) {
            tasks.deleteTask(task.id());
            console.show("کار حذف شد.");
        } else {
            console.show("حذف انجام نشد؛ کار در فهرست ماند.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> found = overdue.viewOverdueTasks();
        if (found.isEmpty()) {
            console.show("کار عقب‌افتاده‌ای ندارید.");
        }
        for (OverdueTask item : found) {
            console.show(TaskText.of(item.task()) + " | فهرست: " + item.listName().value());
        }
    }

    private ListId askListId() {
        return InputParser.listId(console.ask("شناسهٔ فهرست"));
    }

    private TaskId askTaskId() {
        return InputParser.taskId(console.ask("شناسهٔ کار"));
    }
}
