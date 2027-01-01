package ir.aut.todo.domain.model;

/** Identity of a User. */
public record UserId(long value) {
    @Override
    public String toString() {
        return Long.toString(value);
    }
}
