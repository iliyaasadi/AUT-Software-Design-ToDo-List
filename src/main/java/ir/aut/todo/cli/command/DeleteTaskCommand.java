package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.dto.TaskDetails;

import java.util.Locale;
import java.util.Optional;

/** Story 11: asks for confirmation; any answer other than y/yes cancels. */
public class DeleteTaskCommand implements Command {
    private final TaskService tasks;

    public DeleteTaskCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String key() { return "11"; }
    @Override public String label() { return "Delete task"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        Optional<Long> taskId = io.askId("Task ID: ");
        if (taskId.isEmpty()) {
            return;
        }
        TaskDetails task = tasks.getTask(taskId.get());
        String answer = io.ask("Are you sure you want to delete task '" + task.title() + "'? (y/n): ")
                .strip().toLowerCase(Locale.ROOT);
        if (answer.equals("y") || answer.equals("yes")) {
            tasks.deleteTask(taskId.get());
            io.println("Task deleted.");
        } else {
            io.println("Deletion cancelled.");
        }
    }
}
