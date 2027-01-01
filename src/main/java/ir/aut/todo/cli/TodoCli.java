package ir.aut.todo.cli;

import ir.aut.todo.model.TodoException;
import java.util.List;

/**
 * The main loop: shows the current screen, runs the chosen entry and reports refusals.
 */
public final class TodoCli {

    private static final String EXIT = "0";

    private final Navigation navigation;
    private final Console console;

    public TodoCli(Navigation navigation, Console console) {
        this.navigation = navigation;
        this.console = console;
    }

    /** Runs until the user leaves or the input ends. */
    public void run() {
        try {
            console.show("=== To-Do List ===");
            boolean running = true;
            while (running) {
                running = showScreen(navigation.currentScreen());
            }
            console.show("Goodbye.");
        } catch (Console.EndOfInput end) {
            console.show("");
        }
    }

    /** Shows one screen and carries out one choice; false means the user wants to leave. */
    private boolean showScreen(Screen screen) {
        List<MenuItem> items = screen.items();
        console.show("");
        console.show("--- " + screen.title() + " ---");
        for (int i = 0; i < items.size(); i++) {
            console.show((i + 1) + ") " + items.get(i).title());
        }
        console.show(EXIT + ") Exit");
        String choice = InputParser.choice(console.ask("Choice"));
        if (choice.equals(EXIT)) {
            return false;
        }
        carryOut(choice, items);
        return true;
    }

    private void carryOut(String choice, List<MenuItem> items) {
        for (int i = 0; i < items.size(); i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                carryOut(items.get(i));
                return;
            }
        }
        console.show("Error: there is no such option.");
    }

    private void carryOut(MenuItem item) {
        try {
            item.action().run();
        } catch (TodoException refusal) {
            console.show("Error: " + refusal.getMessage());
        }
    }
}
