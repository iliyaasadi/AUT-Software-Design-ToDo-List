package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

import java.util.Locale;

public enum TaskStatus {
    UNDONE("Not done"), DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Accepts "done", "undone" or "not done" (any case). */
    public static TaskStatus parse(String raw) {
        String value = TextRules.trim(raw).toLowerCase(Locale.ROOT);
        return switch (value) {
            case "done" -> DONE;
            case "undone", "not done" -> UNDONE;
            default -> throw new ValidationException("Status must be 'done' or 'undone'.");
        };
    }
}
