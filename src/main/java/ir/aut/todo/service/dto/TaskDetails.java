package ir.aut.todo.service.dto;

import ir.aut.todo.domain.model.Priority;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskStatus;

import java.time.LocalDate;
import java.util.Optional;

/** Read-only snapshot of a task for the user interface. */
public record TaskDetails(long id, String title, Priority priority, Optional<LocalDate> deadline, TaskStatus status) {

    public static TaskDetails from(Task task) {
        return new TaskDetails(task.getId().value(), task.getTitle().value(), task.getPriority(),
                task.getDeadline().map(d -> d.date()), task.getStatus());
    }
}
