package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.service.TaskService;

import java.util.Optional;

/** Story 10. */
public class ChangeStatusCommand implements Command {
    private final TaskService tasks;

    public ChangeStatusCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String key() { return "10"; }
    @Override public String label() { return "Change task status"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        Optional<Long> taskId = io.askId("Task ID: ");
        if (taskId.isEmpty()) {
            return;
        }
        tasks.getTask(taskId.get());
        TaskStatus status = tasks.changeStatus(taskId.get(), io.ask("New status (done/undone): "));
        io.println(status == TaskStatus.DONE ? "Task marked as done." : "Task marked as not done.");
    }
}
