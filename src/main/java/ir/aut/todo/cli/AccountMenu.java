package ir.aut.todo.cli;

import ir.aut.todo.service.AccountService;
import java.util.List;

/**
 * Registration, login and logout on the screen (stories 1 to 3).
 */
public final class AccountMenu implements MenuSection {

    private final AccountService accounts;
    private final Console console;

    public AccountMenu(AccountService accounts, Console console) {
        this.accounts = accounts;
        this.console = console;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem(1, "Register", false, this::register),
                new MenuItem(2, "Log in", false, this::logIn),
                new MenuItem(3, "Log out", true, this::logOut));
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

    private void logOut() {
        accounts.logOut();
        console.show("You are logged out.");
    }
}
