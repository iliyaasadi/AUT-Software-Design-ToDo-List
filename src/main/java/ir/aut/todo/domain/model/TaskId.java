package ir.aut.todo.domain.model;

/** Identity of a Task. */
public record TaskId(long value) {
    @Override
    public String toString() {
        return Long.toString(value);
    }
}
