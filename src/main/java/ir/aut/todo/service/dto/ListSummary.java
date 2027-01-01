package ir.aut.todo.service.dto;

/** One row of story 5: id, name and number of tasks that are not done. */
public record ListSummary(long id, String name, long remainingTasks) {
}
