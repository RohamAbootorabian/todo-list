package ir.aut.todo.service;

import ir.aut.todo.model.TaskList;

/**
 * A list together with the number of its tasks that still have to be done.
 *
 * @param list the list
 * @param openTasks how many of its tasks are open
 */
public record ListOverview(TaskList list, long openTasks) {
}
