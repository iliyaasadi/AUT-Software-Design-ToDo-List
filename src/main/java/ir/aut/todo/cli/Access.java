package ir.aut.todo.cli;

/** Who may run a menu command. */
public enum Access {
    /** Only a guest (register, login). */
    GUEST,
    /** Only a logged in user (stories 4 to 12). */
    USER,
    /** Anyone; the service decides (logout). */
    ANY
}
