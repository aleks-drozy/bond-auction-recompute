package auctions.formula;

import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Accrued interest per $1,000 (docs/MODEL.md section 5, from I.D): over each half-year of the coupon schedule that the
 * accrual period touches, (C/2) x 10 x (days of the period in that half-year) / (days in the half-year), summed. The
 * two orders of docs/ASSUMPTIONS.md A3 round it to five places, half up (A1).
 */
public final class AccruedInterest {

    private AccruedInterest() {
    }

    /** The I.D sum for the period from one date to a later one, exact. */
    public static Fraction exactPer1000(Fraction coupon, LocalDate from, LocalDate to, CouponSchedule schedule) {
        Fraction sum = Fraction.of(0);
        for (HalfYearPart part : parts(coupon, from, to, schedule)) {
            sum = sum.plus(part.exactInterest());
        }
        return sum;
    }

    /** A3(a), the exact order: the exact sum rounded half up to five places. */
    public static BigDecimal exactOrder(Fraction coupon, LocalDate from, LocalDate to, CouponSchedule schedule) {
        return exactPer1000(coupon, from, to, schedule).roundHalfUp(5);
    }

    /** A3(b), the nine-place daily decimal order: the parts' products, summed exactly, rounded to five places. */
    public static BigDecimal dailyDecimalOrder(Fraction coupon, LocalDate from, LocalDate to,
            CouponSchedule schedule) {
        Fraction sum = Fraction.of(0);
        for (HalfYearPart part : parts(coupon, from, to, schedule)) {
            sum = sum.plus(part.product());
        }
        return sum.roundHalfUp(5);
    }

    /**
     * The period split at the coupon dates of the schedule: one part for each half-year it touches, in date order.
     * A period of no days has no parts. The schedule refuses a date it cannot reach, so the loop is bounded.
     */
    public static List<HalfYearPart> parts(Fraction coupon, LocalDate from, LocalDate to, CouponSchedule schedule) {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("the period ends on " + to + ", before it starts on " + from);
        }
        List<HalfYearPart> parts = new ArrayList<>();
        LocalDate partFrom = from;
        while (partFrom.isBefore(to)) {
            LocalDate end = schedule.after(partFrom);
            LocalDate partTo = to.isBefore(end) ? to : end;
            parts.add(new HalfYearPart(coupon, schedule.onOrBefore(partFrom), end, partFrom, partTo));
            partFrom = partTo;
        }
        return parts;
    }

    /** The interest on $1,000 for one day of a half-year of the given days, (C/2) x 10 / days, exact (Table 2). */
    static Fraction dailyDecimal(Fraction coupon, int halfYearDays) {
        return coupon.times(Fraction.of(5)).dividedBy(Fraction.of(halfYearDays));
    }
}
