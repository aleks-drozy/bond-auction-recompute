package auctions.dates;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * The coupon frequency dates of one security: the semiannual dates counted back from its maturity date
 * (docs/ASSUMPTIONS.md A4). With a month-end maturity every coupon date is the last day of its month; otherwise each
 * falls on the maturity's day of the month, moved to the month's last day when the month is shorter.
 */
public final class CouponSchedule {

    /** Half-years searched back from maturity: the 31-year limit of docs/FORMAT.md, and one more for prev. */
    static final int MAX_HALF_YEARS = 2 * 31 + 1;

    private final LocalDate maturity;
    private final boolean endOfMonth;

    private CouponSchedule(LocalDate maturity) {
        this.maturity = maturity;
        this.endOfMonth = maturity.getDayOfMonth() == maturity.lengthOfMonth();
    }

    public static CouponSchedule fromMaturity(LocalDate maturity) {
        return new CouponSchedule(Objects.requireNonNull(maturity, "maturity"));
    }

    /** True when the maturity date is the last day of its month. */
    public boolean endOfMonth() {
        return endOfMonth;
    }

    /** The coupon date on or before the given date: prev, for an issue date. */
    public LocalDate onOrBefore(LocalDate date) {
        return couponDate(halfYearsBack(date));
    }

    /** The first coupon date after the given date: next, for an issue date. The date must be before maturity. */
    public LocalDate after(LocalDate date) {
        if (!date.isBefore(maturity)) {
            throw new IllegalArgumentException("no coupon date after " + date + ", maturity " + maturity);
        }
        return couponDate(halfYearsBack(date) - 1);
    }

    /** The full half-years from a coupon date to maturity: n, for next. A date off the schedule is refused. */
    public int halfYearsAfter(LocalDate coupon) {
        int k = halfYearsBack(coupon);
        if (!couponDate(k).equals(coupon)) {
            throw new IllegalArgumentException(coupon + " is not a coupon date for maturity " + maturity);
        }
        return k;
    }

    /** Days from, but not including, the first date, to and including the second (A5). */
    public static int days(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException(to + " is before " + from);
        }
        return Math.toIntExact(ChronoUnit.DAYS.between(from, to));
    }

    /** The coupon date the given number of half-years before maturity. */
    private LocalDate couponDate(int halfYearsBack) {
        // counted from maturity each time, so a day moved back in a short month never carries into later months;
        // minusMonths already moves a day the month lacks to the month's last day
        LocalDate date = maturity.minusMonths(6L * halfYearsBack);
        return endOfMonth ? date.withDayOfMonth(date.lengthOfMonth()) : date;
    }

    /** The fewest half-years back from maturity that reach a coupon date on or before the given date. */
    private int halfYearsBack(LocalDate date) {
        for (int k = 0; k <= MAX_HALF_YEARS; k++) {
            if (!couponDate(k).isAfter(date)) {
                return k;
            }
        }
        throw new IllegalArgumentException(date + " is more than " + MAX_HALF_YEARS + " half-years before maturity "
                + maturity);
    }
}
