package auctions.check;

import auctions.data.Auction;
import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import auctions.formula.AccruedInterest;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** The headline record, the one the demo shows (docs/ASSUMPTIONS.md A11). */
public final class Headline {

    /**
     * Most recent last: the auction date, then the issue date, then the security term first in text order. The term
     * order is reversed because max() takes the last record in this order, which is then the term first in text order.
     */
    private static final Comparator<Auction> RECENT = Comparator.comparing(Auction::auctionDate)
            .thenComparing(Auction::issueDate).thenComparing(Auction::securityTerm, Comparator.reverseOrder());

    private Headline() {
    }

    /**
     * The most recent record whose price class is WORKED_ORDER, or else the most recent reopening, of the records
     * that qualify below. The reader refuses a record with no coupon. A list where no record qualifies is refused:
     * orElseThrow() then throws a NoSuchElementException, for which the command line prints one line and exits 2.
     */
    public static Outcome pick(List<Outcome> outcomes) {
        return mostRecent(outcomes, o -> o.price() == PriceClass.WORKED_ORDER)
                .or(() -> mostRecent(outcomes, o -> o.auction().isReopening()))
                .orElseThrow();
    }

    /**
     * A11: the record has a trace, so its high yield and price are published and it fits the model; its accrued
     * interest is published; and that figure is not the lower neighbour of an exact sum that is a tie at five places,
     * whatever the record's interest class.
     */
    static boolean qualifies(Outcome o) {
        Auction a = o.auction();
        if (o.trace().isEmpty() || a.accruedPer1000().isEmpty()) {
            return false;
        }
        Fraction sum = AccruedInterest.exactPer1000(a.coupon(), a.datedDate(), a.issueDate(),
                CouponSchedule.fromMaturity(a.maturityDate()));
        return !Classifier.lowerNeighbourOfTie(sum, a.accruedPer1000().get());
    }

    private static Optional<Outcome> mostRecent(List<Outcome> outcomes, Predicate<Outcome> rule) {
        return outcomes.stream().filter(rule).filter(Headline::qualifies).max(Comparator.comparing(Outcome::auction,
                RECENT));
    }
}
