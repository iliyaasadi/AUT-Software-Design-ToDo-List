package ir.aut.todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Optional;

/** Reading input and writing output for the command line. */
public class ConsoleIO {
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleIO(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void println(String text) {
        out.println(text);
    }

    public void println() {
        out.println();
    }

    public void printf(String format, Object... args) {
        out.printf(format, args);
    }

    public void error(String message) {
        out.println("Error: " + message);
    }

    /** Prints the label and reads a line; returns null at the end of input. */
    public String prompt(String label) {
        out.print(label);
        out.flush();
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Like {@link #prompt(String)} but the end of input stops the current command. */
    public String ask(String label) {
        String line = prompt(label);
        if (line == null) {
            throw new EndOfInputException();
        }
        return line;
    }

    /** Reads a numeric id; prints an error and returns empty when the input is not a number. */
    public Optional<Long> askId(String label) {
        String raw = ask(label).strip();
        try {
            return Optional.of(Long.parseLong(raw));
        } catch (NumberFormatException e) {
            error("Invalid ID. Please enter a number.");
            return Optional.empty();
        }
    }
}
