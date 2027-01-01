package ir.aut.todo.domain.model;

import java.util.Objects;

/** A registered account. */
public final class User {
    private final UserId id;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(UserId id, Username username, PasswordHash passwordHash) {
        this.id = Objects.requireNonNull(id);
        this.username = Objects.requireNonNull(username);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public UserId getId() {
        return id;
    }

    public Username getUsername() {
        return username;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }
}
