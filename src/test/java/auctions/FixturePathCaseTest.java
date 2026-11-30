package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every path opened by a fixed name exists in the same letter case, because Linux is case-strict; every case
 * folder and every refusal folder holds its files and has a plain name (criterion 18).
 */
class FixturePathCaseTest {

    /** Paths the code and the tests open by a fixed name. A change that opens another adds it here. */
    private static final List<String> FIXED_PATHS = List.of("cases", "cases/oracle/oracle.py",
            "cases/oracle/oracle-output.txt", "data/auctions-fixed-rate.csv", "docs/SOURCES.md", "docs/FORMAT.md",
            "src", "src/main/java", "tools", ".github/workflows/ci.yml", "mvnw", "README.md", "docs/NUMBERS.md",
            "cases/II.D/trace.txt", "src/test/resources/bad/header-renamed/auctions.csv");

    @Test
    void everyFixedPathIsSpelledAsOnDiskAndAWrongCaseOrAMissingFileIsReported() {
        assertEquals(List.of(), problems(FIXED_PATHS));
        assertEquals(List.of("Cases/II.D/inputs.txt is not on disk with that spelling, letter case included",
                "cases/missing.txt is not on disk with that spelling, letter case included"),
                problems(List.of("Cases/II.D/inputs.txt", "cases/missing.txt")));
    }

    /**
     * A case folder holds inputs.txt and expected.txt, and its name may keep the capitals and points of the section
     * it comes from; cases/oracle is not a case and holds the oracle step's program and output. A refusal folder
     * holds auctions.csv and refusal.txt and has a lower-case name, once the refusal folders exist.
     */
    @Test
    void everyCaseAndRefusalFolderHoldsItsFilesAndHasAPlainName() throws IOException {
        List<String> found = new ArrayList<>();
        for (String parent : List.of("cases", "src/test/resources/bad")) {
            boolean cases = parent.equals("cases");
            Path path = Path.of(parent);
            try (Stream<Path> list = Files.isDirectory(path) ? Files.list(path) : Stream.empty()) {
                for (Path folder : list.filter(Files::isDirectory).sorted().toList()) {
                    String name = parent + "/" + folder.getFileName();
                    String plain = cases ? "[A-Za-z0-9.-]+" : "[a-z0-9-]+";
                    if (!folder.getFileName().toString().matches(plain)) {
                        found.add(name + " is not a plain name, " + plain);
                    }
                    List<String> files = name.equals("cases/oracle") ? List.of("oracle.py", "oracle-output.txt")
                            : cases ? List.of("inputs.txt", "expected.txt") : List.of("auctions.csv", "refusal.txt");
                    found.addAll(problems(files.stream().map(file -> name + "/" + file).toList()));
                }
            }
        }
        assertEquals(List.of(), found);
    }

    /** One message per path that is missing or spelled differently on disk, letter case included. */
    private static List<String> problems(List<String> paths) {
        List<String> found = new ArrayList<>();
        for (String path : paths) {
            String onDisk;
            try {
                onDisk = RepoFiles.shown(Path.of("").toRealPath(), Path.of(path).toRealPath());
            } catch (IOException e) {
                onDisk = "missing";
            }
            if (!onDisk.equals(path)) {
                found.add(path + " is not on disk with that spelling, letter case included");
            }
        }
        return found;
    }
}
