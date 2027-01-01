package ir.aut.todo.service;

/** An operation was rejected by the service layer. The message is shown to the user. */
public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
}
