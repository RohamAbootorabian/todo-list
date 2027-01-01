package ir.aut.todo.model;

import java.time.LocalDate;
import java.util.Optional;

/**
 * What an edit does to a deadline: leave it, remove it, or set another one.
 *
 * <p>An {@code Optional<LocalDate>} could not tell "leave it" from "remove it".
 */
@FunctionalInterface
public interface DeadlineChange {

    /**
     * Works out the deadline after the edit.
     *
     * @param current the deadline before the edit
     * @param today the current date
     * @return the deadline after the edit, empty when there is none
     * @throws RuleViolationException if a new deadline is before today
     */
    Optional<Deadline> applyTo(Optional<Deadline> current, LocalDate today);

    /** Leaves the deadline as it is, even when it has already passed. */
    static DeadlineChange keep() {
        return (current, today) -> current;
    }

    /** Leaves the task without a deadline. */
    static DeadlineChange remove() {
        return (current, today) -> Optional.empty();
    }

    /** Sets another deadline, which has to be today or later. */
    static DeadlineChange replaceWith(LocalDate date) {
        return (current, today) -> Optional.of(Deadline.notBefore(date, today));
    }
}
