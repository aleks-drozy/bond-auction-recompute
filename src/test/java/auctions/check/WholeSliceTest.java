package auctions.check;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.data.Auction;
import auctions.data.AuctionCsvReader;
import auctions.dates.CouponSchedule;
import auctions.report.Numbers;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Every record of data/auctions-fixed-rate.csv through the classifier: one outcome for each record, the keys of the
 * rarer classes equal to those pinned after the first run (DECISIONS.md), and a headline record that follows
 * docs/ASSUMPTIONS.md A11. Two observations of the copy are checked as well: every price string before the six-place
 * boundary has at most three places (A8), and every first interest payment date is a date of the coupon schedule (A4).
 * The six-place boundary and the class totals are the ones docs/NUMBERS.md records, so a boundary that moved, and
 * with it records between ONCE and THREE_PLACE, fails here.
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
        LocalDate boundary = Classifier.sixPlaceBoundary(auctions).orElseThrow();
        Set<String> rare = new TreeSet<>();
        for (Outcome o : outcomes) {
            Auction a = o.auction();
            for (Enum<?> c : List.of(o.price(), o.interest())) {
                if (!COMMON.contains(c.name())) {
                    rare.add(c.name() + " " + a.key());
                }
            }
            // A11: no record that could be the headline has a later auction date
            boolean later = a.auctionDate().isAfter(headline.auction().auctionDate());
            assertFalse(o.price() == PriceClass.WORKED_ORDER && Headline.qualifies(o) && later, a.key());
            // A8: a longer string before the boundary would be compared by value at three places and differ
            assertTrue(!a.auctionDate().isBefore(boundary) || a.price().map(p -> p.scale() <= 3).orElse(true), a.key());
            // A4: halfYearsAfter refuses a date off the schedule; a new issue's first payment is the coupon after dated
            CouponSchedule schedule = CouponSchedule.fromMaturity(a.maturityDate());
            LocalDate first = LocalDate.parse(a.firstIntPaymentDate());
            schedule.halfYearsAfter(first);
            assertTrue(a.isReopening() || first.equals(schedule.after(a.datedDate())), a.key());
        }
        assertEquals(new TreeSet<>(PINNED), rare);
        assertTrue(Headline.qualifies(headline));
        String numbers = Files.readString(Path.of("docs", "NUMBERS.md"), UTF_8).replace("\r", "");
        String totals = "Six-place boundary: " + boundary + "\n" + Numbers.totals(outcomes);
        assertTrue(numbers.contains(totals), "docs/NUMBERS.md does not hold:\n" + totals);
        assertEquals(List.of("2026-10-08 29-Year 10-Month 2026-10-15", PriceClass.WORKED_ORDER,
                InterestClass.BOTH_ORDERS), List.of(headline.auction().key(), headline.price(), headline.interest()));
    }
}
