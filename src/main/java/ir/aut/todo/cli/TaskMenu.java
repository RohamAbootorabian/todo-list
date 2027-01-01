package ir.aut.todo.cli;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskEdit;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.service.TaskService;
import java.util.List;
import java.util.Optional;

/**
 * Working with tasks of the opened list on the screen (stories 7 to 11).
 */
public final class TaskMenu implements MenuSection {

    private static final String YES = "1";

    private final TaskService tasks;
    private final OpenedList openedList;
    private final Console console;

    public TaskMenu(TaskService tasks, OpenedList openedList, Console console) {
        this.tasks = tasks;
        this.openedList = openedList;
        this.console = console;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem("View tasks", this::viewTasks),
                new MenuItem("Add task", this::addTask),
                new MenuItem("Edit task", this::editTask),
                new MenuItem("Change status", this::changeStatus),
                new MenuItem("Delete task", this::deleteTask),
                new MenuItem("Back to lists", openedList::close));
    }

    private void addTask() {
        String title = console.ask("Title");
        String priority = console.ask("Priority (1 low, 2 medium, 3 high)");
        String deadline = console.ask("Deadline as YYYY-MM-DD (blank: no deadline)");
        Task task = tasks.addTask(openedListId(), title, InputParser.priority(priority),
                InputParser.deadline(deadline));
        console.show("Task " + task.id().value() + " added.");
    }

    private void viewTasks() {
        List<Task> found = tasks.viewTasks(openedListId());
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

    /** This menu is only on the screen while a list is open. */
    private ListId openedListId() {
        return openedList.current().orElseThrow().id();
    }

    private TaskId askTaskId() {
        return InputParser.taskId(console.ask("Task id"));
    }
}
