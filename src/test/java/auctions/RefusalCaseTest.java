package auctions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import auctions.data.AuctionCsvReader;
import auctions.data.InputException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * The reader's line refusals as data (docs/FORMAT.md section 2, criterion 13). Each folder under
 * src/test/resources/bad/ holds an auctions.csv, a malformed copy of a few real rows, and a refusal.txt holding the one
 * line its refusal prints: the file name, the line and the message. Adding a folder adds a test with no Java change.
 * The whole-file refusals are made under target/ by AuctionCsvReaderTest, because .gitattributes would normalise them.
 */
class RefusalCaseTest {

    private static final Path BAD = Path.of("src", "test", "resources", "bad");

    @TestFactory
    List<DynamicTest> everyFolderIsRefusedAtItsLineWithItsMessage() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        try (Stream<Path> folders = Files.list(BAD)) {
            for (Path folder : folders.filter(Files::isDirectory).sorted().toList()) {
                tests.add(dynamicTest(folder.getFileName().toString(), () -> {
                    String expected = Files.readString(folder.resolve("refusal.txt"), UTF_8).strip();
                    Path csv = folder.resolve("auctions.csv");
                    InputException e = assertThrows(InputException.class, () -> AuctionCsvReader.read(csv));
                    assertEquals(expected, e.file() + " line " + e.line() + ": " + e.getMessage());
                }));
            }
        }
        assertTrue(tests.size() >= 15, "only " + tests.size() + " folders under " + BAD);
        return tests;
    }
}
