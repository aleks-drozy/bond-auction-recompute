package auctions.data;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reads data/auctions-fixed-rate.csv, or a file in the same format, by the rules of docs/FORMAT.md sections 1 and 2.
 * The whole file is checked first: a regular file that is not a symbolic link, at most 2,097,152 bytes, with no byte
 * order mark, no carriage return and no byte above 127. Then line 1 must be the header, every later line a data line
 * with a key no earlier line has, and the file must end with a line feed. The first rule broken refuses the file.
 */
public final class AuctionCsvReader {

    public static final int MAX_BYTES = 2_097_152;
    public static final int MAX_ROWS = 5_000;
    /** Line 1 of every file: the 19 column names of docs/FORMAT.md section 1, comma separated. */
    public static final String HEADER = String.join(",", RowRules.COLUMNS);

    private AuctionCsvReader() {
    }

    /** Every data line of the file as an Auction, in file order, or an InputException naming the file and line. */
    public static List<Auction> read(Path path) {
        String file = RowRules.shown(String.valueOf(path.getFileName()));
        String text = text(path);
        if (text.isEmpty()) {
            throw new InputException(file, 1, "the file is empty; line 1 must be the header");
        }
        List<Auction> auctions = new ArrayList<>();
        Map<String, Integer> keyLines = new TreeMap<>();
        int number = 0;
        int start = 0;
        while (start < text.length()) {
            number++;
            int end = text.indexOf('\n', start);
            if (end < 0) {
                throw new InputException(file, number, "the last line has no line feed after it");
            }
            String line = text.substring(start, end);
            start = end + 1;
            if (number == 1) {
                if (!line.equals(HEADER)) {
                    throw new InputException(file, 1, "line 1 is not the header of the " + RowRules.COLUMNS.size()
                            + " column names in docs/FORMAT.md");
                }
                continue;
            }
            if (number > MAX_ROWS + 1) {
                throw new InputException(file, number, "more than " + MAX_ROWS + " data rows");
            }
            Auction auction = RowRules.auction(file, number, line);
            Integer earlier = keyLines.putIfAbsent(auction.key(), number);
            if (earlier != null) {
                throw new InputException(file, number, "the key " + auction.key() + " is used already at line "
                        + earlier);
            }
            auctions.add(auction);
        }
        return List.copyOf(auctions);
    }

    /**
     * The whole text of a file, under the whole-file rules above. The example command reads its case files with it.
     * The name is shown as the field values are, so a refusal line stays one line of printable ASCII.
     */
    public static String text(Path path) {
        String file = RowRules.shown(String.valueOf(path.getFileName()));
        byte[] bytes = bytes(path, file);
        checkBytes(file, bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /** The whole file, read only after the checks that need no reading: no link, a regular file, not too large. */
    private static byte[] bytes(Path path, String file) {
        if (Files.isSymbolicLink(path)) {
            throw new InputException(file, 0, "the path is a symbolic link, which is not followed");
        }
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            String why = Files.exists(path, LinkOption.NOFOLLOW_LINKS) ? "not a regular file" : "no such file";
            throw new InputException(file, 0, why);
        }
        try {
            if (Files.size(path) > MAX_BYTES) {
                throw tooLarge(file);
            }
            // reading at most one byte past the limit also catches a file that grew after the size check
            try (InputStream in = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
                byte[] bytes = in.readNBytes(MAX_BYTES + 1);
                if (bytes.length > MAX_BYTES) {
                    throw tooLarge(file);
                }
                return bytes;
            }
        } catch (IOException e) {
            throw new InputException(file, 0, "the file cannot be read");
        }
    }

    private static InputException tooLarge(String file) {
        return new InputException(file, 0, "the file is larger than " + MAX_BYTES + " bytes");
    }

    /** The byte-level refusals. Positions are counted from 1, the first byte of the file. */
    private static void checkBytes(String file, byte[] bytes) {
        if (bytes.length >= 3 && bytes[0] == (byte) 0xEF && bytes[1] == (byte) 0xBB && bytes[2] == (byte) 0xBF) {
            throw new InputException(file, 0, "the file starts with a byte order mark");
        }
        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] == '\r') {
                throw new InputException(file, 0, "the file holds a carriage return at byte " + (i + 1));
            }
            // a Java byte is signed, so a byte above 127 reads as a negative number
            if (bytes[i] < 0) {
                throw new InputException(file, 0, "the file holds a byte above 127 at byte " + (i + 1));
            }
        }
    }
}
