package ir.aut.todo.service;

import ir.aut.todo.model.Password;
import ir.aut.todo.model.RuleViolationException;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.UserRepository;
import java.util.Optional;

/**
 * Registration, login and logout (stories 1 to 3).
 */
public final class AccountService {

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AccountService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    public void register(String username, String password) {
        session.requireGuest();
        Username name = new Username(username);
        Password chosen = new Password(password);
        if (users.findByUsername(name).isPresent()) {
            throw new RuleViolationException("این نام کاربری قبلاً ثبت شده است.");
        }
        users.save(new User(users.nextId(), name, hasher.hash(chosen)));
    }

    /** Opens the session. A wrong name and a wrong password give the same message. */
    public void logIn(String username, String password) {
        session.requireGuest();
        User user = users.findByUsername(new Username(username))
                .filter(found -> hasher.matches(password, found.passwordHash()))
                .orElseThrow(() -> new RuleViolationException(
                        "نام کاربری یا رمز عبور نادرست است."));
        session.open(user);
    }

    public void logOut() {
        session.requireUser();
        session.close();
    }

    /** Lets the presentation layer stop a guest before it starts asking questions. */
    public void requireLogin() {
        session.requireUser();
    }

    public Optional<Username> currentUsername() {
        return session.username();
    }
}
