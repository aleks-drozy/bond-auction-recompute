package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import auctions.report.LineCounter;

/** The size limits: 3,000 Java lines less the drill headroom and the size slack, 120 a line, 200 a class. */
class StructureTest {

    @Test
    void theRepoIsInsideAllThreeLimits() {
        assertEquals(3000, LineCounter.MAX_TOTAL_LINES);
        assertEquals(120, LineCounter.MAX_LINE_LENGTH);
        assertEquals(200, LineCounter.MAX_CLASS_LINES);
        assertEquals(150, LineCounter.SIZE_SLACK);
        LineCounter.Totals t = LineCounter.count(Path.of(""));
        assertTrue(t.files() > 0, "no Java files were counted");
        int stopLine = LineCounter.MAX_TOTAL_LINES - LineCounter.DRILL_HEADROOM - LineCounter.SIZE_SLACK;
        assertTrue(t.codeLines() <= stopLine, t.codeLines() + " Java lines in all, stop line " + stopLine);
        assertTrue(t.longestLine() <= LineCounter.MAX_LINE_LENGTH, "a line of " + t.longestLine() + " characters at "
                + t.longestLineAt());
        assertTrue(t.largestClass() <= LineCounter.MAX_CLASS_LINES, "a class of " + t.largestClass() + " lines in "
                + t.largestClassFile());
    }
}
