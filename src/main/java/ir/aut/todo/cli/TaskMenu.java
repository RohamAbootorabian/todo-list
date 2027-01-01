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
                new MenuItem(7, "Add task", true, this::addTask),
                new MenuItem(8, "View tasks", true, this::viewTasks),
                new MenuItem(9, "Edit task", true, this::editTask),
                new MenuItem(10, "Change status", true, this::changeStatus),
                new MenuItem(11, "Delete task", true, this::deleteTask),
                new MenuItem(12, "Overdue tasks", true, this::viewOverdueTasks));
    }

    private void addTask() {
        ListId listId = lists.getList(askListId()).id();
        String title = console.ask("Title");
        String priority = console.ask("Priority (1 low, 2 medium, 3 high)");
        String deadline = console.ask("Deadline as YYYY-MM-DD (blank: no deadline)");
        Task task = tasks.addTask(listId, title, InputParser.priority(priority),
                InputParser.deadline(deadline));
        console.show("Task " + task.id().value() + " added.");
    }

    private void viewTasks() {
        List<Task> found = tasks.viewTasks(askListId());
        if (found.isEmpty()) {
            console.show("This list is empty.");
        }
        for (Task task : found) {
            console.show(TaskText.of(task));
        }
    }

    private void editTask() {
        Task task = tasks.getTask(askTaskId());
        console.show(TaskText.of(task));
        String title = console.ask("New title (blank: no change)");
        String priority = console.ask("New priority (1 low, 2 medium, 3 high; blank: no change)");
        String deadline = console.ask(
                "New deadline as YYYY-MM-DD (blank: no change, -: remove it)");
        TaskEdit edit = new TaskEdit(
                title.isEmpty() ? Optional.empty() : Optional.of(new TaskTitle(title)),
                priority.isBlank() ? Optional.empty()
                        : Optional.of(InputParser.priority(priority)),
                InputParser.deadlineChange(deadline));
        console.show("Saved: " + TaskText.of(tasks.editTask(task.id(), edit)));
    }

    private void changeStatus() {
        TaskId id = tasks.getTask(askTaskId()).id();
        String status = console.ask("New status (1 done, 2 not done)");
        tasks.changeStatus(id, InputParser.status(status));
        console.show("Status changed.");
    }

    private void deleteTask() {
        Task task = tasks.getTask(askTaskId());
        console.show(TaskText.of(task));
        String answer = InputParser.choice(console.ask("Delete this task? (1 yes, 2 no)"));
        if (answer.equals(YES)) {
            tasks.deleteTask(task.id());
            console.show("Task deleted.");
        } else {
            console.show("Not deleted; the task stays in the list.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> found = overdue.viewOverdueTasks();
        if (found.isEmpty()) {
            console.show("You have no overdue tasks.");
        }
        for (OverdueTask item : found) {
            console.show(TaskText.of(item.task()) + " | List: " + item.listName().value());
        }
    }

    private ListId askListId() {
        return InputParser.listId(console.ask("List id"));
    }

    private TaskId askTaskId() {
        return InputParser.taskId(console.ask("Task id"));
    }
}
