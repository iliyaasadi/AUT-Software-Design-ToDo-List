package ir.aut.todo.cli.command;

import ir.aut.todo.cli.Access;
import ir.aut.todo.cli.Command;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.service.AuthService;

/** Story 1. */
public class RegisterCommand implements Command {
    private final AuthService auth;

    public RegisterCommand(AuthService auth) {
        this.auth = auth;
    }

    @Override public String key() { return "1"; }
    @Override public String label() { return "Register"; }
    @Override public Access access() { return Access.GUEST; }

    @Override
    public void execute(ConsoleIO io) {
        String username = io.ask("Username: ");
        String password = io.ask("Password: ");
        auth.register(username, password);
        io.println("Account created successfully. You can now log in.");
    }
}
