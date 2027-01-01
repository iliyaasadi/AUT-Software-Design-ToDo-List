package ir.aut.todo.cli;

/**
 * One menu entry. New features are added by writing a new command class and
 * registering it in the bootstrap, without changing the menu loop (open/closed principle).
 */
public interface Command {
    /** Text the user types to select the command, for example "4". */
    String key();

    String label();

    Access access();

    void execute(ConsoleIO io);
}
