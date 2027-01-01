package ir.aut.todo.repository.memory;

import ir.aut.todo.model.User;
import ir.aut.todo.model.UserId;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps accounts for as long as the program runs.
 */
public final class InMemoryUserRepository implements UserRepository {

    private final Map<UserId, User> users = new HashMap<>();
    private long lastId;

    @Override
    public UserId nextId() {
        return new UserId(++lastId);
    }

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream()
                .filter(user -> user.username().equals(username))
                .findFirst();
    }
}
