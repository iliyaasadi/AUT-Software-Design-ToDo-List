package ir.aut.todo.domain.exception;

/** Base class of all domain rule violations. The message is meant for the end user. */
public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) {
        super(message);
    }
}
