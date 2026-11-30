package auctions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The golden case reader: which folders under cases/ are cases, and a folder without expected.txt fails. */
class GoldenCasesTest {

    @Test
    void theCasesAreTheEightRequiredOnesAndAFolderWithoutExpectedFails(@TempDir Path root) throws IOException {
        // ScheduleGoldenTest reads table1 and month-end, AccruedInterestGoldenTest table2 and both I.D examples,
        // PriceGoldenTest II.A, II.D and i-zero
        assertEquals(List.of("I.D-1", "I.D-2", "II.A", "II.D", "i-zero", "month-end", "table1", "table2"),
                GoldenCases.names(GoldenCases.ROOT));
        Files.createDirectories(root.resolve("oracle"));
        for (String name : List.of("II.B", "II.C", "made-up")) {
            Files.createDirectories(root.resolve(name));
            Files.writeString(root.resolve(name).resolve("expected.txt"), "days 1\n", UTF_8);
        }
        assertEquals(List.of("made-up"), GoldenCases.names(root));
        Files.createDirectories(root.resolve("no-expected"));
        assertThrows(AssertionError.class, () -> GoldenCases.names(root));
    }
}
