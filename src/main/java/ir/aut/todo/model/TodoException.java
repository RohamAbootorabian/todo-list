package ir.aut.todo.model;

/**
 * A request the program refuses, with a message that is ready to show to the user.
 */
public class TodoException extends RuntimeException {

    public TodoException(String message) {
        super(message);
    }

    public TodoException(String message, Throwable cause) {
        super(message, cause);
    }
}
