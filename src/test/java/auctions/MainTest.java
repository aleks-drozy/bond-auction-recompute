package auctions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.data.AuctionCsvReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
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
        int code = Main.run(args, root, new PrintStream(bytes, true, UTF_8));
        String text = bytes.toString(UTF_8);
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

    /** The folder target/main-tests/name, to use as a repo root, after the given text is written to a file in it. */
    private static Path rootWith(String name, String file, String text) throws IOException {
        Path root = Path.of("target", "main-tests", name);
        Files.createDirectories(root.resolve(file).getParent());
        Files.writeString(root.resolve(file), text, UTF_8);
        return root;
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
    void aDataFileWithNoHeadlineRecordExitsTwoAndOneWithAReopeningHeadlineStillCountsEveryOrder() throws IOException {
        List<String> data = Files.readAllLines(Path.of("data", "auctions-fixed-rate.csv"), UTF_8);
        Path headerOnly = rootWith("no-headline", "data/auctions-fixed-rate.csv", data.get(0) + "\n");
        for (String command : List.of("demo", "sample")) {
            assertEquals(List.of(2, List.of(command + ": no record in this file qualifies for the headline")),
                    run(headerOnly, command));
        }
        // lines 1692 and 1693 of the data file, the second with its accrued interest not published, so that it cannot
        // be the headline though its price class is WORKED_ORDER; the headline is then the reopening of line 1692, and
        // the result sentence still counts the price that matches only the worked-example order (A11)
        List<String> got = lines(rootWith("reopening", "data/auctions-fixed-rate.csv", data.get(0) + "\n"
                + data.get(1691) + "\n" + data.get(1692).replace(",8.4952400000,", ",null,") + "\n"), "sample");
        assertTrue(got.get(0).startsWith("9-Year 10-Month note, reopening, auctioned 2026-10-07, "), got.get(0));
        assertEquals("Of 2 auctions priced from 2026-10-07 on, 1 match the price rounded once, and 1 more match only"
                + " when the price with interest and the interest are each rounded to six places first.", got.get(16));
    }

    @Test
    void exampleIIDPrintsCasesTraceTxtAndAnyOtherNameIsBadUsage() throws IOException {
        assertEquals(Files.readAllLines(Path.of("cases", "II.D", "trace.txt"), UTF_8), lines(REPO, "example", "II.D"));
        for (String name : List.of("II.Z", "oracle", "../data")) {
            assertEquals(List.of(2, USAGE), run(REPO, "example", name));
        }
    }

    @Test
    void caseFilesTheExampleCannotUseExitTwoWithOneLineThatQuotesNothingFromThem() throws IOException {
        String inputs = Files.readString(Path.of("cases", "II.D", "inputs.txt"), UTF_8);
        String fixed = "example: cases/II.D does not hold the figures the example needs";
        // each case: the text to change in inputs.txt (an empty text changes nothing), what it becomes, the one line of
        // expected.txt, and the line printed. In turn: no coupon line, an escape character after a date, the dated date
        // after the issue date, a maturity the schedule cannot reach, a price with an exponent, one of 21 characters
        List<List<String>> cases = List.of(List.of("coupon 9.50\n", "", "price 1", "inputs.txt line 0: no coupon line"),
                List.of("dated 1985-11-15", "dated 1985-11-15\u001b", "price 1", fixed),
                List.of("dated 1985-11-15", "dated 1985-12-15", "price 1", fixed),
                List.of("maturity 1995", "maturity +999999999", "price 1", fixed),
                List.of("", "", "price 1E+5", fixed), List.of("", "", "price 99." + "0".repeat(18), fixed));
        for (List<String> c : cases) {
            rootWith("bad-case", "cases/II.D/inputs.txt", inputs.replace(c.get(0), c.get(1)));
            Path root = rootWith("bad-case", "cases/II.D/expected.txt", c.get(2) + "\n");
            assertEquals(List.of(2, List.of(c.get(3))), run(root, "example", "II.D"), c.toString());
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
        Files.writeString(file, AuctionCsvReader.HEADER + "\n", UTF_8);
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
        assertEquals(List.of(2, List.of("counts: cannot read Java sources under src and tools (run it from the repo"
                + " root)")), run(Files.createDirectories(Path.of("target", "main-tests", "no-sources")), "counts"));
        for (String[] args : List.of(new String[] {"nonsense"}, new String[] {"example"}, new String[] {"demo", "x"},
                new String[] {"sample", "x"})) {
            assertEquals(List.of(2, USAGE), run(REPO, args));
        }
    }
}
