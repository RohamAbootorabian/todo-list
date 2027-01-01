package ir.aut.todo.service;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Task;

/**
 * An overdue task together with the name of the list it is in.
 *
 * @param task the task
 * @param listName the name of its list
 */
public record OverdueTask(Task task, ListName listName) {
}
