package ir.aut.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Checks which package may use which, by reading the import lines.
 */
class ArchitectureTest {

    private static final Path SOURCES = Path.of("src/main/java/ir/aut/todo");
    private static final Pattern OWN_IMPORT =
            Pattern.compile("^import ir\\.aut\\.todo\\.([a-z.]+)\\.[A-Z]");

    /** Each package with the other packages it may use. Main is left out: it uses all. */
    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "model", Set.of(),
            "repository", Set.of("model"),
            "repository.memory", Set.of("model", "repository"),
            "service", Set.of("model", "repository"),
            "security", Set.of("model", "service"),
            "cli", Set.of("model", "service"));

    static Set<String> packages() {
        return ALLOWED.keySet();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("packages")
    @DisplayName("Layers: a package uses only the ones below it")
    void packageUsesOnlyWhatItMay(String name) throws IOException {
        try (Stream<Path> files = Files.list(SOURCES.resolve(name.replace('.', '/')))) {
            List<Path> sources = files.filter(f -> f.toString().endsWith(".java")).toList();
            assertFalse(sources.isEmpty());
            for (Path source : sources) {
                List<String> forbidden = Files.readAllLines(source).stream()
                        .map(OWN_IMPORT::matcher)
                        .filter(Matcher::find)
                        .map(match -> match.group(1))
                        .filter(used -> !ALLOWED.get(name).contains(used))
                        .toList();
                assertEquals(List.of(), forbidden, source + " uses a package it may not");
            }
        }
    }
}
