package auctions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.report.Numbers;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * The result sentence in the README is the one the demo prints now, on a line of its own, and docs/NUMBERS.md is what
 * counts prints now, so a figure that drifts fails the build. Carriage returns and path separators are normalised.
 * Above the first "## " heading the README keeps the disclaimer and the role line. The README's sample block and the
 * rest of its first-screen checks wait for the trace printer (DECISIONS.md).
 */
class ReadmeBlocksTest {

    @Test
    void theReadmeResultSentenceAndDocsNumbersAreWhatTheCommandsPrintNow() throws IOException {
        String result = MainTest.lines(Path.of("")).get(0);
        String readme = normal(Files.readString(Path.of("README.md"), UTF_8));
        assertTrue(readme.contains("\n\n" + result + "\n\n"), "not in the README:\n" + result);
        String screen = readme.split("\n## ", 2)[0];
        assertTrue(screen.contains("not a live feed.") && screen.contains("\n\nCommissioned by "), screen);
        assertEquals(normal(Numbers.page(Path.of(""))), normal(Files.readString(Path.of("docs", "NUMBERS.md"),
                UTF_8)));
    }

    private static String normal(String text) {
        return text.replace("\r", "").replace('\\', '/');
    }
}
