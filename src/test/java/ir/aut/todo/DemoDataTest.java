package ir.aut.todo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemoDataTest {

    @Test
    @DisplayName("Demo: the sample account has two overdue tasks, oldest deadline first")
    void demoAccountHasOverdueTasks() {
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        Main.createCli(
                new ByteArrayInputStream("2\ndemo\ndemo1234\n12\n0\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(screen, true, StandardCharsets.UTF_8),
                Clock.systemUTC(), true).run();

        String shown = screen.toString(StandardCharsets.UTF_8);
        int oldest = shown.indexOf("[2] Submit the");
        int newest = shown.indexOf("[1] Pay the");
        assertTrue(oldest > 0 && newest > oldest);
        assertTrue(!shown.contains("Buy bread") && !shown.contains("Register for the exam"));
    }
}
