package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import auctions.check.Classifier;
import auctions.check.Outcome;
import auctions.check.PriceClass;
import auctions.data.Auction;
import auctions.data.AuctionCsvReader;
import auctions.dates.CouponSchedule;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * The four contrasts (criterion 10). Each changes one choice of the model, and each pins by key the records it gets
 * wrong, with the value it gives there, as its first run found them (DECISIONS.md): the price in double on the fixed
 * path of the build spec, kept outside this repo; a classifier with the rounded-once order only; the coupon schedule
 * without the end-of-month rule; and the accrued interest orders rounded half to even.
 */
class ContrastTest {

    private static final List<Outcome> OUTCOMES =
            Classifier.classify(AuctionCsvReader.read(Path.of("data", "auctions-fixed-rate.csv")));

    /** On a record the exact version matches at six places, the double version's price for the same order. */
    @Test
    void theDoubleVersionDiffersFromThePublishedPriceOnTwoRecordsTheExactVersionMatches() {
        Set<String> found = new TreeSet<>();
        for (Outcome o : OUTCOMES) {
            int order = List.of(PriceClass.ONCE, PriceClass.WORKED_ORDER).indexOf(o.price());
            if (order >= 0) {
                BigDecimal price = DoubleRecompute.prices(o.auction(), o.trace().orElseThrow()).get(order);
                if (price.compareTo(o.auction().price().orElseThrow()) != 0) {
                    found.add(o.auction().key() + ": " + o.price() + ", published " + o.auction().pricePer100()
                            + ", double " + price.toPlainString());
                }
            }
        }
        assertEquals(new TreeSet<>(Set.of(
                "2018-10-10 9-Year 10-Month 2018-10-15: WORKED_ORDER, published 97.065145, double 97.065146",
                "2019-07-11 29-Year 10-Month 2019-07-15: WORKED_ORDER, published 104.742265, double 104.742266")),
                found);
    }

    /**
     * With the rounded-once order only, every record decided at six places that is not ONCE goes to DIFFERS. The
     * classifier gives ONCE exactly where the rounded-once price matches, so the pins are the count of each class
     * among the records that would differ, as the first run found them, and the rounded-once value of two keys.
     */
    @Test
    void aClassifierWithTheRoundedOnceOrderOnlyPutsEveryWorkedOrderAndPublishedInterestRecordIntoDiffers() {
        Map<String, String> differs = new TreeMap<>();
        Map<PriceClass, Integer> byClass = new TreeMap<>();
        for (Outcome o : OUTCOMES) {
            if (Set.of(PriceClass.ONCE, PriceClass.WORKED_ORDER, PriceClass.PUBLISHED_INTEREST, PriceClass.DIFFERS)
                    .contains(o.price())) {
                BigDecimal once = o.trace().orElseThrow().roundedOnce();
                if (once.compareTo(o.auction().price().orElseThrow()) != 0) {
                    differs.put(o.auction().key(), o.price() + " " + once.toPlainString());
                    byClass.merge(o.price(), 1, Integer::sum);
                }
            }
        }
        assertEquals(Map.of(PriceClass.WORKED_ORDER, 174, PriceClass.PUBLISHED_INTEREST, 1), byClass);
        // the headline record, published 92.889131, and the published interest record, published 97.927845
        assertEquals("WORKED_ORDER 92.889130", differs.get("2026-10-08 29-Year 10-Month 2026-10-15"));
        assertEquals("PUBLISHED_INTEREST 97.927844", differs.get("2015-09-10 29-Year 11-Month 2015-09-15"));
    }

