package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.AuthService;

/** Story 2. */
public class LoginCommand implements Command {
    private final AuthService auth;

    public LoginCommand(AuthService auth) {
        this.auth = auth;
    }

    @Override public String key() { return "2"; }
    @Override public String label() { return "Login"; }
    @Override public Access access() { return Access.GUEST; }

    @Override
    public void execute(ConsoleIO io) {
        String username = io.ask("Username: ");
        String password = io.ask("Password: ");
        io.println("Welcome, " + auth.login(username, password) + "!");
    }
}
