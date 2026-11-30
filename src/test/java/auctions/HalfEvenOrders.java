package auctions;

import auctions.check.InterestClass;
import auctions.data.Auction;
import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import auctions.formula.AccruedInterest;
import auctions.formula.HalfYearPart;
import java.math.BigDecimal;

/**
 * The two accrued interest orders of docs/ASSUMPTIONS.md A3 with every rounding half to even in place of half up
 * (A1), a contrast for tests only, and the interest class they give, tried in the order of docs/MODEL.md section 7.
 * The accrual period runs from the dated date to the issue date, as in the model.
 */
final class HalfEvenOrders {

    private HalfEvenOrders() {
    }

    /**
     * A value of zero or more rounded half to even, as a fraction. Rounded half up, a tie lands on its upper neighbour;
     * when that ends in an odd digit, the tie goes to the lower neighbour, one unit of the last place below it.
     */
    static Fraction halfEven(Fraction value, int places) {
        boolean odd = value.roundHalfUp(places).unscaledValue().testBit(0);
        Fraction up = value.roundedHalfUp(places);
        return value.isTieAt(places) && odd ? up.minus(Fraction.of(1).dividedBy(Fraction.of(10).pow(places))) : up;
    }

    private static Fraction exactSum(Auction a) {
        CouponSchedule schedule = CouponSchedule.fromMaturity(a.maturityDate());
        return AccruedInterest.exactPer1000(a.coupon(), a.datedDate(), a.issueDate(), schedule);
    }

    /** A3(a) rounded half to even. */
    static BigDecimal exactOrder(Auction a) {
        // a five-place value, so roundHalfUp only writes it out
        return halfEven(exactSum(a), 5).roundHalfUp(5);
    }

    /** A3(b) with the nine-place daily decimal and the five-place sum each rounded half to even. */
    static BigDecimal dailyDecimalOrder(Auction a) {
        CouponSchedule schedule = CouponSchedule.fromMaturity(a.maturityDate());
        Fraction sum = Fraction.of(0);
        for (HalfYearPart part : AccruedInterest.parts(a.coupon(), a.datedDate(), a.issueDate(), schedule)) {
            sum = sum.plus(halfEven(part.dailyDecimal(), 9).times(Fraction.of(part.accruedDays())));
        }
        return halfEven(sum, 5).roundHalfUp(5);
    }

    /** The interest class of a record whose accrued interest is published, with the two orders above. */
    static InterestClass interestClass(Auction a) {
        BigDecimal published = a.accruedPer1000().orElseThrow();
        boolean exact = exactOrder(a).compareTo(published) == 0;
        boolean daily = dailyDecimalOrder(a).compareTo(published) == 0;
        Fraction sum = exactSum(a);
        boolean lower = sum.isTieAt(5) && sum.minus(Fraction.of(1, 200_000)).roundHalfUp(5).compareTo(published) == 0;
        return exact && daily ? InterestClass.BOTH_ORDERS : daily ? InterestClass.DAILY_DECIMAL_ONLY
                : exact ? InterestClass.EXACT_ONLY : lower ? InterestClass.TIE_LOWER_NEIGHBOUR : InterestClass.NEITHER;
    }
}
