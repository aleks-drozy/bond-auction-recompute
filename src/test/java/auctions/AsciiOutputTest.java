package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.report.Numbers;
import auctions.report.SampleOutput;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The output of every Main command is ASCII, byte by byte, and each command reaches its own branch with its own exit
 * code. The sample and counts texts are compared with SampleOutput and Numbers.page(), so this checks the wiring only;
 * ReadmeBlocksTest compares them with README.md and docs/NUMBERS.md.
 */
class AsciiOutputTest {

    /** The exit code, then the arguments. A change that adds a command adds it here. */
    private static final List<List<String>> COMMANDS = List.of(List.of("0"), List.of("0", "demo"),
            List.of("0", "check"), List.of("2", "check", "src/test/resources/bad/header-renamed/auctions.csv"),
            List.of("0", "example", "II.D"), List.of("2", "example", "II.Z"), List.of("0", "sample"),
            List.of("0", "counts"), List.of("2", "no-such-command"), List.of("2", "check", "a\0b"));

    @Test
    void everyCommandPrintsOnlyAsciiAndExitsWithItsCode() {
        List<String> printed = new ArrayList<>();
        for (List<String> command : COMMANDS) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            int code = Main.run(command.subList(1, command.size()).toArray(new String[0]), Path.of(""),
                    new PrintStream(bytes, true, StandardCharsets.UTF_8));
            String text = bytes.toString(StandardCharsets.UTF_8);
            // each byte, not each decoded character, so a byte at or above 128 cannot hide in the decoding
            for (byte b : bytes.toByteArray()) {
                assertTrue(b >= 0, command + ": a byte at or above 128 in " + text);
            }
            assertTrue(text.endsWith("\n") && !text.contains("\r"), command + ": " + text);
            assertEquals(Integer.parseInt(command.get(0)), code, command + ": " + text);
            printed.add(text);
        }
        assertEquals(SampleOutput.block() + "\n" + SampleOutput.result() + "\n", printed.get(6));
        assertEquals(Numbers.page(Path.of("")), printed.get(7));
        assertEquals(List.of(Main.USAGE + "\n", Main.USAGE + "\n"), List.of(printed.get(5), printed.get(8)));
    }
}
