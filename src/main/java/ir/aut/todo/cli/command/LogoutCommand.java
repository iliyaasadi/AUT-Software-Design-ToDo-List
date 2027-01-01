package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.AuthService;

/** Story 3. */
public class LogoutCommand implements Command {
    private final AuthService auth;

    public LogoutCommand(AuthService auth) {
        this.auth = auth;
    }

    @Override public String key() { return "3"; }
    @Override public String label() { return "Logout"; }
    @Override public Access access() { return Access.ANY; }

    @Override
    public void execute(ConsoleIO io) {
        auth.logout();
        io.println("You have been logged out.");
    }
}
