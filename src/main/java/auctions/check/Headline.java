package auctions.check;

import auctions.data.Auction;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** The headline record, the one the demo shows (docs/ASSUMPTIONS.md A11). */
public final class Headline {

    /** Most recent last: the auction date, then the issue date, then the security term first in text order. */
    private static final Comparator<Auction> RECENT = Comparator.comparing(Auction::auctionDate)
            .thenComparing(Auction::issueDate).thenComparing(Auction::securityTerm, Comparator.reverseOrder());

    private Headline() {
    }

    /**
     * The most recent record whose price class is WORKED_ORDER, or else the most recent reopening, each with the high
     * yield, price and accrued interest published and an interest class other than TIE_LOWER_NEIGHBOUR. The reader
     * refuses a record with no coupon. A list where no record qualifies is refused.
     */
    public static Outcome pick(List<Outcome> outcomes) {
        return mostRecent(outcomes, o -> o.price() == PriceClass.WORKED_ORDER)
                .or(() -> mostRecent(outcomes, o -> o.auction().isReopening()))
                .orElseThrow(() -> new IllegalArgumentException("no record qualifies for the headline (A11)"));
    }

    private static Optional<Outcome> mostRecent(List<Outcome> outcomes, Predicate<Outcome> rule) {
        // every price class but NOT_PUBLISHED has the high yield and the price published
        return outcomes.stream().filter(rule).filter(o -> o.price() != PriceClass.NOT_PUBLISHED
                && o.auction().accruedPer1000().isPresent() && o.interest() != InterestClass.TIE_LOWER_NEIGHBOUR)
                .max(Comparator.comparing(Outcome::auction, RECENT));
    }
}
