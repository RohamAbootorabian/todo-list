package ir.aut.todo.cli;

import ir.aut.todo.model.TaskList;
import ir.aut.todo.service.ListOverview;
import ir.aut.todo.service.TaskListService;
import java.util.List;

/**
 * Creating, viewing and deleting lists on the screen (stories 4 to 6).
 */
public final class ListMenu implements MenuSection {

    private final TaskListService lists;
    private final Console console;

    public ListMenu(TaskListService lists, Console console) {
        this.lists = lists;
        this.console = console;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem(4, "Create list", true, this::createList),
                new MenuItem(5, "View lists", true, this::viewLists),
                new MenuItem(6, "Delete list", true, this::deleteList));
    }

    private void createList() {
        TaskList list = lists.createList(console.ask("List name"));
        console.show("List " + list.id().value() + " created.");
    }

    private void viewLists() {
        List<ListOverview> overviews = lists.viewLists();
        if (overviews.isEmpty()) {
            console.show("You have no lists yet.");
        }
        for (ListOverview overview : overviews) {
            console.show("[" + overview.list().id().value() + "] "
                    + overview.list().name().value()
                    + " | Remaining tasks: " + overview.openTasks());
        }
    }

    private void deleteList() {
        lists.deleteList(InputParser.listId(console.ask("List id")));
        console.show("List deleted.");
    }
}
