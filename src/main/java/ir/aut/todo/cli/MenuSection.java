package ir.aut.todo.cli;

import java.util.List;

/**
 * A group of menu entries about one subject. A new subject is a new implementation, added
 * where the program is put together; the menu itself does not change.
 */
public interface MenuSection {

    /** The entries in the order they are shown. */
    List<MenuItem> items();
}
