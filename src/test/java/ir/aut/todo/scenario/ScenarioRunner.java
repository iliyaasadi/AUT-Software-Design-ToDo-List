package ir.aut.todo.scenario;

import ir.aut.todo.bootstrap.Main;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Stream;

/**
 * Runs scripted CLI sessions and writes the transcripts, so that the behaviour of two
 * versions of the program can be compared with a plain diff.
 *
 * <p>Scenario format: one input line per line. Lines starting with {@code #} are comments.
 * {@code @today yyyy-MM-dd} moves the application clock to that day before the next input
 * is read. Input lines are echoed into the transcript after the prompt.</p>
 *
 * <p>Usage: {@code ScenarioRunner <scenario-dir> <output-dir>}</p>
 */
public final class ScenarioRunner {
    private ScenarioRunner() {
    }

    public static void main(String[] args) throws IOException {
        Path scenarios = Path.of(args[0]);
        Path output = Path.of(args[1]);
        Files.createDirectories(output);
        try (Stream<Path> files = Files.list(scenarios)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".txt")).sorted().toList()) {
                String name = file.getFileName().toString().replace(".txt", ".out");
                Files.writeString(output.resolve(name), run(Files.readAllLines(file, StandardCharsets.UTF_8)),
                        StandardCharsets.UTF_8);
                System.out.println("ran " + file.getFileName());
            }
        }
    }

    static String run(List<String> lines) {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 1));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        Main.run(new ScriptReader(lines, clock, out), out, clock);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** Hands out one line per read call, so directives are applied exactly when the next input is needed. */
    private static final class ScriptReader extends Reader {
        private final Deque<String> lines;
        private final MutableClock clock;
        private final PrintStream echo;
        private String pending = "";
        private int position;

        ScriptReader(List<String> lines, MutableClock clock, PrintStream echo) {
            this.lines = new ArrayDeque<>(lines);
            this.clock = clock;
            this.echo = echo;
        }

        @Override
        public int read(char[] target, int offset, int length) {
            if (position >= pending.length()) {
                String next = nextInput();
                if (next == null) {
                    return -1;
                }
                echo.println(next);
                pending = next + "\n";
                position = 0;
            }
            int count = Math.min(length, pending.length() - position);
            pending.getChars(position, position + count, target, offset);
            position += count;
            return count;
        }

        private String nextInput() {
            while (!lines.isEmpty()) {
                String line = lines.poll();
                if (line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("@today ")) {
                    LocalDate day = LocalDate.parse(line.substring(7).strip());
                    clock.setDay(day);
                    echo.println("[clock moved to " + day + "]");
                    continue;
                }
                return line;
            }
            return null;
        }

        @Override
        public void close() {
        }
    }

    /** A clock whose current day can be changed by the scenario. */
    static final class MutableClock extends Clock {
        private Instant instant;

        MutableClock(LocalDate day) {
            setDay(day);
        }

        void setDay(LocalDate day) {
            instant = day.atTime(12, 0).toInstant(ZoneOffset.UTC);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
