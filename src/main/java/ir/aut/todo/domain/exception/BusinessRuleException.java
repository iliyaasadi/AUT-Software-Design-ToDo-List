package ir.aut.todo.domain.exception;

/** An operation is not allowed in the current state (for example editing a done task). */
public class BusinessRuleException extends DomainException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
