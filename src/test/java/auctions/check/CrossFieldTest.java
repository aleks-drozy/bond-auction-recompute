package auctions.check;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.data.AuctionCsvReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The cross-field check of docs/MODEL.md section 7 over every record of data/auctions-fixed-rate.csv: a price that
 * matches only with the published interest figure has an interest figure that matches neither order. If this check
 * ever fails, the failure and its handling are logged in DECISIONS.md; the check is never weakened.
 */
class CrossFieldTest {

    @Test
    void everyPublishedInterestPriceHasAnInterestClassOfTieLowerNeighbourOrNeither() {
        List<Outcome> outcomes = Classifier.classify(AuctionCsvReader.read(Path.of("data", "auctions-fixed-rate.csv")));
        List<Outcome> standIn = outcomes.stream().filter(o -> o.price() == PriceClass.PUBLISHED_INTEREST).toList();
        // so the check cannot pass on an empty class: the copy has such a record (DECISIONS.md)
        assertFalse(standIn.isEmpty(), "no record of class PUBLISHED_INTEREST");
        for (Outcome o : standIn) {
            assertTrue(Set.of(InterestClass.TIE_LOWER_NEIGHBOUR, InterestClass.NEITHER).contains(o.interest()),
                    o.auction().key() + " has the interest class " + o.interest());
        }
    }
}
