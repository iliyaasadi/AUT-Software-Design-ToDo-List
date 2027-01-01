package ir.aut.todo.service;

/**
 * The requested list or task does not exist or belongs to another user.
 * Both cases use the same message so that other users' ids are not revealed.
 */
public class NotFoundException extends ServiceException {
    public static final String MESSAGE = "Item not found.";

    public NotFoundException() {
        super(MESSAGE);
    }
}
