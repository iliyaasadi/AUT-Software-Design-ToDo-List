package ir.aut.todo.repository;

/**
 * The storage could not be read or written. This is different from a search that finds
 * nothing: searches report "nothing found" with an empty {@code Optional} or an empty list,
 * and throw this exception only when the data could not be accessed at all.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
