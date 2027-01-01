package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

/** Title of a task: 1 to 80 characters after trimming. Duplicates are allowed. */
public record TaskTitle(String value) {
    public static final int MAX_LENGTH = 80;

    public TaskTitle {
        int length = value == null ? 0 : TextRules.length(value);
        if (length < 1 || length > MAX_LENGTH || !value.equals(value.strip())) {
            throw new ValidationException("Title must be between 1 and " + MAX_LENGTH + " characters.");
        }
    }

    public static TaskTitle of(String raw) {
        return new TaskTitle(TextRules.trim(raw));
    }

    @Override
    public String toString() {
        return value;
    }
}
