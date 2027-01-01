package ir.aut.todo.cli;

import ir.aut.todo.model.Task;

/**
 * How a task is written on the screen.
 */
final class TaskText {

    private TaskText() {
    }

    static String of(Task task) {
        return "[" + task.id().value() + "] " + task.title().value()
                + " | اولویت: " + task.priority().label()
                + " | مهلت: " + task.deadline().map(d -> d.date().toString()).orElse("بدون مهلت")
                + " | وضعیت: " + task.status().label();
    }
}
