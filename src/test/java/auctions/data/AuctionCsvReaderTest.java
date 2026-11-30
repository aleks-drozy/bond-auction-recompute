package auctions.data;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.exact.Fraction;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * The reader: the accepted shapes and the whole-file refusals, whose files are made under target/ because
 * .gitattributes would normalise them in a committed folder. All rows are made up. The line refusals of
 * docs/FORMAT.md section 2 belong to RefusalCaseTest and its folders under src/test/resources/bad/.
 */
class AuctionCsvReaderTest {

    private static final String ROW = "Note,10-Year,2030-05-08,2030-05-15,2040-05-15,2030-05-15,2030-11-15,Normal,"
            + "4.125000,4.2100,99.312345,0.0000000000,null,No,No,No,Semi-Annual,No,null";
    private static final String REOPENING = "Bond,29-Year 10-Month,2030-07-09,2030-07-15,2060-05-15,2030-05-15,"
            + "2030-11-15,Long,4.750000,null,null,9.6093700000,0.96094,Yes,No,No,Semi-Annual,Yes,2030-05-17";

    /** Writes the bytes to target/reader-tests/folder/name, made fresh by each run and never committed. */
    private static Path write(String folder, String name, byte[] bytes) throws IOException {
        Path dir = Files.createDirectories(Path.of("target", "reader-tests", folder));
        return Files.write(dir.resolve(name), bytes);
    }

    private static Path write(String folder, String text) throws IOException {
        return write(folder, "auctions.csv", text.getBytes(UTF_8));
    }

    /** The header, then each row on its own line, each line ending in a line feed. */
    private static String file(String... rows) {
        return AuctionCsvReader.HEADER + "\n" + String.join("\n", rows) + (rows.length == 0 ? "" : "\n");
    }

    /** ROW with one field replaced. */
    private static String with(int field, String value) {
        String[] f = ROW.split(",", -1);
        f[field] = value;
        return String.join(",", f);
    }

    private static String refusal(Path path) {
        return assertThrows(InputException.class, () -> AuctionCsvReader.read(path)).refusalLine();
    }

    @Test
    void aNewIssueIsReadWithItsLineAndTypedValues() throws IOException {
        Auction a = AuctionCsvReader.read(write("new-issue", file(ROW))).get(0);
        assertEquals(2, a.line());
        assertEquals("2030-05-08 10-Year 2030-05-15", a.key());
        assertEquals(List.of(LocalDate.of(2030, 5, 8), LocalDate.of(2030, 5, 15), LocalDate.of(2040, 5, 15),
                LocalDate.of(2030, 5, 15)), List.of(a.auctionDate(), a.issueDate(), a.maturityDate(), a.datedDate()));
        assertEquals(Fraction.of(33, 8), a.coupon());
        assertEquals(Optional.of(Fraction.of(421, 100)), a.highYield());
        assertEquals(Optional.of(new BigDecimal("99.312345")), a.price());
        assertEquals(10, a.accruedPer1000().orElseThrow().scale());
        assertFalse(a.isReopening());
        assertTrue(a.normalFirstPeriod());
    }

    @Test
    void aReopeningWithNoPublishedYieldOrPriceKeepsItsStringsAsPublished() throws IOException {
        List<Auction> read = AuctionCsvReader.read(write("reopening", file(ROW, REOPENING)));
        Auction a = read.get(1);
        assertEquals(3, a.line());
        assertEquals(Optional.empty(), a.highYield());
        assertEquals(Optional.empty(), a.price());
        assertEquals("9.6093700000", a.accruedIntPer1000());
        assertEquals(0, new BigDecimal("9.60937").compareTo(a.accruedPer1000().orElseThrow()));
        assertEquals("2030-05-17", a.originalIssueDate());
        assertTrue(a.isReopening());
        assertFalse(a.normalFirstPeriod());
    }

