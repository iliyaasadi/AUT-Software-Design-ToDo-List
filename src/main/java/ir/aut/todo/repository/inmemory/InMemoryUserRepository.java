package ir.aut.todo.repository.inmemory;

import ir.aut.todo.domain.model.User;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.domain.model.Username;
import ir.aut.todo.repository.UserRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** {@link UserRepository} kept in a map; data lives as long as the process. */
public class InMemoryUserRepository implements UserRepository {
    private final Map<UserId, User> users = new LinkedHashMap<>();
    private long lastId;

    @Override
    public UserId nextId() {
        return new UserId(++lastId);
    }

    @Override
    public void save(User user) {
        Objects.requireNonNull(user);
        users.put(user.getId(), user);
    }

    @Override
    public Optional<User> findById(UserId id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        Objects.requireNonNull(username);
        return users.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
    }

    @Override
    public boolean existsByUsername(Username username) {
        return findByUsername(username).isPresent();
    }
}
