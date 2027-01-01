package ir.aut.todo.diagrams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Compares the class diagrams with the compiled classes: every drawn class exists and has
 * exactly the drawn members, every constructor dependency has an arrow, every implemented
 * interface has its dashed line, and no class of the drawn packages is missing.
 */
class ClassDiagramTest {

    private static final Path DIAGRAMS = Path.of("docs/diagrams");
    private static final Path SOURCES = Path.of("src/main/java");
    /** Helpers of the value objects, which carry no meaning of their own. */
    private static final Set<String> NOT_DRAWN = Set.of("PersianDigits", "TrimmedText");
    private static final Pattern BLOCK = Pattern.compile(
            "(?m)^ *(?:class|interface|enum|abstract class) (\\w+)[^{\\n]*\\{\\n(.*?)^ *\\}",
            Pattern.DOTALL);

    @ParameterizedTest(name = "{0} shows the members the code has")
    @ValueSource(strings = {"00-domain-model", "01-class-diagram", "01b-class-diagram-cli",
            "01c-class-diagram-implementations"})
    void membersMatch(String diagram) throws IOException, ClassNotFoundException {
        Map<String, Set<String>> drawn = drawnClasses(diagram);
        assertFalse(drawn.isEmpty());
        for (Map.Entry<String, Set<String>> entry : drawn.entrySet()) {
            assertEquals(ClassText.membersOf(load(entry.getKey())), entry.getValue(),
                    entry.getKey() + " in " + diagram);
        }
    }

    @ParameterizedTest(name = "{0} has an arrow for every dependency")
    @ValueSource(strings = {"01-class-diagram", "01b-class-diagram-cli",
            "01c-class-diagram-implementations"})
    void dependenciesHaveArrows(String diagram) throws IOException, ClassNotFoundException {
        String text = read(diagram);
        for (String name : drawnClasses(diagram).keySet()) {
            Class<?> type = load(name);
            if (!type.isRecord()) {
                for (String needed : ClassText.dependenciesOf(type)) {
                    assertTrue(hasLine(text, name, "-[a-z]*->", needed),
                            diagram + ": no arrow " + name + " --> " + needed);
                }
            }
            for (Class<?> implemented : type.getInterfaces()) {
                assertTrue(hasLine(text, name, "\\.[a-z]*\\.\\|>", implemented.getSimpleName()),
                        diagram + ": no line " + name + " ..|> " + implemented.getSimpleName());
            }
        }
    }

    @ParameterizedTest(name = "every type of package {0} is drawn")
    @ValueSource(strings = {"model", "service", "repository", "repository/memory", "security",
            "cli"})
    void noClassIsMissing(String folder) throws IOException {
        String all = read("00-domain-model") + read("01-class-diagram")
                + read("01b-class-diagram-cli") + read("01c-class-diagram-implementations");
        try (Stream<Path> files = Files.list(SOURCES.resolve("ir/aut/todo").resolve(folder))) {
            Set<String> missing = files.map(file -> file.getFileName().toString())
                    .filter(file -> file.endsWith(".java"))
                    .map(file -> file.replace(".java", ""))
                    .filter(name -> !NOT_DRAWN.contains(name))
                    .filter(name -> !Pattern.compile("(?m)^ *(class|interface|enum) " + name + "\\b")
                            .matcher(all).find())
                    .collect(Collectors.toCollection(TreeSet::new));
            assertEquals(Set.of(), missing);
        }
    }

    private static boolean hasLine(String text, String from, String arrow, String to) {
        return Pattern.compile("(?m)^" + from + " (\"[^\"]*\" )?" + arrow + " (\"[^\"]*\" )?"
                + to + "\\b").matcher(text).find();
    }

    private static Map<String, Set<String>> drawnClasses(String diagram) throws IOException {
        Map<String, Set<String>> classes = new TreeMap<>();
        Matcher block = BLOCK.matcher(read(diagram));
        while (block.find()) {
            classes.put(block.group(1), Arrays.stream(block.group(2).split("\n"))
                    .map(String::strip).filter(line -> !line.isEmpty())
                    .collect(Collectors.toCollection(TreeSet::new)));
        }
        return classes;
    }

    private static String read(String diagram) throws IOException {
        return Files.readString(DIAGRAMS.resolve(diagram + ".puml"));
    }

    private static Class<?> load(String simpleName) throws IOException, ClassNotFoundException {
        try (Stream<Path> files = Files.walk(SOURCES)) {
            Path source = files.filter(f -> f.endsWith(simpleName + ".java")).findFirst()
                    .orElseThrow(() -> new AssertionError("No such class: " + simpleName));
            return Class.forName(SOURCES.relativize(source).toString()
                    .replace(".java", "").replace('/', '.'));
        }
    }
}
