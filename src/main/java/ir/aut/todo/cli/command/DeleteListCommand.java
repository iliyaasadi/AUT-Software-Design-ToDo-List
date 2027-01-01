package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.TodoListService;

/** Story 6. */
public class DeleteListCommand implements Command {
    private final TodoListService lists;

    public DeleteListCommand(TodoListService lists) {
        this.lists = lists;
    }

    @Override public String key() { return "6"; }
    @Override public String label() { return "Delete list"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        io.askId("List ID: ").ifPresent(id -> {
            lists.deleteList(id);
            io.println("List deleted.");
        });
    }
}
