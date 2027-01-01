package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;

/** Due date of a task (a Gregorian calendar day). */
public record Deadline(LocalDate date) {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public Deadline {
        Objects.requireNonNull(date, "date");
    }

    /**
     * Parses a new deadline entered by the user.
     *
     * @throws ValidationException if the text is not a valid yyyy-MM-dd date or is before {@code today}
     */
    public static Deadline parse(String raw, LocalDate today) {
        LocalDate date;
        try {
            date = LocalDate.parse(TextRules.trim(raw), FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Deadline must be a valid date in yyyy-MM-dd format.");
        }
        if (date.isBefore(today)) {
            throw new ValidationException("Deadline cannot be before today.");
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
