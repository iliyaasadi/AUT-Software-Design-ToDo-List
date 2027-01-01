package ir.aut.todo.service.dto;

/** Raw input of story 7; an empty deadline means "no deadline". */
public record NewTask(String title, String priority, String deadline) {
}
