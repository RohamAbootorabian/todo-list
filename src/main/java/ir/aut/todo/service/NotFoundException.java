package ir.aut.todo.service;

import ir.aut.todo.model.TodoException;

/**
 * An id that does not exist or belongs to someone else. The message is the same in both
 * cases, so it does not give away what other users have.
 */
public class NotFoundException extends TodoException {

    public NotFoundException() {
        super("Item not found");
    }
}
