package auctions.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import auctions.data.Auction;
import auctions.data.AuctionCsvReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Every record of data/auctions-fixed-rate.csv through the classifier: one outcome for each record, the keys of the
 * rarer classes equal to those pinned after the first run (DECISIONS.md), and a headline record that follows
 * docs/ASSUMPTIONS.md A11. The class totals are checked against docs/NUMBERS.md in a later step.
 */
class WholeSliceTest {

    /** The five classes whose keys are not pinned. */
    private static final Set<String> COMMON = Set.of("ONCE", "WORKED_ORDER", "THREE_PLACE", "BOTH_ORDERS",
            "NOT_PUBLISHED_NONE_ACCRUED");
    /** Each record of every other class, as the class and the record's key. A class not named here has no record. */
    private static final Set<String> PINNED = Set.of(
            "NOT_PUBLISHED 1998-02-10 3-Year 1998-02-17", "NOT_PUBLISHED 1998-02-11 10-Year 1998-02-17",
            "NOT_PUBLISHED 1998-02-12 29-Year 9-Month 1998-02-17", "NOT_PUBLISHED 1998-05-12 3-Year 1998-05-15",
            "NOT_PUBLISHED 1998-05-13 10-Year 1998-05-15", "NOT_PUBLISHED 1998-08-12 9-Year 9-Month 1998-08-17",
            "NOT_PUBLISHED 1998-08-13 30-Year 1998-08-17", "NOT_PUBLISHED 2026-10-21 19-Year 10-Month 2026-10-23",
            "PUBLISHED_INTEREST 2015-09-10 29-Year 11-Month 2015-09-15",
            "TIE_LOWER_NEIGHBOUR 2015-09-10 29-Year 11-Month 2015-09-15",
            "DAILY_DECIMAL_ONLY 2026-10-21 19-Year 10-Month 2026-10-23");

    @Test
    void everyRecordHasOneClassOfEachKindTheRarerOnesHoldThePinnedKeysAndTheHeadlineFollowsTheRule()
            throws IOException {
        List<Auction> auctions = AuctionCsvReader.read(Path.of("data", "auctions-fixed-rate.csv"));
        List<Outcome> outcomes = Classifier.classify(auctions);
        assertEquals(auctions, outcomes.stream().map(Outcome::auction).toList());
        Outcome headline = Headline.pick(outcomes);
        Set<String> rare = new TreeSet<>();
        for (Outcome o : outcomes) {
            for (Enum<?> c : List.of(o.price(), o.interest())) {
                if (!COMMON.contains(c.name())) {
                    rare.add(c.name() + " " + o.auction().key());
                }
            }
            // A11: no record that could be the headline has a later auction date
            boolean rival = o.price() == PriceClass.WORKED_ORDER && o.auction().accruedPer1000().isPresent()
                    && o.interest() != InterestClass.TIE_LOWER_NEIGHBOUR;
            boolean later = o.auction().auctionDate().isAfter(headline.auction().auctionDate());
            assertFalse(rival && later, o.auction().key());
        }
        assertEquals(new TreeSet<>(PINNED), rare);
        assertEquals(List.of("2026-10-08 29-Year 10-Month 2026-10-15", PriceClass.WORKED_ORDER,
                InterestClass.BOTH_ORDERS), List.of(headline.auction().key(), headline.price(), headline.interest()));
    }
}
