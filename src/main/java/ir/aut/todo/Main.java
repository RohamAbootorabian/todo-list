package ir.aut.todo;

import ir.aut.todo.cli.TodoCli;
import ir.aut.todo.service.TodoService;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/**
 * Builds the program and starts it.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // UTF-8 no matter what the terminal's default is, because names and titles may be Persian.
        PrintStream screen = new PrintStream(
                new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        createCli(System.in, screen, Clock.systemDefaultZone()).run();
    }

    /** Connects the parts. The clock is a parameter so that a test can choose the date. */
    static TodoCli createCli(InputStream input, PrintStream output, Clock clock) {
        return new TodoCli(new TodoService(clock), input, output);
    }
}
