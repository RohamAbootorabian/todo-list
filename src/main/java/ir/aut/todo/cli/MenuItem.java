package ir.aut.todo.cli;

/**
 * One entry of the menu.
 *
 * @param number what to type to choose it, which is the number of its user story
 * @param title what the menu shows
 * @param needsLogin whether a guest is stopped before the action starts
 * @param action what choosing it does
 */
public record MenuItem(int number, String title, boolean needsLogin, Runnable action) {
}
