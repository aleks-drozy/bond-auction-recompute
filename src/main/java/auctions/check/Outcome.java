package auctions.check;

import auctions.data.Auction;
import auctions.formula.PriceTrace;
import java.util.Optional;

/**
 * One record with its price class and its interest class (docs/MODEL.md section 7). The trace is present exactly
 * where the price class comes from the formula: the price and the high yield are published and the record fits the
 * model.
 */
public record Outcome(Auction auction, Optional<PriceTrace> trace, PriceClass price, InterestClass interest) {
}
