package ir.aut.todo.repository;

import ir.aut.todo.model.TodoException;

/**
 * The stored data could not be reached.
 *
 * <p>This is not the same as finding nothing. A search that works and finds nothing returns
 * an empty result; only a search that could not be carried out throws this exception.
 */
public class DataAccessException extends TodoException {

    public DataAccessException(Throwable cause) {
        super("دسترسی به داده‌ها ممکن نشد؛ دوباره تلاش کنید.", cause);
    }
}
