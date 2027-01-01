package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    private final Task task = Task.create(new TaskId(new UserId(1), 1), new ListId(new UserId(1), 1), new TaskTitle("bread"),
            Priority.LOW, Optional.of(new Deadline(TODAY)));

    @Test
    @DisplayName("Story 7: a new task is open")
    void newTaskIsOpen() {
        assertEquals(TaskStatus.OPEN, task.status());
    }

    @Test
    @DisplayName("Story 9: a refused edit changes nothing")
    void refusedEditChangesNothing() {
        TaskEdit edit = new TaskEdit(Optional.of(new TaskTitle("milk")),
                Optional.of(Priority.HIGH), DeadlineChange.replaceWith(TODAY.minusDays(1)));

        assertThrows(RuleViolationException.class, () -> task.edit(edit, TODAY));
        assertEquals("bread", task.title().value());
        assertEquals(Priority.LOW, task.priority());
    }

    @Test
    @DisplayName("Story 9: a done task cannot be edited")
    void doneTaskCannotBeEdited() {
        Task done = task.changeStatus(TaskStatus.DONE);
        TaskEdit edit = new TaskEdit(Optional.empty(), Optional.empty(), DeadlineChange.remove());

        assertThrows(RuleViolationException.class, () -> done.edit(edit, TODAY));
    }

    @Test
    @DisplayName("Story 10: the status can go back and forth but not stay")
    void statusChangesBothWays() {
        Task done = task.changeStatus(TaskStatus.DONE);

        assertEquals(TaskStatus.OPEN, done.changeStatus(TaskStatus.OPEN).status());
        assertThrows(RuleViolationException.class, () -> done.changeStatus(TaskStatus.DONE));
    }

    @Test
    @DisplayName("Story 12: overdue means open and due before today")
    void overdueStartsTheDayAfterTheDeadline() {
        assertFalse(task.isOverdue(TODAY));
        assertTrue(task.isOverdue(TODAY.plusDays(1)));
        assertFalse(task.changeStatus(TaskStatus.DONE).isOverdue(TODAY.plusDays(1)));
    }
}
