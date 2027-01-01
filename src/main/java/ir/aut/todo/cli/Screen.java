package ir.aut.todo.cli;

import java.util.List;

/**
 * One page of the program.
 *
 * @param title what stands above the menu
 * @param sections the menu entries, group by group
 */
record Screen(String title, List<MenuSection> sections) {

    /** The entries of all sections in the order they are numbered. */
    List<MenuItem> items() {
        return sections.stream().flatMap(section -> section.items().stream()).toList();
    }
}
