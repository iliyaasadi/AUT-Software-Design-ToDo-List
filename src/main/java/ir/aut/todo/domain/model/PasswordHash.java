package ir.aut.todo.domain.model;

import java.util.Objects;

/** The stored (salted and hashed) form of a password. The plain password is never kept. */
public record PasswordHash(String value) {
    public PasswordHash {
        Objects.requireNonNull(value, "value");
    }
}
