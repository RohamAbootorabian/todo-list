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
                new MenuItem(4, "ایجاد فهرست", true, this::createList),
                new MenuItem(5, "مشاهدهٔ فهرست‌ها", true, this::viewLists),
                new MenuItem(6, "حذف فهرست", true, this::deleteList));
    }

    private void createList() {
        TaskList list = lists.createList(console.ask("نام فهرست"));
        console.show("فهرست با شناسهٔ " + list.id().value() + " ساخته شد.");
    }

    private void viewLists() {
        List<ListOverview> overviews = lists.viewLists();
        if (overviews.isEmpty()) {
            console.show("هنوز فهرستی ندارید.");
        }
        for (ListOverview overview : overviews) {
            console.show("[" + overview.list().id().value() + "] "
                    + overview.list().name().value()
                    + " | کارهای باقی‌مانده: " + overview.openTasks());
        }
    }

    private void deleteList() {
        lists.deleteList(InputParser.listId(console.ask("شناسهٔ فهرست")));
        console.show("فهرست حذف شد.");
    }
}
