package ir.aut.todo.cli;

import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.Username;
import ir.aut.todo.service.AccountService;
import java.util.List;
import java.util.Optional;

/**
 * Decides which screen comes next: a guest sees the welcome screen, a user sees the lists,
 * and a user who has opened a list sees its tasks.
 */
public final class Navigation {

    private final AccountService accounts;
    private final OpenedList openedList;
    private final List<MenuSection> welcome;
    private final List<MenuSection> lists;
    private final List<MenuSection> tasks;

    public Navigation(AccountService accounts, OpenedList openedList, List<MenuSection> welcome,
                      List<MenuSection> lists, List<MenuSection> tasks) {
        this.accounts = accounts;
        this.openedList = openedList;
        this.welcome = List.copyOf(welcome);
        this.lists = List.copyOf(lists);
        this.tasks = List.copyOf(tasks);
    }

    Screen currentScreen() {
        Optional<Username> user = accounts.currentUsername();
        if (user.isEmpty()) {
            return new Screen("Welcome", welcome);
        }
        String suffix = " | User: " + user.get().value();
        Optional<TaskList> opened = openedList.current();
        if (opened.isEmpty()) {
            return new Screen("Your lists" + suffix, lists);
        }
        return new Screen("Tasks of list: " + opened.get().name().value() + suffix, tasks);
    }
}
