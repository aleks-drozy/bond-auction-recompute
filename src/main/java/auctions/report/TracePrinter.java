package auctions.report;

import auctions.check.InterestClass;
import auctions.check.Outcome;
import auctions.check.PriceClass;
import auctions.data.Auction;
import auctions.data.AuctionCsvReader;
import auctions.data.InputException;
import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import auctions.formula.AccruedInterest;
import auctions.formula.PriceFormula;
import auctions.formula.PriceTrace;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * One calculation in the trace layout of docs/FORMAT.md section 4: 15 lines, each ending in a line feed. auction
 * prints a record of the data file, and example a worked example of the regulation in its example form. Every
 * computed figure is printed through Fraction.roundHalfUp or as a figure of the trace that is exact already (A1).
 */
public final class TracePrinter {

    private TracePrinter() {
    }

    /** The trace of a record. A record without a trace (not published, or outside the model) is refused. */
    public static String auction(Outcome outcome) {
        Auction a = outcome.auction();
        PriceTrace t = outcome.trace().orElseThrow(() -> new IllegalArgumentException("no trace for " + a.key()));
        String kind = a.isReopening() ? "reopening" : "new issue";
        StringBuilder out = new StringBuilder(String.format(Locale.ROOT, "%s %s, %s, auctioned %s, issued %s, due %s\n",
                a.securityTerm(), a.securityType().toLowerCase(Locale.ROOT), kind, a.auctionDateText(),
                a.issueDateText(), a.maturityDateText()));
        // i is the high yield over 100, which is exact at two places more than the published string shows
        String yieldDecimal = t.yield().roundHalfUp(new BigDecimal(a.highYieldText()).scale() + 2).toPlainString();
        figures(out, t, a.intRate(), yieldDecimal, 10);
        boolean beforeBoundary = outcome.price() == PriceClass.THREE_PLACE
                || outcome.price() == PriceClass.THREE_PLACE_DIFFERS;
        prices(out, t, "published", a.pricePer100(), beforeBoundary);
        // exact if that order matches, else daily decimal if that one does, else exact: only DAILY_DECIMAL_ONLY differs
        boolean daily = outcome.interest() == InterestClass.DAILY_DECIMAL_ONLY;
        String order = daily ? "daily decimal" : "exact";
        CouponSchedule schedule = CouponSchedule.fromMaturity(a.maturityDate());
        BigDecimal ai = daily ? AccruedInterest.dailyDecimalOrder(a.coupon(), a.datedDate(), a.issueDate(), schedule)
                : AccruedInterest.exactOrder(a.coupon(), a.datedDate(), a.issueDate(), schedule);
        // shown with the zeros after its fifth place removed (A9); this setScale only puts back zeros up to the fifth
        Optional<BigDecimal> publishedInterest = a.accruedPer1000().map(BigDecimal::stripTrailingZeros)
                .map(p -> p.scale() < 5 ? p.setScale(5) : p);
        String published = publishedInterest.map(BigDecimal::toPlainString).orElse("none");
        String verdict = publishedInterest.map(p -> verdict(ai, p)).orElse("");
        compared(out, "", "accrued interest per $1,000, " + order, ai, "published", published, verdict);
        return out.toString();
    }

    /**
     * A worked example in the example form, from the figures it starts from in its folder's inputs.txt and the price
     * the regulation prints in its expected.txt. A and (P + A) are shown at the six places the regulation prints, and
     * the interest line shows the exact order with nothing printed to compare. A case file with no line for a key the
     * example needs is refused with an InputException. A value that cannot be used is refused by its parser or by the
     * schedule, with an IllegalArgumentException or a DateTimeException whose message may quote the file.
     */
    public static String example(String id, Path folder) {
        Map<String, String> in = pairs(folder.resolve("inputs.txt"), "coupon", "yield", "dated", "issue", "maturity");
        Fraction coupon = Fraction.parseDecimal(in.get("coupon"));
        LocalDate dated = LocalDate.parse(in.get("dated"));
        CouponSchedule schedule = CouponSchedule.fromMaturity(LocalDate.parse(in.get("maturity")));
        // the case file writes i as a decimal, and the formula takes the yield in percent, as the data file writes it
        PriceTrace t = PriceFormula.trace(coupon, Fraction.parseDecimal(in.get("yield")).times(Fraction.of(100)),
                LocalDate.parse(in.get("issue")), schedule);
        StringBuilder out = new StringBuilder(String.format(Locale.ROOT, "Worked example %s: %s%% note, interest from"
                + " %s, issued %s, due %s\n", id, in.get("coupon"), dated, t.issue(), in.get("maturity")));
        figures(out, t, in.get("coupon"), in.get("yield"), 6);
        prices(out, t, "printed", pairs(folder.resolve("expected.txt"), "price").get("price"), false);
        compared(out, "", "accrued interest per $1,000, exact", AccruedInterest.exactOrder(coupon, dated, t.issue(),
                schedule), "printed", "none", "");
        return out.toString();
    }

