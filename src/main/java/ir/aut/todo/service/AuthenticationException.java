package ir.aut.todo.service;

/** Login is required, or the given credentials are wrong. */
public class AuthenticationException extends ServiceException {
    public AuthenticationException(String message) {
        super(message);
    }
}
