package ir.aut.todo;

import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.ListId;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Password;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.model.User;
import ir.aut.todo.model.UserId;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.service.PasswordHasher;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Sample data for trying the program out: the account "demo" with the password "demo1234".
 *
 * <p>A deadline in the past cannot be typed in, and nothing is kept between two runs, so
 * without this the overdue tasks of story 12 could only be seen the day after.
 */
final class DemoData {

    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final LocalDate today;

    DemoData(TaskListRepository lists, TaskRepository tasks, LocalDate today) {
        this.lists = lists;
        this.tasks = tasks;
        this.today = today;
    }

    void store(UserRepository users, PasswordHasher hasher) {
        User demo = new User(users.nextId(), new Username("demo"),
                hasher.hash(new Password("demo1234")));
        users.save(demo);

        ListId home = list(demo.id(), "خانه");
        ListId university = list(demo.id(), "دانشگاه");
        list(demo.id(), "سفر");

        task(home, "پرداخت قبض برق", Priority.HIGH, today.minusDays(1));
        task(university, "تحویل تمرین طراحی نرم‌افزار", Priority.HIGH, today.minusDays(3));
        task(home, "خرید نان", Priority.LOW, today);
        tasks.save(task(university, "ثبت‌نام آزمون", Priority.MEDIUM, today.minusDays(5))
                .changeStatus(TaskStatus.DONE));
    }

    private ListId list(UserId owner, String name) {
        TaskList list = new TaskList(lists.nextId(), owner, new ListName(name));
        lists.save(list);
        return list.id();
    }

    private Task task(ListId list, String title, Priority priority, LocalDate deadline) {
        Task task = Task.create(tasks.nextId(), list, new TaskTitle(title), priority,
                Optional.of(new Deadline(deadline)));
        tasks.save(task);
        return task;
    }
}
