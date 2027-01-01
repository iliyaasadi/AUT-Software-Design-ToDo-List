package ir.aut.todo.service;

/** Thrown when a requested operation is rejected. The message is shown to the user. */
public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
}
