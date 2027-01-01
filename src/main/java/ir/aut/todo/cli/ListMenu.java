package ir.aut.todo.cli;

import ir.aut.todo.model.TaskList;
import ir.aut.todo.service.ListOverview;
import ir.aut.todo.service.TaskListService;
import java.util.List;

/**
 * Viewing, creating and deleting lists on the screen (stories 4 to 6), and opening one to
 * work with its tasks.
 */
public final class ListMenu implements MenuSection {

    private final TaskListService lists;
    private final OpenedList openedList;
    private final Console console;

    public ListMenu(TaskListService lists, OpenedList openedList, Console console) {
        this.lists = lists;
        this.openedList = openedList;
        this.console = console;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem("View lists", this::viewLists),
                new MenuItem("Create list", this::createList),
                new MenuItem("Delete list", this::deleteList),
                new MenuItem("Open list (manage its tasks)", this::openList));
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

    private void openList() {
        openedList.open(lists.getList(InputParser.listId(console.ask("List id"))));
    }
}
