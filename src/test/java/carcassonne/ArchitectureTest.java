package carcassonne;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Checks that the game logic does not depend on a user interface toolkit, so that other user interfaces than the Swing
 * one can be built on top of it. Only the <code>view</code> package and the main class may use AWT and Swing.
 */
class ArchitectureTest {
    private static final Path SOURCE_ROOT = Path.of("src", "main", "java", "carcassonne");
    private static final List<String> FORBIDDEN_IMPORTS = List.of("import java.awt.", "import javax.swing.", "import javax.imageio.",
            "import carcassonne.view.");

    @ParameterizedTest(name = "carcassonne.{0}", quoteTextArguments = false)
    @ValueSource(strings = {"control", "model", "settings", "util"})
    @DisplayName("The game logic does not import AWT, Swing, or the view package")
    void testNoUserInterfaceImports(String packageName) throws IOException {
        Path packageRoot = SOURCE_ROOT.resolve(packageName);
        assertTrue(Files.isDirectory(packageRoot), "Missing source folder " + packageRoot.toAbsolutePath());
        try (Stream<Path> files = Files.walk(packageRoot)) {
            List<String> violations = files.filter(it -> it.toString().endsWith(".java")).flatMap(ArchitectureTest::forbiddenImports).toList();
            assertTrue(violations.isEmpty(), "User interface dependencies in the game logic:" + System.lineSeparator()
                    + String.join(System.lineSeparator(), violations));
        }
    }

    private static Stream<String> forbiddenImports(Path file) {
        try {
            return Files.readAllLines(file).stream().map(String::strip).filter(line -> FORBIDDEN_IMPORTS.stream().anyMatch(line::startsWith))
                    .map(line -> file + ": " + line);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
