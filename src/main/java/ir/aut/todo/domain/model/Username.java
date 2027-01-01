package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

/** A user name without leading or trailing spaces. */
public record Username(String value) {
    public Username {
        if (value == null || value.isEmpty() || !value.equals(value.strip())) {
            throw new ValidationException("Username is required.");
        }
    }

    /** Trims the raw input and validates it. */
    public static Username of(String raw) {
        return new Username(TextRules.trim(raw));
    }

    @Override
    public String toString() {
        return value;
    }
}
