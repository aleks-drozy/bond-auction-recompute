package auctions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import auctions.exact.Fraction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The golden case reader: which folders are cases, how a line is read, and the agree rule of docs/FORMAT.md. */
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

    @Test
    void anAgreeLineIsComparedAtItsPlacesAndALineWithoutAtThePlacesPrinted(@TempDir Path root) throws IOException {
        Path file = root.resolve("expected.txt");
        Files.writeString(file, "# a comment\n\nan 20.8610780353 agree 8\nan 20.8610780353\n", UTF_8);
        List<GoldenCases.Line> lines = GoldenCases.read(file);
        assertEquals(List.of(8, -1), List.of(lines.get(0).agree(), lines.get(1).agree()));
        // 20.861078036 agrees with the printed figure at 8 places, not at the 10 printed
        Map<String, Fraction> tool = Map.of("an", Fraction.of(20_861_078_036L, 1_000_000_000L));
        GoldenCases.assertLine(lines.get(0), tool);
        assertThrows(AssertionError.class, () -> GoldenCases.assertLine(lines.get(1), tool));
        assertThrows(AssertionError.class, () -> GoldenCases.assertLine(lines.get(1), Map.of("an", "1", "n", 1)));
    }
}
