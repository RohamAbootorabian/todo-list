package ir.aut.todo.service;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Task;

/**
 * A task together with the name of the list it is in, for views that cover several lists.
 *
 * @param task the task
 * @param listName the name of its list
 */
public record ListedTask(Task task, ListName listName) {
}
