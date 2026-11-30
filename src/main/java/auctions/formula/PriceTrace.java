package auctions.formula;

import auctions.exact.Fraction;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One record's price calculation (docs/MODEL.md sections 3 and 4), every figure exact. yield is i, the high yield as a
 * decimal; accrued is A, the interest accrued per 100; pPlusA is (P + A). The three price orders of
 * docs/ASSUMPTIONS.md A2 round only where they say, always half up (A1).
 */
public record PriceTrace(Fraction coupon, Fraction yield, LocalDate issue, LocalDate prev, LocalDate next, int r,
        int s, int n, Fraction vn, Fraction an, Fraction accrued, Fraction pPlusA) {

    /** The six-place unit, 10^6. */
    private static final long SIX_PLACES = 1_000_000L;

    /** v = 1 / (1 + i/2). */
    public Fraction v() {
        return PriceFormula.v(yield);
    }

    /** 1 + (r/s)(i/2), the factor on the left side of the formula. */
    public Fraction factor() {
        return PriceFormula.factor(r, s, yield);
    }

    /** C/2 + (C/2)a_n + 100v^n, the right side of the formula. */
    public Fraction rightSide() {
        return PriceFormula.rightSide(coupon, vn, an);
    }

    /** A2(a), rounded once: ((P + A) - A), exact, rounded half up to six places. */
    public BigDecimal roundedOnce() {
        return pPlusA.minus(accrued).roundHalfUp(6);
    }

    /** A2(b), the worked-example order: (P + A) and A each rounded half up to six places, then subtracted. */
    public BigDecimal workedOrder() {
        // the difference of two six-place values has six places, so this last rounding changes nothing
        return sixPlaces(pPlusA).minus(sixPlaces(accrued)).roundHalfUp(6);
    }

    /**
     * A2(c), the published interest stand-in: (P + A) rounded half up to six places, minus the published accrued
     * interest per $1,000 divided by 10. The difference is not rounded: it is given at six places, or at more where the
     * published figure needs them, so it is compared by value.
     */
    public BigDecimal withPublishedInterest(BigDecimal aiPer1000) {
        Fraction published = Fraction.parseDecimal(aiPer1000.toPlainString());
        Fraction difference = sixPlaces(pPlusA).minus(published.dividedBy(Fraction.of(10)));
        // the published figure over 10 has one place more than it shows, so the difference ends within these places
        return difference.roundHalfUp(Math.max(6, aiPer1000.scale() + 1));
    }

    /** A value rounded half up to six places, read back as a whole number of millionths. */
    private static Fraction sixPlaces(Fraction value) {
        return Fraction.of(value.roundHalfUp(6).unscaledValue().longValueExact(), SIX_PLACES);
    }
}