    @Test
    void valuesAtEachLimitAndAFileWithOnlyTheHeaderAreRead() throws IOException {
        // a 20-character decimal with 12 places; the issue one day after the auction and the maturity exactly 31
        // years after the issue; a maturity exactly 6 months after the issue; the longest term
        String edges = file(with(9, "1234567.123456789012"),
                with(2, "2030-05-14").replace("2040-05-15", "2061-05-15"),
                with(2, "2030-05-13").replace("2040-05-15", "2030-11-15"), with(1, "99-Year 11-Month"));
        assertEquals(4, AuctionCsvReader.read(write("edges", edges)).size());
        assertEquals(List.of(), AuctionCsvReader.read(write("header-only", file())));
    }

    @Test
    void fiveThousandRowsAreReadAndOneMoreIsRefusedAtItsLine() throws IOException {
        StringBuilder text = new StringBuilder(file());
        for (int i = 0; i < AuctionCsvReader.MAX_ROWS; i++) {
            text.append(with(2, LocalDate.of(2010, 1, 1).plusDays(i).toString())).append('\n');
        }
        assertEquals(5000, AuctionCsvReader.read(write("rows", text.toString())).size());
        Path over = write("rows-over", text + with(2, "2001-01-01") + "\n");
        assertEquals("auctions.csv line 5002: more than 5000 data rows", refusal(over));
    }

    @Test
    void aFileAtTheSizeLimitPassesTheSizeCheckAndOneByteMoreIsRefusedAsAWhole() throws IOException {
        String full = "x".repeat(AuctionCsvReader.MAX_BYTES - 1) + "\n";
        Path path = write("size", full);
        assertEquals(2_097_152, Files.size(path));
        assertTrue(refusal(path).startsWith("auctions.csv line 1: line 1 is not the header"));
        assertEquals("auctions.csv line 0: the file is larger than 2097152 bytes", refusal(write("over", full + "x")));
    }

    @Test
    void aSymbolicLinkIsRefusedAsAWholeOrWhereNoneCanBeMadeAFolderIs() throws IOException {
        Path real = write("link", "real.csv", file(ROW).getBytes(UTF_8));
        Path link = real.resolveSibling("auctions.csv");
        Files.deleteIfExists(link);
        try {
            Files.createSymbolicLink(link, real.getFileName());
        } catch (IOException | UnsupportedOperationException noLinks) {
            // Windows without developer mode cannot make a link. The folder check stands in; this test never skips.
            Path folder = Files.createDirectories(link.resolveSibling("folder").resolve("auctions.csv"));
            assertEquals("auctions.csv line 0: not a regular file", refusal(folder));
            return;
        }
        assertEquals("auctions.csv line 0: the path is a symbolic link, which is not followed", refusal(link));
        assertEquals(1, AuctionCsvReader.read(real).size());
    }

    @Test
    void aFolderOrAMissingFileIsRefusedAsAWhole() throws IOException {
        Path folder = Files.createDirectories(Path.of("target", "reader-tests", "folder", "auctions.csv"));
        assertEquals("auctions.csv line 0: not a regular file", refusal(folder));
        Path missing = Path.of("target", "reader-tests", "missing", "auctions.csv");
        assertEquals("auctions.csv line 0: no such file", refusal(missing));
        // a name is shown in printable ASCII, as a field value is
        Path named = missing.resolveSibling("n" + (char) 0xF6 + "te.csv");
        assertEquals("n?te.csv line 0: no such file", refusal(named));
    }

    @Test
    void aByteOrderMarkACarriageReturnOrAByteAbove127IsRefusedAsAWhole() throws IOException {
        // ISO 8859-1 writes each char below 256 as one byte, so these three chars are the bytes EF BB BF
        String mark = "" + (char) 0xEF + (char) 0xBB + (char) 0xBF;
        assertEquals("auctions.csv line 0: the file starts with a byte order mark",
                refusal(write("bom", "auctions.csv", (mark + file(ROW)).getBytes(ISO_8859_1))));
        int headerEnd = AuctionCsvReader.HEADER.length() + 1;
        assertEquals("auctions.csv line 0: the file holds a carriage return at byte " + headerEnd,
                refusal(write("cr", file(ROW).replace("\n", "\r\n"))));
        assertEquals("auctions.csv line 0: the file holds a byte above 127 at byte " + (headerEnd + 2),
                refusal(write("non-ascii", file(ROW.replace("Note", "N" + (char) 0xF6 + "te")))));
    }
}
