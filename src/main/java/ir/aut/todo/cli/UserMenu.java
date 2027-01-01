package ir.aut.todo.cli;

import ir.aut.todo.service.AccountService;
import ir.aut.todo.service.ListedTask;
import ir.aut.todo.service.TaskReportService;
import java.util.List;

/**
 * What a logged-in user can choose on every screen: the views over all lists (story 12 and
 * the unfinished tasks) and logout (story 3).
 */
public final class UserMenu implements MenuSection {

    private final AccountService accounts;
    private final TaskReportService reports;
    private final OpenedList openedList;
    private final Console console;

    public UserMenu(AccountService accounts, TaskReportService reports, OpenedList openedList,
                    Console console) {
        this.accounts = accounts;
        this.reports = reports;
        this.openedList = openedList;
        this.console = console;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem("All unfinished tasks", this::viewOpenTasks),
                new MenuItem("Overdue tasks", this::viewOverdueTasks),
                new MenuItem("Log out", this::logOut));
    }

    private void viewOpenTasks() {
        show(reports.viewOpenTasks(), "You have no unfinished tasks.");
    }

    private void viewOverdueTasks() {
        show(reports.viewOverdueTasks(), "You have no overdue tasks.");
    }

    /** Also closes the opened list, so the next user does not start inside it. */
    private void logOut() {
        accounts.logOut();
        openedList.close();
        console.show("You are logged out.");
    }

    private void show(List<ListedTask> found, String messageWhenEmpty) {
        if (found.isEmpty()) {
            console.show(messageWhenEmpty);
        }
        for (ListedTask item : found) {
            console.show(TaskText.of(item.task()) + " | List: " + item.listName().value());
        }
    }
}
