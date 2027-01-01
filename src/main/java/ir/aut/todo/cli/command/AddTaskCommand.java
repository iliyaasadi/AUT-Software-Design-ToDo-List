package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.service.dto.NewTask;

import java.util.Optional;

/** Story 7. */
public class AddTaskCommand implements Command {
    private final TodoListService lists;
    private final TaskService tasks;

    public AddTaskCommand(TodoListService lists, TaskService tasks) {
        this.lists = lists;
        this.tasks = tasks;
    }

    @Override public String key() { return "7"; }
    @Override public String label() { return "Add task"; }
    @Override public Access access() { return Access.USER; }

    @Override
    public void execute(ConsoleIO io) {
        Optional<Long> listId = io.askId("List ID: ");
        if (listId.isEmpty()) {
            return;
        }
        lists.ensureAccessible(listId.get());
        String title = io.ask("Title: ");
        String priority = io.ask("Priority (low/medium/high): ");
        String deadline = io.ask("Deadline (yyyy-MM-dd, empty for none): ");
        long id = tasks.addTask(listId.get(), new NewTask(title, priority, deadline));
        io.println("Task added with ID " + id + ".");
    }
}
