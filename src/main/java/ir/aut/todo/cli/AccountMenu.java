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
                new MenuItem(1, "ثبت‌نام", false, this::register),
                new MenuItem(2, "ورود", false, this::logIn),
                new MenuItem(3, "خروج از حساب", true, this::logOut));
    }

    private void register() {
        String username = console.ask("نام کاربری");
        accounts.register(username, console.ask("رمز عبور (دست‌کم ۸ نویسه)"));
        console.show("حساب ساخته شد. اکنون وارد شوید.");
    }

    private void logIn() {
        String username = console.ask("نام کاربری");
        accounts.logIn(username, console.ask("رمز عبور"));
        console.show("وارد شدید.");
    }

    private void logOut() {
        accounts.logOut();
        console.show("از حساب خارج شدید.");
    }
}
