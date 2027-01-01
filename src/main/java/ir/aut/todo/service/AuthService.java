package ir.aut.todo.service;

import ir.aut.todo.domain.model.User;
import ir.aut.todo.domain.model.Username;
import ir.aut.todo.repository.UserRepository;

import java.util.Optional;

/** Stories 1 to 3: register, login and logout. */
public class AuthService {
    public static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    /** Story 1. Fails without creating anything when a rule is broken. */
    public void register(String rawUsername, String password) {
        Username username = Username.of(rawUsername);
        if (password == null || password.isBlank()) {
            throw new ServiceException("Password is required.");
        }
        if (users.existsByUsername(username)) {
            throw new ServiceException("Username is already taken.");
        }
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new ServiceException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        users.save(new User(users.nextId(), username, hasher.hash(password)));
    }

    /** Story 2. On failure the person stays a guest. */
    public String login(String rawUsername, String password) {
        String trimmed = rawUsername == null ? "" : rawUsername.strip();
        Optional<User> user = trimmed.isEmpty() ? Optional.empty() : users.findByUsername(new Username(trimmed));
        if (user.isEmpty() || password == null || !hasher.matches(password, user.get().getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }
        session.open(user.get());
        return user.get().getUsername().value();
    }

    /** Story 3. */
    public void logout() {
        if (session.currentUser().isEmpty()) {
            throw new ServiceException("You are not logged in.");
        }
        session.close();
    }

    public boolean isLoggedIn() {
        return session.currentUser().isPresent();
    }

    public Optional<String> currentUsername() {
        return session.currentUser().map(user -> user.getUsername().value());
    }
}
