package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** One case per command and exit code, each against text written out here. */
class MainTest {

    private static final Path REPO = Path.of("");

    /** The exit code, then each printed line. */
    private static List<Object> run(Path root, String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(args, root, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return List.of(code, bytes.toString(StandardCharsets.UTF_8).lines().toList());
    }

    @Test
    void demoWithOrWithoutItsNamePrintsTheSkeletonLineAndExitsZero() {
        List<Object> expected = List.of(0, List.of("Bond Auction Recompute skeleton: build and demo wiring only."));
        assertEquals(expected, run(REPO, "demo"));
        assertEquals(expected, run(REPO));
    }

    @Test
    void countsPrintsSevenLinesWithTheStopLineAndExitsZero() {
        List<Object> got = run(REPO, "counts");
        List<?> lines = (List<?>) got.get(1);
        assertEquals(List.of(0, 7, "Stop line: 2650 lines (build limit less size slack)"),
                List.of(got.get(0), lines.size(), lines.get(4)));
        String first = "Java lines (non-blank, non-comment, src/main, src/test and tools): ";
        assertTrue(lines.get(0).toString().startsWith(first) && lines.get(0).toString().endsWith(" (cap 3000)"));
    }

    @Test
    void countsOnAFolderWithNoSourceTreeExitsTwo() throws IOException {
        List<Object> got = run(Files.createDirectories(Path.of("target", "main-tests", "no-sources")), "counts");
        String line = ((List<?>) got.get(1)).get(0).toString();
        assertEquals(2, got.get(0));
        assertTrue(line.startsWith("counts: cannot read Java sources under "), line);
        assertTrue(line.endsWith("/tools (run it from the repo root)"), line);
    }

    @Test
    void anUnknownCommandIsBadUsageAndExitsTwo() {
        assertEquals(List.of(2, List.of("usage: [demo] | counts")), run(REPO, "nonsense"));
    }
}
