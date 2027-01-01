package ir.aut.todo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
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
 * Plays a scripted session through the whole program and records what the screen shows.
 *
 * <p>A script is a text file with one typed line per line. Two kinds of line are not
 * typed: {@code # text} is a remark, and {@code @today 2027-01-10} moves the calendar.
 * The transcript shows a typed line after the mark "« ".
 *
 * <p>It only uses {@code Main.createCli}, so the same file runs against the version before
 * the redesign and the one after it. Run as a program, it writes a transcript of every
 * script: {@code ScenarioRunner <script folder> <output folder>}.
 */
final class ScenarioRunner {

    private ScenarioRunner() {
    }

    public static void main(String[] args) throws IOException {
        Path target = Files.createDirectories(Path.of(args[1]));
        for (Path script : scriptsIn(Path.of(args[0]))) {
            Files.writeString(target.resolve(transcriptName(script)), play(script));
        }
    }

    static List<Path> scriptsIn(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.toString().endsWith(".in")).sorted().toList();
        }
    }

    static String transcriptName(Path script) {
        return script.getFileName().toString().replace(".in", ".expected");
    }

    static String play(Path script) throws IOException {
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(screen, true, StandardCharsets.UTF_8);
        Calendar calendar = new Calendar();
        Keyboard keyboard = new Keyboard(Files.readAllLines(script), calendar, output);
        Main.createCli(keyboard, output, calendar).run();
        return screen.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
    }

    /** Hands over one line at a time, so remarks and dates take effect at the right moment. */
    private static final class Keyboard extends InputStream {

        private final Deque<String> script;
        private final Calendar calendar;
        private final PrintStream output;
        private InputStream line = InputStream.nullInputStream();

        Keyboard(List<String> script, Calendar calendar, PrintStream output) {
            this.script = new ArrayDeque<>(script);
            this.calendar = calendar;
            this.output = output;
        }

        @Override
        public int read() throws IOException {
            byte[] one = new byte[1];
            return read(one, 0, 1) < 0 ? -1 : one[0] & 0xFF;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int count = line.read(buffer, offset, length);
            if (count > 0) {
                return count;
            }
            while (!script.isEmpty()) {
                String next = script.poll();
                if (next.startsWith("#")) {
                    output.println("\n" + next);
                } else if (next.startsWith("@today ")) {
                    calendar.today = LocalDate.parse(next.substring("@today ".length()));
                    output.println("\n" + next);
                } else {
                    output.println("« " + next);
                    line = new ByteArrayInputStream((next + "\n").getBytes(StandardCharsets.UTF_8));
                    return line.read(buffer, offset, length);
                }
            }
            return -1;
        }
    }

    /** A clock that shows whatever day the script says. */
    private static final class Calendar extends Clock {

        private LocalDate today = LocalDate.of(2027, 1, 10);

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Instant instant() {
            return today.atStartOfDay(ZoneOffset.UTC).toInstant();
        }
    }
}
