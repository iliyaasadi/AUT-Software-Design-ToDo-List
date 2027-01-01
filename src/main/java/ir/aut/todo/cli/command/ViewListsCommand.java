package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.service.dto.ListSummary;

import java.util.List;

/** Story 5. */
public class ViewListsCommand implements Command {
    private static final String ROW = "%-5s | %-40s | %s%n";
    private final TodoListService lists;

    public ViewListsCommand(TodoListService lists) {
        this.lists = lists;
    }

    @Override public String key() { return "5"; }
    @Override public String label() { return "View lists"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        List<ListSummary> summaries = lists.listSummaries();
        if (summaries.isEmpty()) {
            io.println("You have no lists.");
            return;
        }
        io.printf(ROW, "ID", "Name", "Remaining");
        for (ListSummary list : summaries) {
            io.printf(ROW, list.id(), list.name(), list.remainingTasks());
        }
    }
}
