package ir.aut.todo.cli;

import ir.aut.todo.service.AccountService;
import java.util.List;

/**
 * Registration and login, which is all a guest can choose (stories 1 and 2).
 */
public final class WelcomeMenu implements MenuSection {

    private final AccountService accounts;
    private final Console console;

    public WelcomeMenu(AccountService accounts, Console console) {
        this.accounts = accounts;
        this.console = console;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem("Register", this::register),
                new MenuItem("Log in", this::logIn));
    }

    private void register() {
        String username = console.ask("Username");
        accounts.register(username, console.ask("Password (at least 8 characters)"));
        console.show("Account created. You can log in now.");
    }

    private void logIn() {
        String username = console.ask("Username");
        accounts.logIn(username, console.ask("Password"));
        console.show("You are logged in.");
    }
}
