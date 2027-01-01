package ir.aut.todo.cli;

import java.util.List;

/**
 * A group of menu entries about one subject. A screen is made of one or more of them. A new
 * subject is a new implementation, added to a screen where the program is put together.
 */
public interface MenuSection {

    /** The entries in the order they are shown. */
    List<MenuItem> items();
}
