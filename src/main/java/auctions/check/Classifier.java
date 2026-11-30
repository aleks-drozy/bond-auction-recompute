package auctions.check;

import auctions.data.Auction;
import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import auctions.formula.AccruedInterest;
import auctions.formula.PriceFormula;
import auctions.formula.PriceTrace;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Puts each record into one price class and one interest class (docs/MODEL.md section 7), with the orders of
 * docs/ASSUMPTIONS.md A2 and A3, tried in the order of the classes. A published figure is compared by value, so
 * zero-padding it changes nothing (A8, A9). A record that an order cannot be worked out for still gets its two
 * classes, and the run goes on (DECISIONS.md).
 */
public final class Classifier {

    private Classifier() {
    }

    /** The earliest auction date whose published price string has six decimal places (A8), if there is one. */
    public static Optional<LocalDate> sixPlaceBoundary(List<Auction> auctions) {
        return auctions.stream().filter(a -> a.price().map(price -> price.scale() == 6).orElse(false))
                .map(Auction::auctionDate).min(LocalDate::compareTo);
    }

    /** One outcome for each record, in the order of the records. */
    public static List<Outcome> classify(List<Auction> auctions) {
        Optional<LocalDate> boundary = sixPlaceBoundary(auctions);
        return auctions.stream().map(auction -> outcome(auction, boundary)).toList();
    }

    private static Outcome outcome(Auction auction, Optional<LocalDate> boundary) {
        CouponSchedule schedule = CouponSchedule.fromMaturity(auction.maturityDate());
        InterestClass interest = interestClass(auction, schedule);
        if (auction.price().isEmpty() || auction.highYield().isEmpty()) {
            return new Outcome(auction, Optional.empty(), PriceClass.NOT_PUBLISHED, interest);
        }
        if (!auction.normalFirstPeriod() || !auction.datedDate().equals(schedule.onOrBefore(auction.issueDate()))) {
            return new Outcome(auction, Optional.empty(), PriceClass.OUTSIDE_MODEL, interest);
        }
        PriceTrace trace = PriceFormula.trace(auction.coupon(), auction.highYield().get(), auction.issueDate(),
                schedule);
        return new Outcome(auction, Optional.of(trace), priceClass(auction, trace, boundary), interest);
    }

    private static PriceClass priceClass(Auction auction, PriceTrace trace, Optional<LocalDate> boundary) {
        BigDecimal price = auction.price().get();
        if (boundary.isEmpty() || auction.auctionDate().isBefore(boundary.get())) {
            boolean three = matches(() -> trace.pPlusA().minus(trace.accrued()).roundHalfUp(3), price);
            return three ? PriceClass.THREE_PLACE : PriceClass.THREE_PLACE_DIFFERS;
        }
        Optional<BigDecimal> aiPer1000 = auction.accruedPer1000();
        return matches(trace::roundedOnce, price) ? PriceClass.ONCE
                : matches(trace::workedOrder, price) ? PriceClass.WORKED_ORDER
                : aiPer1000.isPresent() && matches(() -> trace.withPublishedInterest(aiPer1000.get()), price)
                        ? PriceClass.PUBLISHED_INTEREST : PriceClass.DIFFERS;
    }

    private static InterestClass interestClass(Auction auction, CouponSchedule schedule) {
        Fraction coupon = auction.coupon();
        LocalDate from = auction.datedDate();
        LocalDate to = auction.issueDate();
        if (auction.accruedPer1000().isEmpty()) {
            // the exact sum is 0 exactly when the coupon is 0 or the period has no days; no part needs working out
            boolean none = coupon.signum() == 0 || from.equals(to);
            return none ? InterestClass.NOT_PUBLISHED_NONE_ACCRUED : InterestClass.NOT_PUBLISHED_BUT_ACCRUED;
        }
        BigDecimal figure = auction.accruedPer1000().get();
        try {
            Fraction sum = AccruedInterest.exactPer1000(coupon, from, to, schedule);
            boolean exact = sum.roundHalfUp(5).compareTo(figure) == 0;
            boolean daily = matches(() -> AccruedInterest.dailyDecimalOrder(coupon, from, to, schedule), figure);
            // a tie at five places lies half a unit of the fifth place, 1/200000, above its lower neighbour
            boolean lower = sum.isTieAt(5) && sum.minus(Fraction.of(1, 200_000)).roundHalfUp(5).compareTo(figure) == 0;
            return exact && daily ? InterestClass.BOTH_ORDERS
                    : daily ? InterestClass.DAILY_DECIMAL_ONLY
                    : exact ? InterestClass.EXACT_ONLY
                    : lower ? InterestClass.TIE_LOWER_NEIGHBOUR : InterestClass.NEITHER;
        } catch (IllegalArgumentException e) {
            // a dated date further back than the schedule reaches: neither order can be worked out (DECISIONS.md)
            return InterestClass.NEITHER;
        }
    }

    /**
     * True when the order can be worked out and its value equals the published figure. An order with a figure too
     * large for a long cannot be worked out (DECISIONS.md), so it does not match.
     */
    private static boolean matches(Supplier<BigDecimal> order, BigDecimal published) {
        try {
            return order.get().compareTo(published) == 0;
        } catch (ArithmeticException e) {
            return false;
        }
    }
}
