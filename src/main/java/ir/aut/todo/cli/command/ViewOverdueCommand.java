package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.OverdueTaskService;
import ir.aut.todo.service.dto.OverdueTaskView;
import ir.aut.todo.service.dto.TaskDetails;

import java.util.List;

/** Story 12. */
public class ViewOverdueCommand implements Command {
    private final OverdueTaskService overdue;

    public ViewOverdueCommand(OverdueTaskService overdue) {
        this.overdue = overdue;
    }

    @Override public String key() { return "12"; }
    @Override public String label() { return "View overdue tasks"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        List<OverdueTaskView> items = overdue.overdueTasks();
        if (items.isEmpty()) {
            io.println("You have no overdue tasks.");
            return;
        }
        io.printf(TaskTable.ROW, "ID", "Title", "Priority", "Deadline", "List");
        for (OverdueTaskView item : items) {
            TaskDetails task = item.task();
            io.printf(TaskTable.ROW, task.id(), task.title(), task.priority().label(),
                    TaskTable.deadline(task), item.listName());
        }
    }
}
