package ir.aut.todo.model;

/**
 * Writes numbers with Persian digits for use inside Persian sentences.
 */
final class PersianDigits {

    private static final char ZERO = '۰';

    private PersianDigits() {
    }

    static String of(int number) {
        StringBuilder persian = new StringBuilder();
        for (char digit : Integer.toString(number).toCharArray()) {
            persian.append((char) (ZERO + digit - '0'));
        }
        return persian.toString();
    }
}
