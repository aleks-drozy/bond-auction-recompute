package auctions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The exact-number rule over src/main/java, comments included: no floating-point type, no class or call that rounds
 * its own way, and every two-argument setScale names RoundingMode.HALF_UP. Names match only as whole identifiers, so
 * floating_rate and Math.floorMod pass.
 */
class ExactNumbersRuleTest {

    private static final List<String> BANNED_NAMES = List.of("double", "float", "Double", "Float", "doubleValue",
            "floatValue", "Math.round", "Math.rint", "Math.pow", "Math.floor", "Math.ceil", "Math.sqrt", "StrictMath",
            "DecimalFormat", "NumberFormat", "MathContext", "HALF_EVEN", "HALF_DOWN");
    /** Any identifier starting ROUND_, such as the old BigDecimal rounding constants. */
    private static final Pattern ROUND_CONSTANT = Pattern.compile("\\bROUND_[A-Z_]+");
    /** A floating-point format specifier, with or without an argument index, flags, width and precision. */
    private static final Pattern FLOAT_FORMAT = Pattern.compile("%(\\d+\\$|<)?[-#+ 0,(]*\\d*(\\.\\d+)?[eEfgGaA]");
    private static final Pattern SET_SCALE = Pattern.compile("\\bsetScale\\(");
    /** The allowed setScale calls: one plain argument, or a plain argument and RoundingMode.HALF_UP. */
    private static final Pattern SET_SCALE_ALLOWED =
            Pattern.compile("\\bsetScale\\([^,()]*(,\\s*RoundingMode\\.HALF_UP)?\\)");

    @Test
    void mainCodeKeepsToTheExactNumberRule() throws IOException {
        Path root = Path.of("src", "main", "java");
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
        assertFalse(files.isEmpty(), "no Java files under src/main/java");
        List<String> found = new ArrayList<>();
        for (Path file : files) {
            String shown = root.relativize(file).toString().replace('\\', '/');
            found.addAll(violations(shown, Files.readAllLines(file, UTF_8)));
        }
        assertEquals(List.of(), found);
    }

    @Test
    void theScanCatchesEachBannedFormOnce() {
        List<String> lines = List.of("double v = 1;", "float f;", "Double.valueOf(s)", "Float.valueOf(s)",
                "p.doubleValue()", "p.floatValue()", "Math.round(x)", "Math.rint(x)", "Math.pow(v, n)",
                "Math.floor(x)", "Math.ceil(x)", "Math.sqrt(x)", "StrictMath.abs(x)", "new DecimalFormat(p)",
                "NumberFormat.getInstance(Locale.ROOT)", "new MathContext(34)", "RoundingMode.HALF_EVEN",
                "RoundingMode.HALF_DOWN", "BigDecimal.ROUND_HALF_UP", "\"%.6f\"", "\"%e\"", "\"%-12.3g\"",
                "p.setScale(6, RoundingMode.DOWN)", "p.setScale(6,");
        List<String> found = violations("A.java", lines);
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < BANNED_NAMES.size(); i++) {
            expected.add("A.java:" + (i + 1) + " " + BANNED_NAMES.get(i));
        }
        String scale = " setScale( without RoundingMode.HALF_UP";
        expected.addAll(List.of("A.java:19 ROUND_HALF_UP", "A.java:20 %.6f", "A.java:21 %e", "A.java:22 %-12.3g",
                "A.java:23" + scale, "A.java:24" + scale));
        assertEquals(expected, found);
    }

    @Test
    void namesThatOnlyStartWithABannedWordAndHalfUpScalesPass() {
        List<String> lines = List.of("floating_rate", "floatingRate", "Math.floorMod(a, b)", "Math.max(a, b)",
                "p.setScale(6, RoundingMode.HALF_UP)", "p.setScale(10)", "String.format(Locale.ROOT, \"%d of %s\")");
        assertEquals(List.of(), violations("B.java", lines));
    }

    private static List<String> violations(String file, List<String> lines) {
        List<String> found = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String where = file + ":" + (i + 1) + " ";
            for (String name : BANNED_NAMES) {
                if (Pattern.compile("\\b" + Pattern.quote(name) + "\\b").matcher(line).find()) {
                    found.add(where + name);
                }
            }
            for (Pattern pattern : List.of(ROUND_CONSTANT, FLOAT_FORMAT)) {
                pattern.matcher(line).results().forEach(match -> found.add(where + match.group()));
            }
            // a call in any other form, or split over two lines, is reported, so it cannot round another way unseen
            if (SET_SCALE.matcher(line).results().count() > SET_SCALE_ALLOWED.matcher(line).results().count()) {
                found.add(where + "setScale( without RoundingMode.HALF_UP");
            }
        }
        return found;
    }
}
