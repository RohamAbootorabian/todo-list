package ir.aut.todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * The keyboard and the screen. Nothing else in the program reads or writes them.
 */
public final class Console {

    private final BufferedReader input;
    private final PrintStream output;

    public Console(InputStream input, PrintStream output) {
        this.input = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        this.output = output;
    }

    void show(String line) {
        output.println(line);
    }

    /**
     * Asks a question and waits for one line.
     *
     * @param question what to ask
     * @return the line exactly as typed
     * @throws EndOfInput if there is nothing left to read
     */
    String ask(String question) {
        output.print(question + ": ");
        output.flush();
        try {
            String line = input.readLine();
            if (line == null) {
                throw new EndOfInput();
            }
            return line;
        } catch (IOException cause) {
            throw new UncheckedIOException(cause);
        }
    }

    /** Signals that there is nothing left to read. */
    static final class EndOfInput extends RuntimeException {
    }
}
