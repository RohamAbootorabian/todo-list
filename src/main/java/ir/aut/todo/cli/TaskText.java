package ir.aut.todo.cli;

import ir.aut.todo.model.Task;

/**
 * How a task is written on the screen.
 */
final class TaskText {

    private TaskText() {
    }

    static String of(Task task) {
        return "[" + task.id().number() + "] " + task.title().value()
                + " | Priority: " + task.priority().label()
                + " | Deadline: " + task.deadline().map(d -> d.date().toString()).orElse("no deadline")
                + " | Status: " + task.status().label();
    }
}
