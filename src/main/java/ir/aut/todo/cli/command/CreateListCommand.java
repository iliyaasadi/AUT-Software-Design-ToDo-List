package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.TodoListService;

/** Story 4. */
public class CreateListCommand implements Command {
    private final TodoListService lists;

    public CreateListCommand(TodoListService lists) {
        this.lists = lists;
    }

    @Override public String key() { return "4"; }
    @Override public String label() { return "Create list"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        long id = lists.createList(io.ask("List name: "));
        io.println("List created with ID " + id + ".");
    }
}
