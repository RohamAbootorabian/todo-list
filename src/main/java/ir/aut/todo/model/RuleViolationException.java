package ir.aut.todo.model;

/**
 * A request that breaks one of the rules of the to-do list.
 */
public class RuleViolationException extends TodoException {

    public RuleViolationException(String message) {
        super(message);
    }
}
