package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.dto.TaskChanges;
import ir.aut.todo.service.dto.TaskDetails;

import java.util.Optional;

/** Story 9. */
public class EditTaskCommand implements Command {
    private final TaskService tasks;

    public EditTaskCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String key() { return "9"; }
    @Override public String label() { return "Edit task"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        Optional<Long> taskId = io.askId("Task ID: ");
        if (taskId.isEmpty()) {
            return;
        }
        TaskDetails task = tasks.getEditableTask(taskId.get());
        io.println("Current: title='" + task.title() + "', priority=" + task.priority().label()
                + ", deadline=" + TaskTable.deadline(task));
        String title = io.ask("New title (empty = keep): ");
        String priority = io.ask("New priority low/medium/high (empty = keep): ");
        String deadline = io.ask("New deadline yyyy-MM-dd (empty = keep, '-' = remove): ");
        tasks.editTask(taskId.get(), new TaskChanges(title, priority, deadline));
        io.println("Task updated.");
    }
}
