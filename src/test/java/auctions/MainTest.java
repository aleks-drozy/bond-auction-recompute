package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.data.AuctionCsvReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** One case per command and exit code, each against text written out here. Every command prints ASCII only. */
class MainTest {

    private static final Path REPO = Path.of("");
    private static final List<String> USAGE = List.of("usage: [demo] | check [csv] | example II.D | sample | counts");

    /** The exit code, then each printed line. */
    private static List<Object> run(Path root, String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(args, root, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        String text = bytes.toString(StandardCharsets.UTF_8);
        // decoded from UTF-8, so a byte above 127 shows as a character above 127
        assertTrue(text.endsWith("\n") && text.chars().allMatch(c -> c < 128), text);
        return List.of(code, text.lines().toList());
    }

    /** The printed lines of a command that exits 0. */
    static List<String> lines(Path root, String... args) {
        List<Object> got = run(root, args);
        assertEquals(0, got.get(0), got.toString());
        return ((List<?>) got.get(1)).stream().map(String::valueOf).toList();
    }

    @Test
    void demoPrintsTheSampleThenTheDisclaimerAndTheHintAndSampleStopsAfterTheResultSentence() {
        List<String> demo = lines(REPO, "demo");
        assertEquals(demo, lines(REPO));
        assertEquals(20, demo.size(), String.join("\n", demo));
        assertTrue(demo.get(0).startsWith("29-Year 10-Month bond, reopening, auctioned 2026-10-08, "), demo.get(0));
        assertEquals(List.of("  P     ", "  P     ", ""), List.of(demo.get(12).substring(0, 8),
                demo.get(13).substring(0, 8), demo.get(15)));
        assertTrue(demo.get(16).startsWith("Of ") && demo.get(16).contains(" auctions priced from "), demo.get(16));
        assertEquals(List.of("", "No link to the US Treasury or its Fiscal Data service, and no investment advice. It"
                + " reads a dated copy of public auction results, not a live feed.", "more: example II.D, check"),
                demo.subList(17, 20));
        assertEquals(demo.subList(0, 17), lines(REPO, "sample"));
    }

    @Test
    void exampleIIDPrintsTheWorkedExampleAndAnyOtherNameIsBadUsage() {
        List<String> example = lines(REPO, "example", "II.D");
        assertEquals(List.of(15, "Worked example II.D: 9.50% note, interest from 1985-11-15, issued 1985-11-29, due"
                + " 1995-11-15"), List.of(example.size(), example.get(0)));
        for (String name : List.of("II.Z", "oracle", "../data")) {
            assertEquals(List.of(2, USAGE), run(REPO, "example", name));
        }
    }

    @Test
    void checkPrintsTheClassTotalsAndTheResultSentenceAndARefusedFileExitsTwo() {
        List<String> check = lines(REPO, "check");
        assertEquals(List.of(18, "Price per 100:", "Accrued interest per $1,000:", lines(REPO).get(16)),
                List.of(check.size(), check.get(0), check.get(9), check.get(17)));
        assertEquals(check, lines(REPO, "check", "data/auctions-fixed-rate.csv"));
        assertEquals(List.of(2, List.of("auctions.csv line 1: line 1 is not the header of the 19 column names in"
                + " docs/FORMAT.md")), run(REPO, "check", "src/test/resources/bad/header-renamed/auctions.csv"));
        assertEquals(List.of(2, List.of("check: the file name is not a valid path here")), run(REPO, "check", "a\0b"));
    }

    @Test
    void checkOnAFileWithNoDataRowPrintsZeroTotalsAndSaysNoPriceIsComparedAtSixPlaces() throws IOException {
        Path file = Files.createDirectories(Path.of("target", "main-tests")).resolve("header-only.csv");
        Files.writeString(file, AuctionCsvReader.HEADER + "\n", StandardCharsets.UTF_8);
        List<String> check = lines(REPO, "check", file.toString());
        assertEquals(List.of("     0  ONCE (matches rounded once)", "No price in this file is compared at six places."),
                List.of(check.get(3), check.get(17)));
    }

    @Test
    void countsPrintsDocsNumbersWithTheStopLineAndExitsZero() {
        List<String> counts = lines(REPO, "counts");
        assertEquals(List.of("# Numbers", "Stop line: 3000 lines (build limit less size slack)"),
                List.of(counts.get(0), counts.get(9)));
        assertTrue(counts.get(5).startsWith("Java lines (non-blank, non-comment, src/main, src/test and tools): ")
                && counts.get(5).endsWith(" (cap 3350)"), counts.get(5));
    }

    @Test
    void countsOnAFolderWithNoSourceTreeAndAnUnknownCommandExitTwo() throws IOException {
        List<Object> got = run(Files.createDirectories(Path.of("target", "main-tests", "no-sources")), "counts");
        String line = ((List<?>) got.get(1)).get(0).toString();
        assertEquals(2, got.get(0));
        assertTrue(line.startsWith("counts: cannot read Java sources under "), line);
        assertTrue(line.endsWith("/tools (run it from the repo root)"), line);
        for (String[] args : List.of(new String[] {"nonsense"}, new String[] {"example"}, new String[] {"demo", "x"},
                new String[] {"sample", "x"})) {
            assertEquals(List.of(2, USAGE), run(REPO, args));
        }
    }
}
