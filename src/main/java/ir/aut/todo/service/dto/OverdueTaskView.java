package ir.aut.todo.service.dto;

/** One row of story 12: an overdue task and the name of its list. */
public record OverdueTaskView(TaskDetails task, String listName) {
}
