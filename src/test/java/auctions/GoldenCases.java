package auctions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.exact.Fraction;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;

/**
 * Reads the golden cases under cases/ (docs/FORMAT.md section 3) and makes one dynamic test of each expected line.
 * Every folder there is a case and must hold expected.txt, except the one named oracle, which holds the oracle step's
 * program and its output. II.B and II.C are kept for practice only: this repo implements neither formula.
 */
public final class GoldenCases {

    public static final Path ROOT = Path.of("cases");
    private static final Set<String> PRACTICE_ONLY = Set.of("II.B", "II.C");

    /** One line of a case file: its key value pairs in order, and the places of a closing agree, or -1 without. */
    public record Line(String text, Map<String, String> values, int agree) {

        public String get(String key) {
            String value = values.get(key);
            assertNotNull(value, "no " + key + " on the line: " + text);
            return value;
        }
    }

    private GoldenCases() {
    }

    /** The cases in a folder, in name order, leaving out the oracle folder and the practice-only cases. */
    public static List<String> names(Path root) throws IOException {
        List<String> names = new ArrayList<>();
        try (Stream<Path> list = Files.list(root)) {
            for (Path folder : (Iterable<Path>) list::iterator) {
                String name = folder.getFileName().toString();
                if (Files.isDirectory(folder) && !name.equals("oracle")) {
                    assertTrue(Files.isRegularFile(folder.resolve("expected.txt")), name + " has no expected.txt");
                    if (!PRACTICE_ONLY.contains(name)) {
                        names.add(name);
                    }
                }
            }
        }
        names.sort(null);
        return names;
    }

    /** The lines of a case file that are neither blank nor a comment. */
    public static List<Line> read(Path file) throws IOException {
        List<Line> lines = new ArrayList<>();
        for (String text : Files.readAllLines(file, UTF_8)) {
            if (text.isBlank() || text.startsWith("#")) {
                continue;
            }
            String[] words = text.split(" ", -1);
            assertEquals(0, words.length % 2, "not key value pairs: " + text);
            Map<String, String> values = new LinkedHashMap<>();
            int agree = -1;
            for (int i = 0; i < words.length; i += 2) {
                if (words[i].equals("agree") && i == words.length - 2) {
                    agree = Integer.parseInt(words[i + 1]);
                } else {
                    assertNull(values.put(words[i], words[i + 1]), "a key used twice: " + text);
                }
            }
            lines.add(new Line(text, values, agree));
        }
        return lines;
    }

    /** The key value pairs of every line of a case's inputs.txt, as one line. */
    public static Line inputs(String name) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();
        for (Line line : read(folder(name).resolve("inputs.txt"))) {
            for (Map.Entry<String, String> pair : line.values().entrySet()) {
                assertNull(values.put(pair.getKey(), pair.getValue()), "a key used twice in the inputs of " + name);
            }
        }
        return new Line("inputs of " + name, values, -1);
    }

    /**
     * Asserts an expected line against the tool's values for it, both ways: the two hold the same keys, and each value
     * agrees. A fraction is compared on both sides rounded half up to the agree places, or else to the places printed.
     * Any other value reads as printed: a date, a whole number, or a final figure the tool has already rounded.
     */
    public static void assertLine(Line expected, Map<String, ?> tool) {
        // where a line carries its own inputs, the tool echoes those keys back, so the two key sets can match; such a
        // key compares a value with itself, and only the computed keys can fail
        assertEquals(expected.values().keySet(), tool.keySet(), "the keys of: " + expected.text());
        for (Map.Entry<String, ?> entry : tool.entrySet()) {
            String printed = expected.get(entry.getKey());
            String what = entry.getKey() + " on: " + expected.text();
            if (entry.getValue() instanceof Fraction value) {
                int point = printed.indexOf('.');
                int places = point < 0 ? 0 : printed.length() - point - 1;
                if (expected.agree() >= 0) {
                    assertTrue(expected.agree() < places, "agree is not below the places printed: " + what);
                    places = expected.agree();
                }
                assertEquals(Fraction.parseDecimal(printed).roundHalfUp(places), value.roundHalfUp(places), what);
            } else if (entry.getValue() instanceof BigDecimal value) {
                assertTrue(expected.agree() < 0, "a final figure is asserted at its printed places: " + what);
                assertEquals(printed, value.toPlainString(), what);
            } else {
                assertEquals(printed, String.valueOf(entry.getValue()), what);
            }
        }
    }

    /** One dynamic test per expected line of a case whose lines carry their own inputs: the tool reads them there. */
    public static List<DynamicTest> eachLine(String name, Function<Line, Map<String, ?>> tool) throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (Line line : read(folder(name).resolve("expected.txt"))) {
            tests.add(DynamicTest.dynamicTest(name + ": " + line.text(), () -> assertLine(line, tool.apply(line))));
        }
        return tests;
    }

    /**
     * One dynamic test per expected line of a case, against the tool's lines in the same order, and one for each tool
     * line past the last expected line, which fails: no tool value goes without an expected line.
     */
    public static List<DynamicTest> inOrder(String name, List<Map<String, ?>> tool) throws IOException {
        List<Line> expected = read(folder(name).resolve("expected.txt"));
        List<DynamicTest> tests = new ArrayList<>();
        for (int i = 0; i < Math.max(expected.size(), tool.size()); i++) {
            Line line = i < expected.size() ? expected.get(i) : null;
            Map<String, ?> values = i < tool.size() ? tool.get(i) : null;
            String title = name + ": " + (line == null ? "tool line " + values : line.text());
            tests.add(DynamicTest.dynamicTest(title, () -> {
                assertNotNull(line, "no expected line for the tool line " + values);
                assertNotNull(values, "no tool value for the expected line");
                assertLine(line, values);
            }));
        }
        return tests;
    }

    /** The folder of a case, once the listing of cases/ is seen to hold it. */
    private static Path folder(String name) throws IOException {
        assertTrue(names(ROOT).contains(name), name + " is not a golden case under " + ROOT);
        return ROOT.resolve(name);
    }
}
