package ir.aut.todo.model;

/**
 * The rule that list names and task titles share: surrounding spaces do not count, and
 * what is left has a minimum of one character and a maximum.
 */
final class TrimmedText {

    private TrimmedText() {
    }

    /**
     * Trims a text and checks its length.
     *
     * @param label what the text is, used in the error message
     * @param raw the text as typed
     * @param maxLength the largest allowed number of characters
     * @return the trimmed text
     * @throws RuleViolationException if the trimmed text is empty or too long
     */
    static String of(String label, String raw, int maxLength) {
        String trimmed = raw == null ? "" : raw.strip();
        int length = trimmed.codePointCount(0, trimmed.length());
        if (length < 1 || length > maxLength) {
            throw new RuleViolationException(
                    label + " باید بین ۱ تا " + PersianDigits.of(maxLength) + " نویسه باشد.");
        }
        return trimmed;
    }
}
