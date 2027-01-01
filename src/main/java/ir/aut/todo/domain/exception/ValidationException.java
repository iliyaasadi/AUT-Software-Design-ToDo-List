package ir.aut.todo.domain.exception;

/** A value does not satisfy its format or range rules (for example a too long title). */
public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}
