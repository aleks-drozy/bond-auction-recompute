package auctions.check;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

import auctions.data.Auction;
import auctions.data.AuctionCsvReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The classifier on made-up records: the six-place boundary, zero-padding, the first class that applies and the
 * records outside the model (docs/MODEL.md section 7). Each record is told apart by its term. Each is a new issue on a
 * coupon date with a coupon and a high yield of 4.5, so A is 0 and P is 100 exactly.
 */
class ClassifierTest {

    private static final String ISSUE = "2030-05-15";
    private static final String NONE = "0.0000000000";
    private static List<Auction> auctions;

    @BeforeAll
    static void readTheMadeUpRecords() throws IOException {
        // the first row has a six-place price string but a later date than the boundary, 2030-05-08
        List<String> rows = List.of(row("3-Year", "2030-05-09", ISSUE, "Normal", "100.000000", NONE),
                row("10-Year", "2030-05-08", ISSUE, "Normal", "99.999999", NONE),
                row("9-Year", "2030-05-08", ISSUE, "Normal", "100", NONE),
                row("8-Year", "2030-05-07", ISSUE, "Normal", "100", NONE),
                row("7-Year", "2030-05-07", ISSUE, "Normal", "100.001", NONE),
                row("6-Year", "2030-05-08", "2030-05-14", "Normal", "100", "null"),
                row("5-Year", "2030-05-08", ISSUE, "Short", "100", "null"),
                row("4-Year", "2030-05-08", ISSUE, "Short", "null", "null"));
        Path file = Files.createDirectories(Path.of("target", "classifier-tests")).resolve("auctions.csv");
        Files.writeString(file, AuctionCsvReader.HEADER + "\n" + String.join("\n", rows) + "\n", UTF_8);
        auctions = AuctionCsvReader.read(file);
    }

    private static String row(String term, String auction, String dated, String period, String price, String ai) {
        return String.join(",", "Note", term, auction, ISSUE, "2040-05-15", dated, "2030-11-15", period, "4.500000",
                "4.5000", price, ai, "null", "No", "No", "No", "Semi-Annual", "No", "null");
    }

    private static Outcome outcome(List<Auction> list, String term) {
        return Classifier.classify(list).stream().filter(o -> o.auction().securityTerm().equals(term)).findFirst()
                .orElseThrow();
    }

    private static List<Enum<?>> classes(String term) {
        Outcome o = outcome(auctions, term);
        return List.of(o.price(), o.interest());
    }

    private static List<Auction> withoutSixPlaces() {
        return auctions.stream().filter(a -> a.price().map(p -> p.scale() != 6).orElse(true)).toList();
    }

    @Test
    void theBoundaryIsTheEarliestAuctionDateWithASixPlacePriceStringAndWithoutOneThereIsNone() {
        assertEquals(Optional.of(LocalDate.of(2030, 5, 8)), Classifier.sixPlaceBoundary(auctions));
        assertEquals(Optional.empty(), Classifier.sixPlaceBoundary(withoutSixPlaces()));
    }

    @Test
    void fromTheBoundaryOnAShorterPriceStringIsZeroPaddedToSixPlaces() {
        assertEquals(List.of(PriceClass.ONCE, InterestClass.BOTH_ORDERS), classes("9-Year"));
        assertEquals(List.of(PriceClass.DIFFERS, InterestClass.BOTH_ORDERS), classes("10-Year"));
        assertEquals(List.of(PriceClass.ONCE, InterestClass.BOTH_ORDERS), classes("3-Year"));
    }

    @Test
    void beforeTheBoundaryOrWithNoBoundaryAPriceIsComparedAtThreePlaces() {
        assertEquals(PriceClass.THREE_PLACE, outcome(auctions, "8-Year").price());
        assertEquals(PriceClass.THREE_PLACE_DIFFERS, outcome(auctions, "7-Year").price());
        assertEquals(PriceClass.THREE_PLACE, outcome(withoutSixPlaces(), "9-Year").price());
    }

    @Test
    void theFirstClassThatAppliesNamesTheClass() {
        // A is 0, so the worked-example order matches as well; rounded once is tried first
        Outcome o = outcome(auctions, "9-Year");
        assertEquals(new BigDecimal("100.000000"), o.trace().orElseThrow().workedOrder());
        assertEquals(PriceClass.ONCE, o.price());
        // a Short first period with no published price is not published before it is outside the model
        assertEquals(List.of(PriceClass.NOT_PUBLISHED, InterestClass.NOT_PUBLISHED_NONE_ACCRUED), classes("4-Year"));
    }

    @Test
    void aDatedDateThatIsNotPrevIsOutsideTheModelWithNoTrace() {
        assertEquals(List.of(PriceClass.OUTSIDE_MODEL, InterestClass.NOT_PUBLISHED_BUT_ACCRUED), classes("6-Year"));
        assertEquals(Optional.empty(), outcome(auctions, "6-Year").trace());
    }

    @Test
    void aShortFirstPeriodIsOutsideTheModelWithNoTrace() {
        assertEquals(List.of(PriceClass.OUTSIDE_MODEL, InterestClass.NOT_PUBLISHED_NONE_ACCRUED), classes("5-Year"));
        assertEquals(Optional.empty(), outcome(auctions, "5-Year").trace());
    }
}
