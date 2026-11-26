package auctions.data;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * The committed data file: its SHA-256 and row count equal the figures the conversion printed into docs/SOURCES.md,
 * its header is the one in docs/FORMAT.md, the reader reads every row, and no column or field holds an identifier.
 */
class DataFileTest {

    private static final Path DATA = Path.of("data", "auctions-fixed-rate.csv");
    /** The 9-character identifier shape: 3 digits, 5 digits or capital letters, then a digit. */
    private static final Pattern IDENTIFIER = Pattern.compile("[0-9]{3}[0-9A-Z]{5}[0-9]");

    /** The rest of the first line of the file that starts with the given text, stripped. */
    private static String after(Path file, String start) throws IOException {
        for (String line : Files.readAllLines(file, UTF_8)) {
            if (line.strip().startsWith(start)) {
                return line.strip().substring(start.length());
            }
        }
        throw new AssertionError("no line starting \"" + start + "\" in " + file);
    }

    @Test
    void theHashAndRowCountEqualTheFiguresInSourcesAndTheReaderReadsEveryRow()
            throws IOException, NoSuchAlgorithmException {
        byte[] bytes = Files.readAllBytes(DATA);
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        assertEquals(after(Path.of("docs", "SOURCES.md"), "output sha256 "), hash);
        int rows = Files.readAllLines(DATA, UTF_8).size() - 1;
        assertEquals(after(Path.of("docs", "SOURCES.md"), "rows "), String.valueOf(rows));
        assertEquals(rows, AuctionCsvReader.read(DATA).size());
    }

    @Test
    void theHeaderIsTheOneInFormatAndNoColumnNameHoldsTheIdentifierName() throws IOException {
        String header = Files.readAllLines(DATA, UTF_8).get(0);
        assertEquals("security_type," + after(Path.of("docs", "FORMAT.md"), "security_type,"), header);
        assertEquals(AuctionCsvReader.HEADER, header);
        List<String> names = List.of(header.split(","));
        assertEquals(19, names.size());
        for (String name : names) {
            assertFalse(name.toLowerCase(Locale.ROOT).contains("cusip"), name);
        }
    }

    @Test
    void noWholeFieldHasTheIdentifierShape() throws IOException {
        // matches() tests a whole field; find() would also hit the digits inside a ten-place decimal
        assertTrue(IDENTIFIER.matcher("000AAAAA0").matches());
        assertFalse(IDENTIFIER.matcher("0.2000000000").matches());
        assertTrue(IDENTIFIER.matcher("0.2000000000").find());
        List<String> lines = Files.readAllLines(DATA, UTF_8);
        int fields = 0;
        for (String line : lines) {
            for (String field : line.split(",", -1)) {
                fields++;
                assertFalse(IDENTIFIER.matcher(field).matches(), field);
            }
        }
        assertEquals(19 * lines.size(), fields);
    }
}
