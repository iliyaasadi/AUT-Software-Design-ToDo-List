package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

import java.util.Locale;

public enum Priority {
    LOW("Low"), MEDIUM("Medium"), HIGH("High");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Accepts low/medium/high (any case), 1/2/3 or the Persian words. */
    public static Priority parse(String raw) {
        String value = TextRules.trim(raw).toLowerCase(Locale.ROOT);
        return switch (value) {
            case "low", "1", "کم" -> LOW;
            case "medium", "2", "متوسط" -> MEDIUM;
            case "high", "3", "زیاد" -> HIGH;
            default -> throw new ValidationException("Priority must be one of: low, medium, high.");
        };
    }
}
