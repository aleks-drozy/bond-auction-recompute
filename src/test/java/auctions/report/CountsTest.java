package auctions.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class CountsTest {

    @Test
    void blockHasSevenAsciiLinesWithTheCountedFigures() {
        LineCounter.Totals totals = LineCounter.count(Path.of("").toAbsolutePath());
        String block = Counts.block(Path.of(""));
        String[] lines = block.split("\n");
        assertEquals(7, lines.length, block);
        assertTrue(lines[0].startsWith("Java lines (non-blank, non-comment, src/main, src/test and tools): "), block);
        assertTrue(lines[0].contains(": " + totals.codeLines() + " in " + totals.files() + " files"), block);
        assertTrue(lines[0].endsWith(" files (cap 3000)"), block);
        // written out in full, so a changed limit fails here; a drill that sets the headroom to 0 changes these lines
        assertEquals(List.of("Drill headroom: 200 lines held back for practice drills",
                "Size slack: 150 lines kept unused for later fixes",
                "Build limit: 2800 lines (cap less drill headroom)",
                "Stop line: 2650 lines (build limit less size slack)"), List.of(lines).subList(1, 5));
        String longestAt = " characters at " + totals.longestLineAt() + " (limit";
        assertTrue(lines[5].startsWith("Longest line: " + totals.longestLine() + longestAt), block);
        String largestIn = " lines in " + totals.largestClassFile() + " (limit";
        assertTrue(lines[6].startsWith("Largest class: " + totals.largestClass() + largestIn), block);
        assertTrue(totals.perFile().stream().anyMatch(f -> f.path().equals("tools/JavaCheck.java")), block);
        for (int i = 0; i < block.length(); i++) {
            assertTrue(block.charAt(i) < 128, "non-ASCII character at index " + i);
        }
        assertFalse(block.contains("\\"), block);
        assertFalse(block.contains("\r"), block);
    }
}
