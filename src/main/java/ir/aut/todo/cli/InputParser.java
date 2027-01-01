package ir.aut.todo.cli;

import ir.aut.todo.model.DeadlineChange;
import ir.aut.todo.model.ListId;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.RuleViolationException;
import ir.aut.todo.model.TaskId;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.NotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Turns typed text into the types the services take. Numbers and dates may be typed with
 * Persian digits.
 */
final class InputParser {

    private InputParser() {
    }

    static String choice(String typed) {
        StringBuilder latin = new StringBuilder();
        for (char c : typed.strip().toCharArray()) {
            latin.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return latin.toString();
    }

    static ListId listId(String typed) {
        return new ListId(id(typed));
    }

    static TaskId taskId(String typed) {
        return new TaskId(id(typed));
    }

    static Priority priority(String typed) {
        return switch (choice(typed)) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new RuleViolationException("The priority must be low, medium or high.");
        };
    }

    static TaskStatus status(String typed) {
        return switch (choice(typed)) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.OPEN;
            default -> throw new RuleViolationException("The status must be done or not done.");
        };
    }

    /** A blank answer means there is no deadline. */
    static Optional<LocalDate> deadline(String typed) {
        return typed.isBlank() ? Optional.empty() : Optional.of(date(typed));
    }

    /** A blank answer keeps the deadline and a dash removes it. */
    static DeadlineChange deadlineChange(String typed) {
        if (typed.isBlank()) {
            return DeadlineChange.keep();
        }
        if (typed.strip().equals("-")) {
            return DeadlineChange.remove();
        }
        return DeadlineChange.replaceWith(date(typed));
    }

    /** Text that is not a number is the id of nothing, so it is simply not found. */
    private static long id(String typed) {
        try {
            return Long.parseLong(choice(typed));
        } catch (NumberFormatException notANumber) {
            throw new NotFoundException();
        }
    }

    private static LocalDate date(String typed) {
        try {
            return LocalDate.parse(choice(typed));
        } catch (DateTimeParseException invalid) {
            throw new RuleViolationException("Not a valid date; write it like 2027-03-21.");
        }
    }
}
