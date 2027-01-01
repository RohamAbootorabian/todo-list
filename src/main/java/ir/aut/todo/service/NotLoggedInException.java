package ir.aut.todo.service;

import ir.aut.todo.model.TodoException;

/**
 * An operation on lists or tasks that was asked for by a guest.
 */
public class NotLoggedInException extends TodoException {

    public NotLoggedInException() {
        super("ابتدا وارد حساب خود شوید.");
    }
}
