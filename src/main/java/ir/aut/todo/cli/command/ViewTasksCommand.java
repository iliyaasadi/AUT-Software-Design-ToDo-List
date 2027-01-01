package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.dto.TaskDetails;

import java.util.List;
import java.util.Optional;

/** Story 8. */
public class ViewTasksCommand implements Command {
    private final TaskService tasks;

    public ViewTasksCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String key() { return "8"; }
    @Override public String label() { return "View tasks of a list"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        Optional<Long> listId = io.askId("List ID: ");
        if (listId.isEmpty()) {
            return;
        }
        List<TaskDetails> items = tasks.tasksOfList(listId.get());
        if (items.isEmpty()) {
            io.println("This list has no tasks.");
            return;
        }
        io.printf(TaskTable.ROW, "ID", "Title", "Priority", "Deadline", "Status");
        for (TaskDetails task : items) {
            io.printf(TaskTable.ROW, task.id(), task.title(), task.priority().label(),
                    TaskTable.deadline(task), task.status().label());
        }
    }
}
