package auctions.formula;

import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import java.time.LocalDate;

/**
 * One half-year of the coupon schedule that an accrual period touches, from start to end, and the part of the period
 * inside it, from one date to the other. Days are counted as in docs/ASSUMPTIONS.md A5.
 */
public record HalfYearPart(Fraction coupon, LocalDate start, LocalDate end, LocalDate from, LocalDate to) {

    /** The nine-place unit, 10^9. */
    private static final long NINE_PLACES = 1_000_000_000L;

    public int halfYearDays() {
        return CouponSchedule.days(start, end);
    }

    public int accruedDays() {
        return CouponSchedule.days(from, to);
    }

    /** The interest on $1,000 for one day of this half-year, exact. */
    public Fraction dailyDecimal() {
        return AccruedInterest.dailyDecimal(coupon, halfYearDays());
    }

    /** The daily decimal rounded half up to nine places, as Table 2 lists it (A3(b)). */
    public Fraction ninePlaceDecimal() {
        // the rounded value is read back as a whole number of 10^-9 units, so no decimal arithmetic is done
        long units = dailyDecimal().roundHalfUp(9).unscaledValue().longValueExact();
        return Fraction.of(units, NINE_PLACES);
    }

    /** The exact interest of this part (A3(a)): the daily decimal times the days accrued. */
    public Fraction exactInterest() {
        return dailyDecimal().times(Fraction.of(accruedDays()));
    }

    /** The product I.D prints (A3(b)): the nine-place daily decimal times the days accrued. */
    public Fraction product() {
        return ninePlaceDecimal().times(Fraction.of(accruedDays()));
    }
}
