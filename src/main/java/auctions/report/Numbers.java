package auctions.report;

import auctions.check.Classifier;
import auctions.check.InterestClass;
import auctions.check.Outcome;
import auctions.check.PriceClass;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The text of docs/NUMBERS.md, which the counts command prints: the counts block, then the run on the data file, with
 * the six-place boundary, the class totals and the keys of the rarer classes. Every figure is computed when it is
 * called, and ReadmeBlocksTest fails when the file and this text differ. Lines end with a line feed.
 */
public final class Numbers {

    /** The five commonest classes, whose keys are not listed. */
    private static final Set<Enum<?>> COMMON = Set.of(PriceClass.ONCE, PriceClass.WORKED_ORDER,
            PriceClass.THREE_PLACE, InterestClass.BOTH_ORDERS, InterestClass.NOT_PUBLISHED_NONE_ACCRUED);

    private Numbers() {
    }

    /** The page for the repo at the given root. The counts block comes first, so a root with no source tree fails. */
    public static String page(Path root) {
        String counts = Counts.block(root);
        List<Outcome> all = SampleOutput.outcomes(root);
        StringBuilder out = new StringBuilder("# Numbers\n\nPrinted by the `counts` command. ReadmeBlocksTest fails the"
                + " build when this file differs.\n\n```text\n" + counts + "```\n\nThe run on"
                + " `data/auctions-fixed-rate.csv`, with the key of each record in a class other than the five"
                + " commonest: its auction date, security term and issue date.\n\n```text\nSix-place boundary: ");
        out.append(Classifier.sixPlaceBoundary(all.stream().map(Outcome::auction).toList()).map(String::valueOf)
                .orElse("none")).append('\n').append(totals(all));
        all.stream().flatMap(o -> Stream.of(o.price(), o.interest()).filter(c -> !COMMON.contains(c))
                .map(c -> "Key: " + c.name() + " " + o.auction().key() + "\n")).sorted().forEach(out::append);
        return out.append("```\n").toString();
    }

    /** The class totals, price then accrued interest, one line each: the count, the class and its words. */
    public static String totals(List<Outcome> all) {
        StringBuilder out = new StringBuilder("Price per 100:\n");
        for (PriceClass c : PriceClass.values()) {
            out.append(total(all.stream().filter(o -> o.price() == c).count(), c, c.words()));
        }
        out.append("Accrued interest per $1,000:\n");
        for (InterestClass c : InterestClass.values()) {
            out.append(total(all.stream().filter(o -> o.interest() == c).count(), c, c.words()));
        }
        return out.toString();
    }

    private static String total(long count, Enum<?> c, String words) {
        return String.format(Locale.ROOT, "%6d  %s (%s)\n", count, c.name(), words);
    }
}
