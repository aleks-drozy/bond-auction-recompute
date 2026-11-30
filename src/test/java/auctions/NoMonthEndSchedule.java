package auctions;

import java.time.LocalDate;

/**
 * The coupon schedule without the end-of-month rule of docs/ASSUMPTIONS.md A4, a contrast for tests only: every coupon
 * date falls on the maturity's day of the month, moved to the month's last day only when the month is shorter, even
 * for a month-end maturity. The search back from maturity stops after 63 half-years; unlike CouponSchedule, which
 * refuses a date it cannot reach, it then returns the coupon date 63 half-years back. The reader's 31-year limit keeps
 * every issue date of the data file within reach.
 */
record NoMonthEndSchedule(LocalDate maturity) {

    /** The coupon date on or before the given date. */
    LocalDate onOrBefore(LocalDate date) {
        return coupon(halfYearsBack(date));
    }

    /** The first coupon date after the given date, which must be before maturity. */
    LocalDate after(LocalDate date) {
        return coupon(halfYearsBack(date) - 1);
    }

    private LocalDate coupon(int k) {
        return maturity.minusMonths(6L * k);
    }

    private int halfYearsBack(LocalDate date) {
        int k = 0;
        while (k < 63 && coupon(k).isAfter(date)) {
            k++;
        }
        return k;
    }
}
