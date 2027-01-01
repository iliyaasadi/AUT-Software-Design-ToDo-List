package ir.aut.todo.service.dto;

/**
 * Raw input of story 9. A null or empty field keeps the current value;
 * {@link #REMOVE_DEADLINE} as deadline removes it.
 */
public record TaskChanges(String title, String priority, String deadline) {
    public static final String REMOVE_DEADLINE = "-";
}
