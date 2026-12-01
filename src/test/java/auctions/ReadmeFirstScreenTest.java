package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import auctions.report.SampleOutput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * The first screen of the README, every line above the first "## " heading, keeps its contract, and nowhere does the
 * README state a JUnit test count. A made-up README that breaks every rule once is caught once per rule.
 */
class ReadmeFirstScreenTest {

    private static final Pattern SYMBOLS = Pattern.compile("\\b(CFR|CUSIP|LEI|ISIN)\\b|P \\+ A|P\\+A|v\\^n|a_n");

    @Test
    void theReadmeKeepsTheFirstScreenContractAndEachBrokenRuleIsCaught() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertEquals(List.of(), problems(readme, SampleOutput.result()));
        // a second code block above the first heading is caught, and the checks that need one block are then skipped
        assertEquals(List.of("4 fence lines, not one code block"), problems(readme.replaceFirst("\n## ",
                "```\nx\n```\n\n## "), SampleOutput.result()));
        String madeUp = "# Title\n\nA CUSIP " + "word ".repeat(24) + "end. Short.\n\n```text\n" + "x\n".repeat(20)
                + "y".repeat(101) + "\n```\n\nDone.\n\nCommissioned by no one.\n\nIt is a live feed.\n\n"
                + "What this shows: Java lines (cap 3350), seed 0123456789abcdef.\n" + "\n".repeat(10)
                + "## Next\n\nIt has 75 tests.\n";
        assertEquals(List.of("45 lines above the first ## heading", "first sentence of 27 words",
                "first sentence names CUSIP", "a code block of 21 lines", "a code line of 101 characters",
                "after the block: not the result sentence, the disclaimer and the role line", "a counts block",
                "a What this shows list", "a run of hex digits: 0123456789abcdef", "the word seed",
                "a JUnit test count: 75 tests"), problems(madeUp, "Done."));
    }

    /** One message per rule broken. */
    static List<String> problems(String readme, String result) {
        List<String> found = new ArrayList<>();
        // every line before the heading's own line, the blank line just above it included
        List<String> screen = List.of(readme.replace("\r", "").split("\n## ", 2)[0].split("\n", -1));
        flag(found, screen.size() > 38, screen.size() + " lines above the first ## heading");
        String first = screen.stream().filter(line -> !line.isBlank() && !line.startsWith("#")).findFirst()
                .orElse("").split("(?<=[.!?])\\s+")[0];
        flag(found, first.split("\\s+").length > 25, "first sentence of " + first.split("\\s+").length + " words");
        SYMBOLS.matcher(first).results().forEach(m -> found.add("first sentence names " + m.group()));
        List<Integer> fences = IntStream.range(0, screen.size()).filter(i -> screen.get(i).startsWith("```"))
                .boxed().toList();
        flag(found, fences.size() != 2, fences.size() + " fence lines, not one code block");
        if (fences.size() == 2) {
            List<String> block = screen.subList(fences.get(0) + 1, fences.get(1));
            flag(found, block.size() > 20, "a code block of " + block.size() + " lines");
            block.stream().filter(line -> line.length() > 100).forEach(l -> found.add("a code line of " + l.length()
                    + " characters"));
            // the prose after the block, with the sample marker left out
            List<String> after = screen.subList(fences.get(1) + 1, screen.size()).stream()
                    .filter(line -> !line.isBlank() && !line.startsWith("<!--")).toList();
            flag(found, after.size() < 3 || !after.get(0).equals(result) || !after.get(1).contains("not a live feed")
                    || !after.get(2).startsWith("Commissioned by "), "after the block: not the result sentence, the"
                    + " disclaimer and the role line");
        }
        String text = String.join("\n", screen);
        flag(found, text.contains("Java lines ("), "a counts block");
        flag(found, text.contains("What this shows"), "a What this shows list");
        Pattern.compile("[0-9a-fA-F]{16,}").matcher(text).results().forEach(m -> found.add("a run of hex digits: "
                + m.group()));
        flag(found, Pattern.compile("(?i)\\bseed").matcher(text).find(), "the word seed");
        Pattern.compile("(?i)\\b\\d+ (junit )?tests?\\b|tests run").matcher(readme).results()
                .forEach(m -> found.add("a JUnit test count: " + m.group()));
        return found;
    }

    private static void flag(List<String> found, boolean broken, String message) {
        if (broken) {
            found.add(message);
        }
    }
}
