package ir.aut.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Checks each user story from the keyboard to the screen.
 *
 * <p>The expected transcripts were read through against the brief. Up to the tag v2-layered
 * they were the ones recorded from the initial version; the screens that came after it
 * changed the way through the menu, but not the answers of stories 1 to 12.
 */
class ScenarioTest {

    private static final Path SCENARIOS = Path.of("src/test/resources/scenarios");

    static Stream<Path> scripts() throws IOException {
        return ScenarioRunner.scriptsIn(SCENARIOS).stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scripts")
    void theScreenShowsWhatTheStoryAsksFor(Path script) throws IOException {
        String expected = Files.readString(
                SCENARIOS.resolve(ScenarioRunner.transcriptName(script)));
        assertEquals(expected, ScenarioRunner.play(script));
    }
}
