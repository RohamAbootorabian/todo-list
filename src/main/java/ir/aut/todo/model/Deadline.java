package ir.aut.todo.model;

import java.time.LocalDate;

/**
 * The last day a task should be done by.
 *
 * <p>A deadline can only be set to today or later, which {@link #notBefore} checks. An
 * existing one may lie in the past, because time moves on after it was set.
 *
 * @param date the Gregorian date
 */
public record Deadline(LocalDate date) {

    /**
     * Builds a deadline that is being set now.
     *
     * @param date the chosen date
     * @param today the current date
     * @return the deadline
     * @throws RuleViolationException if the date is before today
     */
    public static Deadline notBefore(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new RuleViolationException("The deadline must be today or later.");
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
