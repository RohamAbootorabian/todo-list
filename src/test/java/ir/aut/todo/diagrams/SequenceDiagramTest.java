package ir.aut.todo.diagrams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SequenceDiagramTest {

    private static final Path DIAGRAM = Path.of("docs/diagrams/06-sequence-diagram.puml");
    private static final Pattern CALL =
            Pattern.compile("(?m)^ *\\w+ -> (\\w+) : (\\w+)\\((.*)\\)$");
    private static final Map<String, String> PACKAGES = Map.of(
            "ListMenu", "cli", "AccountService", "service", "TaskListService", "service",
            "Session", "service", "TaskListRepository", "repository",
            "TaskCounts", "repository");

    @Test
    @DisplayName("The sequence diagram only calls methods that exist")
    void calledMethodsExist() throws IOException, ClassNotFoundException {
        List<MatchResult> calls = CALL.matcher(Files.readString(DIAGRAM)).results().toList();
        assertEquals(8, calls.size());
        for (MatchResult call : calls) {
            Class<?> receiver = Class.forName("ir.aut.todo."
                    + PACKAGES.get(call.group(1)) + "." + call.group(1));
            int arguments = call.group(3).isEmpty() ? 0 : call.group(3).split(",").length;
            assertTrue(Arrays.stream(receiver.getDeclaredMethods())
                    .anyMatch(method -> isCalled(method, call.group(2), arguments)), call.group());
        }
    }

    private static boolean isCalled(Method method, String name, int arguments) {
        return method.getName().equals(name) && method.getParameterCount() == arguments;
    }
}
