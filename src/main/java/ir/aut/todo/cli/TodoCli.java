package ir.aut.todo.cli;

import ir.aut.todo.model.TodoException;
import ir.aut.todo.service.AccountService;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The main loop: shows the menu, runs the chosen entry and reports refusals.
 */
public final class TodoCli {

    private static final String EXIT = "0";

    private final AccountService accounts;
    private final List<MenuSection> sections;
    private final Console console;

    public TodoCli(AccountService accounts, List<MenuSection> sections, Console console) {
        this.accounts = accounts;
        this.sections = List.copyOf(sections);
        this.console = console;
    }

    /** Runs until the user leaves or the input ends. */
    public void run() {
        try {
            console.show("=== To-Do List ===");
            String choice = askChoice();
            while (!choice.equals(EXIT)) {
                carryOut(choice);
                choice = askChoice();
            }
            console.show("Goodbye.");
        } catch (Console.EndOfInput end) {
            console.show("");
        }
    }

    private String askChoice() {
        console.show("");
        console.show("User: " + accounts.currentUsername().map(name -> name.value()).orElse("guest"));
        for (MenuSection section : sections) {
            console.show(section.items().stream()
                    .map(item -> item.number() + ") " + item.title())
                    .collect(Collectors.joining("   ")));
        }
        console.show(EXIT + ") Exit");
        return InputParser.choice(console.ask("Choice"));
    }

    private void carryOut(String choice) {
        sections.stream()
                .flatMap(section -> section.items().stream())
                .filter(item -> String.valueOf(item.number()).equals(choice))
                .findFirst()
                .ifPresentOrElse(this::carryOut,
                        () -> console.show("Error: there is no such option."));
    }

    private void carryOut(MenuItem item) {
        try {
            if (item.needsLogin()) {
                accounts.requireLogin();
            }
            item.action().run();
        } catch (TodoException refusal) {
            console.show("Error: " + refusal.getMessage());
        }
    }
}
