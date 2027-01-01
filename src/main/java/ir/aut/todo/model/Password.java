package ir.aut.todo.model;

/**
 * A password chosen at registration, before it is hashed. It is never stored.
 *
 * @param value the password exactly as typed, spaces included
 */
public record Password(String value) {

    private static final int MIN_LENGTH = 8;

    public Password {
        if (value == null || value.isBlank()) {
            throw new RuleViolationException("رمز عبور الزامی است.");
        }
        if (value.codePointCount(0, value.length()) < MIN_LENGTH) {
            throw new RuleViolationException("رمز عبور باید دست‌کم "
                    + PersianDigits.of(MIN_LENGTH) + " نویسه داشته باشد.");
        }
    }

    /** Hides the password, so that it cannot reach the screen or a log by accident. */
    @Override
    public String toString() {
        return "Password[hidden]";
    }
}
