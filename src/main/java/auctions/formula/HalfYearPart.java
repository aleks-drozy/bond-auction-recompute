package auctions.formula;

import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import java.time.LocalDate;

/**
 * One half-year of the coupon schedule that an accrual period touches, from halfYearStart to halfYearEnd, and the part
 * of the period inside it, from accruedFrom to accruedTo. Days are counted as in docs/ASSUMPTIONS.md A5.
 */
public record HalfYearPart(Fraction coupon, LocalDate halfYearStart, LocalDate halfYearEnd, LocalDate accruedFrom,
        LocalDate accruedTo) {

    public int halfYearDays() {
        return CouponSchedule.days(halfYearStart, halfYearEnd);
    }

    public int accruedDays() {
        return CouponSchedule.days(accruedFrom, accruedTo);
    }

    /** The interest on $1,000 for one day of this half-year, exact. */
    public Fraction dailyDecimal() {
        return AccruedInterest.dailyDecimal(coupon, halfYearDays());
    }

    /** The daily decimal rounded half up to nine places, as Table 2 lists it (A3(b)). */
    public Fraction ninePlaceDecimal() {
        return dailyDecimal().roundedHalfUp(9);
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