    /** Without the end-of-month rule, prev or next moves for 340 records, every one with a month-end maturity. */
    @Test
    void theScheduleWithoutTheEndOfMonthRuleGivesOtherDatesForMonthEndMaturities() {
        Map<String, String> found = new TreeMap<>();
        Map<String, Integer> byMaturityDay = new TreeMap<>();
        for (Outcome o : OUTCOMES) {
            Auction a = o.auction();
            CouponSchedule schedule = CouponSchedule.fromMaturity(a.maturityDate());
            NoMonthEndSchedule plain = new NoMonthEndSchedule(a.maturityDate());
            LocalDate issue = a.issueDate();
            LocalDate prev = plain.onOrBefore(issue);
            LocalDate next = plain.after(issue);
            if (!prev.equals(schedule.onOrBefore(issue)) || !next.equals(schedule.after(issue))) {
                found.put(a.key(), "prev " + prev + " next " + next + " r " + CouponSchedule.days(issue, next) + " s "
                        + CouponSchedule.days(prev, next));
                byMaturityDay.merge(a.maturityDateText().substring(5), 1, Integer::sum);
            }
        }
        assertEquals(Map.of("02-28", 51, "02-29", 18, "04-30", 69, "06-30", 69, "09-30", 68, "11-30", 65),
                byMaturityDay);
        Map<String, String> pinned = Map.of(
                "2012-02-21 2-Year 2012-02-29", "prev 2012-02-28 next 2012-08-28 r 181 s 182",
                "1998-02-24 2-Year 1998-03-02", "prev 1998-02-28 next 1998-08-29 r 180 s 182",
                "2012-04-24 2-Year 2012-04-30", "prev 2012-04-30 next 2012-10-30 r 183 s 183",
                "2012-06-26 2-Year 2012-07-02", "prev 2012-06-30 next 2012-12-30 r 181 s 183",
                "2012-09-25 2-Year 2012-10-01", "prev 2012-09-30 next 2013-03-30 r 180 s 181",
                "2012-11-27 2-Year 2012-11-30", "prev 2012-11-30 next 2013-05-30 r 181 s 181");
        pinned.forEach((key, wrong) -> assertEquals(wrong, found.get(key), key));
    }

    /** Rounded half to even, a tie at five places whose upper neighbour ends in an odd digit no longer matches. */
    @Test
    void theInterestOrdersRoundedHalfToEvenChangeTheClassOfTwelveTieRecords() {
        Set<String> found = new TreeSet<>();
        for (Outcome o : OUTCOMES) {
            Auction a = o.auction();
            if (a.accruedPer1000().isPresent() && HalfEvenOrders.interestClass(a) != o.interest()) {
                found.add(a.key() + ": " + o.interest() + " to " + HalfEvenOrders.interestClass(a) + ", "
                        + HalfEvenOrders.exactOrder(a) + " and " + HalfEvenOrders.dailyDecimalOrder(a));
            }
        }
        assertEquals(new TreeSet<>(Set.of(
                "2002-06-28 2-Year 2002-07-01: BOTH_ORDERS to NEITHER, 0.07812 and 0.07812",
                "2013-06-13 29-Year 11-Month 2013-06-17: BOTH_ORDERS to NEITHER, 2.57812 and 2.57812",
                "2013-07-11 29-Year 10-Month 2013-07-15: BOTH_ORDERS to NEITHER, 4.76562 and 4.76562",
                "2015-10-08 29-Year 10-Month 2015-10-15: BOTH_ORDERS to NEITHER, 4.76562 and 4.76562",
                "2018-09-12 9-Year 11-Month 2018-09-17: BOTH_ORDERS to NEITHER, 2.57812 and 2.57812",
                "2018-10-10 9-Year 10-Month 2018-10-15: BOTH_ORDERS to NEITHER, 4.76562 and 4.76562",
                "2019-06-13 29-Year 11-Month 2019-06-17: BOTH_ORDERS to NEITHER, 2.57812 and 2.57812",
                "2019-07-11 29-Year 10-Month 2019-07-15: BOTH_ORDERS to NEITHER, 4.76562 and 4.76562",
                "2022-05-11 10-Year 2022-05-16: BOTH_ORDERS to NEITHER, 0.07812 and 0.07812",
                "2022-05-12 30-Year 2022-05-16: BOTH_ORDERS to NEITHER, 0.07812 and 0.07812",
                "2022-07-12 9-Year 10-Month 2022-07-15: BOTH_ORDERS to NEITHER, 4.76562 and 4.76562",
                "2022-07-13 29-Year 10-Month 2022-07-15: BOTH_ORDERS to NEITHER, 4.76562 and 4.76562")), found);
    }
}
