package auctions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import auctions.data.Auction;
import auctions.data.AuctionCsvReader;
import auctions.exact.Fraction;
import java.math.BigDecimal;
import java.nio.file.Path;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * The bisection drill, the test plan's hand-written slot: solve the high yield from a record's published price by
 * bisection on the price formula, and check it against the published high yield of one pinned record to four places.
 * It is left unwritten, so the build reports this one test as skipped.
 */
class YieldFromPriceTest {

    /** The pinned record, the headline record of the copy read on 2026-11-26, and its published high yield. */
    private static final String KEY = "2026-10-08 29-Year 10-Month 2026-10-15";
    private static final String PUBLISHED_HIGH_YIELD = "5.6180";

    @Test
    @Disabled("A practice exercise left unimplemented on purpose.")
    void bisectionOnThePriceFindsThePublishedHighYieldToFourPlaces() {
        Auction pinned = AuctionCsvReader.read(Path.of("data", "auctions-fixed-rate.csv")).stream()
                .filter(a -> a.key().equals(KEY)).findFirst().orElseThrow();
        assertEquals(new BigDecimal(PUBLISHED_HIGH_YIELD), yieldFromPrice(pinned).roundHalfUp(4));
    }

    /** The drill: the high yield, in percent a year, at which the record's price per 100 is its published price. */
    private static Fraction yieldFromPrice(Auction pinned) {
        throw new UnsupportedOperationException("the drill is not written yet");
    }
}
