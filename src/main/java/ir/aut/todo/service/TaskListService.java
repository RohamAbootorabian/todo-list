package ir.aut.todo.service;

import ir.aut.todo.model.ListId;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.RuleViolationException;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.UserId;
import ir.aut.todo.repository.TaskCounts;
import ir.aut.todo.repository.TaskListRepository;
import java.util.List;

/**
 * Creating, viewing and deleting the lists of the current user (stories 4 to 6).
 */
public final class TaskListService {

    private final TaskListRepository lists;
    private final TaskCounts taskCounts;
    private final Session session;

    public TaskListService(TaskListRepository lists, TaskCounts taskCounts, Session session) {
        this.lists = lists;
        this.taskCounts = taskCounts;
        this.session = session;
    }

    public TaskList createList(String name) {
        UserId owner = session.requireUser();
        ListName listName = new ListName(name);
        if (lists.findByOwner(owner).stream().anyMatch(list -> list.name().equals(listName))) {
            throw new RuleViolationException("You already have a list with this name.");
        }
        TaskList list = new TaskList(lists.nextId(owner), listName);
        lists.save(list);
        return list;
    }

    public List<ListOverview> viewLists() {
        return lists.findByOwner(session.requireUser()).stream()
                .map(list -> new ListOverview(list, taskCounts.countOpen(list.id())))
                .toList();
    }

    /**
     * Gives one of the current user's lists.
     *
     * @param number the number of the list among the user's own
     * @throws NotFoundException if the user has no list with this number
     */
    public TaskList getList(long number) {
        UserId owner = session.requireUser();
        return lists.findOwned(new ListId(owner, number), owner).orElseThrow(NotFoundException::new);
    }

    public void deleteList(long number) {
        TaskList list = getList(number);
        if (taskCounts.countAll(list.id()) > 0) {
            throw new RuleViolationException("The list is not empty; delete all of its tasks first.");
        }
        lists.delete(list.id());
    }
}
