package ir.aut.todo.cli;

import ir.aut.todo.domain.exception.DomainException;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ServiceException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Menu loop: shows the commands, dispatches the choice and reports errors. */
public class CommandLineApp {
    private final ConsoleIO io;
    private final AuthService auth;
    private final Map<String, Command> commands = new LinkedHashMap<>();

    public CommandLineApp(ConsoleIO io, AuthService auth, List<Command> commandList) {
        this.io = io;
        this.auth = auth;
        for (Command command : commandList) {
            commands.put(command.key(), command);
        }
    }

    public void start() {
        io.println("=== To Do List ===");
        while (true) {
            printMenu();
            String choice = io.prompt("Choose an option: ");
            if (choice == null || choice.strip().equals("0")) {
                io.println("Goodbye.");
                return;
            }
            try {
                dispatch(choice.strip());
            } catch (DomainException | ServiceException e) {
                io.error(e.getMessage());
            } catch (DataAccessException e) {
                io.error("Data storage is not available. Nothing was changed.");
            } catch (EndOfInputException e) {
                io.println();
                io.println("Goodbye.");
                return;
            }
        }
    }

    private void printMenu() {
        io.println();
        io.println(auth.currentUsername().map(name -> "[Logged in as " + name + "]").orElse("[Guest]"));
        for (Command command : commands.values()) {
            io.printf("%2s. %s%n", command.key(), command.label());
        }
        io.println(" 0. Exit");
    }

    private void dispatch(String choice) {
        Command command = commands.get(choice);
        if (command == null) {
            io.println("Invalid option.");
            return;
        }
        if (command.access() == Access.USER && !auth.isLoggedIn()) {
            io.error("You must log in first.");
            return;
        }
        if (command.access() == Access.GUEST && auth.isLoggedIn()) {
            io.error("You are already logged in. Log out first.");
            return;
        }
        command.execute(io);
    }
}
