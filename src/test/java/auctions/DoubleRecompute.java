package auctions;

import auctions.data.Auction;
import auctions.formula.PriceTrace;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * The price formula in double, a contrast for tests only, on the fixed path of the build spec (kept outside this
 * repo): the steps of PriceFormula with i = yield / 100, v^n by Math.pow and a_n = n at i = 0, rounded only at the
 * end through BigDecimal.valueOf(d).setScale(6, RoundingMode.HALF_UP). r, s and n are whole numbers of days and
 * half-years, taken from the exact trace of the same record.
 */
final class DoubleRecompute {

    private DoubleRecompute() {
    }

    /** The price rounded once, then the price with (P + A) and A each rounded to six places first. */
    static List<BigDecimal> prices(Auction auction, PriceTrace exact) {
        int r = exact.r();
        int s = exact.s();
        double c = Double.parseDouble(auction.intRate());
        double i = Double.parseDouble(auction.highYieldText()) / 100;
        double v = 1 / (1 + i / 2);
        double vn = Math.pow(v, exact.n());
        double an = i == 0 ? exact.n() : (1 - vn) / (i / 2);
        double a = ((s - r) / (double) s) * (c / 2);
        double pPlusA = (c / 2 + (c / 2) * an + 100 * vn) / (1 + (r / (double) s) * (i / 2));
        return List.of(six(pPlusA - a), six(pPlusA).subtract(six(a)));
    }

    private static BigDecimal six(double d) {
        return BigDecimal.valueOf(d).setScale(6, RoundingMode.HALF_UP);
    }
}
