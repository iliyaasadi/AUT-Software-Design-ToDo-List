package ir.aut.todo.bootstrap;

import ir.aut.todo.service.TodoService;
import ir.aut.todo.ui.ConsoleUI;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/** Entry point: wires the service and the console UI together. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        run(new InputStreamReader(System.in, StandardCharsets.UTF_8), out, createClock());
    }

    /** Runs the application on the given streams; also used by the scenario tests. */
    public static void run(Reader input, PrintStream out, Clock clock) {
        TodoService service = new TodoService(clock);
        new ConsoleUI(service, new BufferedReader(input), out).start();
    }

    /** Uses the system clock, or a fixed day when -Dtodo.today=yyyy-MM-dd is given. */
    static Clock createClock() {
        String fixedDay = System.getProperty("todo.today");
        if (fixedDay == null || fixedDay.isBlank()) {
            return Clock.systemDefaultZone();
        }
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(LocalDate.parse(fixedDay).atStartOfDay(zone).toInstant(), zone);
    }
}
