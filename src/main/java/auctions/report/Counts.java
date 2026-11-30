package auctions.report;

import java.nio.file.Path;
import java.util.Locale;

/** The numbers block printed by the counts command. Every figure is computed when it is called. */
public final class Counts {

    private Counts() {
    }

    /** The block for the repo at the given root. A text block ends its lines with a line feed on every system. */
    public static String block(Path repoRoot) {
        LineCounter.Totals t = LineCounter.count(repoRoot);
        int buildLimit = LineCounter.MAX_TOTAL_LINES - LineCounter.DRILL_HEADROOM;
        return String.format(Locale.ROOT, """
                Java lines (non-blank, non-comment, src/main, src/test and tools): %d in %d files (cap %d)
                Drill headroom: %d lines held back for practice drills
                Size slack: %d lines kept unused for later fixes
                Build limit: %d lines (cap less drill headroom)
                Stop line: %d lines (build limit less size slack)
                Longest line: %d characters at %s (limit %d)
                Largest class: %d lines in %s (limit %d)
                """, t.codeLines(), t.files(), LineCounter.MAX_TOTAL_LINES, LineCounter.DRILL_HEADROOM,
                LineCounter.SIZE_SLACK, buildLimit, buildLimit - LineCounter.SIZE_SLACK, t.longestLine(),
                t.longestLineAt(), LineCounter.MAX_LINE_LENGTH, t.largestClass(), t.largestClassFile(),
                LineCounter.MAX_CLASS_LINES);
    }
}
