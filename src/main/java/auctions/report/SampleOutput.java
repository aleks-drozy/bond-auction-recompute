package auctions.report;

import auctions.check.Classifier;
import auctions.check.Headline;
import auctions.check.Outcome;
import auctions.check.PriceClass;
import auctions.data.AuctionCsvReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** The README's sample: the trace of the headline record (docs/ASSUMPTIONS.md A11), and the result sentence. */
public final class SampleOutput {

    /** The repo root: the folder the demo scripts name in the property auctions.root, or else the current folder. */
    public static final Path ROOT = Path.of(System.getProperty("auctions.root", "")).normalize();
    private static final String[] CLAUSES = {"the price rounded once", "only when the price with interest and the"
            + " interest are each rounded to six places first", "only with the published interest figure"};

    private SampleOutput() {
    }

    /** Every record of data/auctions-fixed-rate.csv under the given repo root, with its two classes. */
    public static List<Outcome> outcomes(Path root) {
        return Classifier.classify(AuctionCsvReader.read(root.resolve("data/auctions-fixed-rate.csv")));
    }

    /** The README code block: the trace of the headline record. */
    public static String block() {
        return block(outcomes(ROOT));
    }

    /** The trace of the headline record of the given outcomes (A11). */
    public static String block(List<Outcome> outcomes) {
        return TracePrinter.auction(Headline.pick(outcomes));
    }

    /** The result sentence printed under the block. */
    public static String result() {
        return result(outcomes(ROOT));
    }

    /**
     * How many of the prices compared at six places match each order, in words with no single-letter symbol. A count
     * of 0 leaves its clause out, and the prices that match none are named only when there are some.
     */
    public static String result(List<Outcome> outcomes) {
        long[] n = List.of(PriceClass.ONCE, PriceClass.WORKED_ORDER, PriceClass.PUBLISHED_INTEREST, PriceClass.DIFFERS)
                .stream().mapToLong(c -> outcomes.stream().filter(o -> o.price() == c).count()).toArray();
        if (n[0] + n[1] + n[2] + n[3] == 0) {
            return "No price in this file is compared at six places.";
        }
        List<String> clauses = new ArrayList<>();
        for (int k = 0; k < CLAUSES.length; k++) {
            if (n[k] > 0) {
                // the first clause says "match"; a later one says "more match", and the last of the three only "more"
                clauses.add(n[k] + (clauses.isEmpty() ? " match " : k == 2 ? " more " : " more match ") + CLAUSES[k]);
            }
        }
        if (clauses.size() > 1) {
            clauses.set(clauses.size() - 1, "and " + clauses.get(clauses.size() - 1));
        }
        // these four classes are decided only from the six-place boundary on, so there is a boundary
        String from = String.valueOf(Classifier.sixPlaceBoundary(outcomes.stream().map(Outcome::auction).toList())
                .orElseThrow());
        return "Of " + (n[0] + n[1] + n[2] + n[3]) + " auctions priced from " + from + " on, " + String.join(", ",
                clauses) + (n[3] == 0 ? "." : (clauses.isEmpty() ? "" : "; ") + n[3] + " match none of these.");
    }
}
