package auctions.formula;

import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import java.time.LocalDate;

/**
 * The price per 100 of II.D, which is II.A when r = s (docs/MODEL.md section 4):
 * (P + A)[1 + (r/s)(i/2)] = C/2 + (C/2)a_n + 100v^n, solved for (P + A), with A = ((s - r)/s)(C/2).
 */
public final class PriceFormula {

    private static final Fraction ONE = Fraction.of(1);
    private static final Fraction TWO = Fraction.of(2);

    private PriceFormula() {
    }

    /**
     * The whole calculation for a coupon per 100 a year, a high yield in percent a year and an issue date, on the
     * coupon schedule of the security. The schedule refuses an issue date on or after maturity.
     */
    public static PriceTrace trace(Fraction coupon, Fraction yieldPercent, LocalDate issue, CouponSchedule schedule) {
        Fraction yield = yieldPercent.dividedBy(Fraction.of(100));
        LocalDate prev = schedule.onOrBefore(issue);
        LocalDate next = schedule.after(issue);
        int r = CouponSchedule.days(issue, next);
        int s = CouponSchedule.days(prev, next);
        int n = schedule.halfYearsAfter(next);
        Fraction vn = v(yield).pow(n);
        // with i = 0, v is 1 and a_n is the sum v + v^2 + ... + v^n, which is n (docs/ASSUMPTIONS.md A7)
        Fraction an = yield.signum() == 0 ? Fraction.of(n) : ONE.minus(vn).dividedBy(yield.dividedBy(TWO));
        Fraction accrued = Fraction.of(s - r, s).times(coupon.dividedBy(TWO));
        Fraction pPlusA = rightSide(coupon, vn, an).dividedBy(factor(r, s, yield));
        return new PriceTrace(coupon, yield, issue, prev, next, r, s, n, vn, an, accrued, pPlusA);
    }

    /** v = 1 / (1 + i/2), for i the yield as a decimal. */
    static Fraction v(Fraction yield) {
        return ONE.dividedBy(ONE.plus(yield.dividedBy(TWO)));
    }

    /** 1 + (r/s)(i/2). */
    static Fraction factor(int r, int s, Fraction yield) {
        return ONE.plus(Fraction.of(r, s).times(yield.dividedBy(TWO)));
    }

    /** C/2 + (C/2)a_n + 100v^n. */
    static Fraction rightSide(Fraction coupon, Fraction vn, Fraction an) {
        Fraction halfCoupon = coupon.dividedBy(TWO);
        return halfCoupon.plus(halfCoupon.times(an)).plus(Fraction.of(100).times(vn));
    }
}
