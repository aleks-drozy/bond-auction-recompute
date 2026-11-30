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
 * The README's sample block, between its sample:start and sample:end markers, and the result sentence under it are
 * what sample prints now, and docs/NUMBERS.md is what counts prints now, so a figure that drifts fails the build.
 * Carriage returns and path separators are normalised. Above the first "## " heading the README keeps the disclaimer
 * and the role line.
 */
class ReadmeBlocksTest {

    @Test
    void theReadmeSampleAndDocsNumbersAreWhatTheCommandsPrintNow() throws IOException {
        String sample = String.join("\n", MainTest.lines(Path.of(""), "sample"));
        // the blank line between the block and the result sentence is where the fence and the end marker go
        String end = "\n```\n<!-- sample:end -->\n\n";
        String block = "<!-- sample:start -->\n```text\n" + sample.replaceFirst("\n\n", end);
        String readme = normal(Files.readString(Path.of("README.md"), UTF_8));
        assertTrue(readme.contains("\n\n" + block + "\n\n"), "no block:\n" + block);
        String screen = readme.split("\n## ", 2)[0];
        assertTrue(screen.contains("not a live feed.") && screen.contains("\n\nCommissioned by "), screen);
        assertEquals(normal(Numbers.page(Path.of(""))), normal(Files.readString(Path.of("docs", "NUMBERS.md"),
                UTF_8)));
    }

    private static String normal(String text) {
        return text.replace("\r", "").replace('\\', '/');
    }
}
