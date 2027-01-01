package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

/** Name of a to-do list: 1 to 40 characters after trimming. */
public record ListName(String value) {
    public static final int MAX_LENGTH = 40;

    public ListName {
        int length = value == null ? 0 : TextRules.length(value);
        if (length < 1 || length > MAX_LENGTH || !value.equals(value.strip())) {
            throw new ValidationException("List name must be between 1 and " + MAX_LENGTH + " characters.");
        }
    }

    public static ListName of(String raw) {
        return new ListName(TextRules.trim(raw));
    }

    @Override
    public String toString() {
        return value;
    }
}
