package ir.aut.todo.cli;

import ir.aut.todo.model.TaskList;
import java.util.Optional;

/**
 * The list whose tasks are on the screen, if there is one. The menus share it: one opens a
 * list, another works on its tasks, and {@link Navigation} picks the screen by it.
 */
public final class OpenedList {

    private Optional<TaskList> list = Optional.empty();

    void open(TaskList chosen) {
        list = Optional.of(chosen);
    }

    void close() {
        list = Optional.empty();
    }

    Optional<TaskList> current() {
        return list;
    }
}
