package ir.aut.todo.cli;

/**
 * One entry of a menu. Its number is its place on the screen, so it is not stored here.
 *
 * @param title what the menu shows
 * @param action what choosing it does
 */
public record MenuItem(String title, Runnable action) {
}
