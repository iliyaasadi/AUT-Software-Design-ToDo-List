package ir.aut.todo.domain.model;

/** Identity of a List. */
public record ListId(long value) {
    @Override
    public String toString() {
        return Long.toString(value);
    }
}
