package ir.aut.todo.service;

import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.ListId;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.RuleViolationException;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskEdit;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.model.User;
import ir.aut.todo.model.UserId;
import ir.aut.todo.model.Username;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Everything the to-do list can do, with the data kept in memory.
 */
public class TodoService {

    private final Clock clock;
    private final Map<Username, User> users = new HashMap<>();
    private final Map<ListId, TaskList> lists = new TreeMap<>(Comparator.comparing(ListId::value));
    private final Map<TaskId, Task> tasks = new TreeMap<>(Comparator.comparing(TaskId::value));
    private long lastListId;
    private long lastTaskId;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // ---- account -------------------------------------------------------------------

    public void register(String username, String password) {
        requireGuest();
        Username name = new Username(username);
        Password chosen = new Password(password);
        if (users.containsKey(name)) {
            throw new RuleViolationException("This username is already taken.");
        }
        users.put(name, new User(new UserId(users.size() + 1), name, PasswordHash.of(chosen)));
    }

    public void logIn(String username, String password) {
        requireGuest();
        User user = users.get(new Username(username));
        if (user == null || !user.passwordHash().matches(password)) {
            throw new RuleViolationException("Wrong username or password.");
        }
        currentUser = user;
    }

    public void logOut() {
        requireUser();
        currentUser = null;
    }

    public Optional<Username> currentUsername() {
        return Optional.ofNullable(currentUser).map(User::username);
    }

    // ---- lists ---------------------------------------------------------------------

    public TaskList createList(String name) {
        UserId owner = requireUser();
        ListName listName = new ListName(name);
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(owner) && list.name().equals(listName)) {
                throw new RuleViolationException("You already have a list with this name.");
            }
        }
        TaskList list = new TaskList(new ListId(++lastListId), owner, listName);
        lists.put(list.id(), list);
        return list;
    }

    public List<ListOverview> viewLists() {
        UserId owner = requireUser();
        List<ListOverview> overviews = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(owner)) {
                long open = tasksIn(list.id()).stream().filter(Task::isOpen).count();
                overviews.add(new ListOverview(list, open));
            }
        }
        return overviews;
    }

    public TaskList getList(ListId id) {
        UserId owner = requireUser();
        TaskList list = lists.get(id);
        if (list == null || !list.isOwnedBy(owner)) {
            throw new NotFoundException();
        }
        return list;
    }

    public void deleteList(ListId id) {
        TaskList list = getList(id);
        if (!tasksIn(list.id()).isEmpty()) {
            throw new RuleViolationException("The list is not empty; delete all of its tasks first.");
        }
        lists.remove(list.id());
    }

    // ---- tasks ---------------------------------------------------------------------

    public Task addTask(ListId listId, String title, Priority priority,
                        Optional<LocalDate> deadline) {
        TaskList list = getList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        Optional<Deadline> checked = deadline.map(date -> Deadline.notBefore(date, today()));
        Task task = Task.create(new TaskId(++lastTaskId), list.id(), taskTitle, priority, checked);
        tasks.put(task.id(), task);
        return task;
    }

    public List<Task> viewTasks(ListId listId) {
        return tasksIn(getList(listId).id());
    }

    public Task getTask(TaskId id) {
        requireUser();
        Task task = tasks.get(id);
        if (task == null) {
            throw new NotFoundException();
        }
        getList(task.listId());
        return task;
    }

    public Task editTask(TaskId id, TaskEdit edit) {
        Task edited = getTask(id).edit(edit, today());
        tasks.put(id, edited);
        return edited;
    }

    public Task changeStatus(TaskId id, TaskStatus status) {
        Task changed = getTask(id).changeStatus(status);
        tasks.put(id, changed);
        return changed;
    }

    public void deleteTask(TaskId id) {
        tasks.remove(getTask(id).id());
    }

    public List<OverdueTask> viewOverdueTasks() {
        UserId owner = requireUser();
        List<OverdueTask> overdue = new ArrayList<>();
        for (Task task : tasks.values()) {
            TaskList list = lists.get(task.listId());
            if (list.isOwnedBy(owner) && task.isOverdue(today())) {
                overdue.add(new OverdueTask(task, list.name()));
            }
        }
        overdue.sort(Comparator
                .comparing((OverdueTask item) -> item.task().deadline().orElseThrow().date())
                .thenComparing(item -> item.task().id().value()));
        return overdue;
    }

    // ---- helpers -------------------------------------------------------------------

    private void requireGuest() {
        if (currentUser != null) {
            throw new RuleViolationException("Log out of the current account first.");
        }
    }

    private UserId requireUser() {
        if (currentUser == null) {
            throw new NotLoggedInException();
        }
        return currentUser.id();
    }

    private List<Task> tasksIn(ListId listId) {
        return tasks.values().stream().filter(task -> task.listId().equals(listId)).toList();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