    /** C and i as given, r, s, n, v^n and a_n, then A and (P + A) at the places given, each with its 6-place value. */
    private static void figures(StringBuilder out, PriceTrace t, String coupon, String yield, int places) {
        line(out, "C", "coupon per 100, a year", coupon);
        line(out, "i", "high yield, as a decimal", yield);
        line(out, "r", "days, issue date to next coupon", t.r() + "   " + t.issue() + " to " + t.next());
        line(out, "s", "days in that half-year", t.s() + "   " + t.prev() + " to " + t.next());
        line(out, "n", "full half-years after the next coupon", String.valueOf(t.n()));
        line(out, "v^n", "1 / (1 + i/2)^n", rounded(t.vn(), 10));
        line(out, "a_n", "(1 - v^n) / (i/2)", rounded(t.an(), 10));
        line(out, "A", "interest accrued per 100, ((s - r)/s)(C/2)", rounded(t.accrued(), places));
        line(out, "", "rounded to 6 places", t.accrued().roundHalfUp(6).toPlainString());
        line(out, "P+A", "(C/2 + (C/2)a_n + 100v^n)/(1 + (r/s)(i/2))", rounded(t.pPlusA(), places));
        line(out, "", "rounded to 6 places", t.pPlusA().roundHalfUp(6).toPlainString());
    }

    /**
     * The two price lines for a published or printed price, given as its text. They compare the way the price class
     * compares (A8): at six places from the six-place boundary on; before it, the first line at three places, and the
     * worked-example order not used.
     */
    private static void prices(StringBuilder out, PriceTrace t, String word, String price, boolean beforeBoundary) {
        // read under the decimal rule every other figure keeps: digits with one optional point, at most 20 characters,
        // so no sign and no exponent. 20 places hold any such decimal, and this roundHalfUp only writes it out.
        BigDecimal published = Fraction.parseDecimal(price).roundHalfUp(20);
        BigDecimal once = beforeBoundary ? t.pPlusA().minus(t.accrued()).roundHalfUp(3) : t.roundedOnce();
        compared(out, "P", "price, rounded once: (P+A) - A, " + once.scale() + " places", once, word, price,
                verdict(once, published));
        compared(out, "P", "price, (P+A) and A rounded first", t.workedOrder(), word, price,
                beforeBoundary ? "not used" : verdict(t.workedOrder(), published));
    }

    /** The value padded to 13, the word, the published or printed figure padded to 13, then the verdict, if any. */
    private static void compared(StringBuilder out, String symbol, String label, BigDecimal value, String word,
            String shown, String verdict) {
        line(out, symbol, label, String.format(Locale.ROOT, "%-13s%s %-13s%s", value.toPlainString(), word, shown,
                verdict).stripTrailing());
    }

    /** Two spaces, the symbol padded to 6, the label padded to 44, then the value. A longer label is refused. */
    private static void line(StringBuilder out, String symbol, String label, String value) {
        if (label.length() > 44) {
            throw new IllegalArgumentException("a label longer than 44 characters: " + label);
        }
        out.append(String.format(Locale.ROOT, "  %-6s%-44s%s\n", symbol, label, value));
    }

    private static String rounded(Fraction value, int places) {
        return value.roundHalfUp(places).toPlainString() + "   (" + places + " places)";
    }

    /** Compared by value, so a published figure zero-padded to more places is the same (A8, A9). */
    private static String verdict(BigDecimal value, BigDecimal published) {
        return value.compareTo(published) == 0 ? "same" : "differs";
    }

    /**
     * The key value pairs of a case file (docs/FORMAT.md section 3), read under the reader's whole-file rules. A key
     * the caller needs that has no line is refused at line 0, as a refusal of the whole file.
     */
    private static Map<String, String> pairs(Path file, String... needed) {
        Map<String, String> pairs = new TreeMap<>();
        for (String line : AuctionCsvReader.text(file).lines().filter(l -> !l.startsWith("#")).toList()) {
            String[] words = line.split(" ");
            for (int k = 0; k + 1 < words.length; k += 2) {
                pairs.put(words[k], words[k + 1]);
            }
        }
        for (String key : needed) {
            if (!pairs.containsKey(key)) {
                throw new InputException(file.getFileName().toString(), 0, "no " + key + " line");
            }
        }
        return pairs;
    }
}
