package auctions.exact;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * An exact fraction: a BigInteger numerator over a positive BigInteger denominator, always in lowest terms. Every
 * figure in this repo is computed with it, so a value exactly halfway between two neighbours stays a tie until it is
 * rounded half up (docs/ASSUMPTIONS.md A1). A Fraction never changes once made.
 */
public final class Fraction implements Comparable<Fraction> {

    /** The most characters parseDecimal reads, the decimal length limit of docs/FORMAT.md. */
    private static final int MAX_DECIMAL_LENGTH = 20;
    /** One or more digits, then optionally a point and one or more digits: 100, 4.125 or 0.367403. */
    private static final Pattern DECIMAL = Pattern.compile("[0-9]+(\\.[0-9]+)?");
    /** The largest exponent of pow and the most places of roundHalfUp, so no value can grow without limit. */
    private static final int LIMIT = 200;

    private final BigInteger numerator;
    private final BigInteger denominator;

    /** Reduces to lowest terms and moves any minus sign to the numerator. */
    private Fraction(BigInteger numerator, BigInteger denominator) {
        if (denominator.signum() == 0) {
            throw new ArithmeticException("division by zero");
        }
        // gcd(0, d) is the size of d, so a zero numerator always ends as 0/1
        BigInteger divisor = numerator.gcd(denominator);
        if (denominator.signum() < 0) {
            divisor = divisor.negate();
        }
        this.numerator = numerator.divide(divisor);
        this.denominator = denominator.divide(divisor);
    }

    public static Fraction of(long whole) {
        return new Fraction(BigInteger.valueOf(whole), BigInteger.ONE);
    }

    /** The fraction numerator / denominator; a zero denominator is refused. */
    public static Fraction of(long numerator, long denominator) {
        return new Fraction(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
    }

    /** Reads a plain decimal exactly. A sign, an exponent, a bare point or more than 20 characters is refused. */
    public static Fraction parseDecimal(String text) {
        if (text == null || text.length() > MAX_DECIMAL_LENGTH || !DECIMAL.matcher(text).matches()) {
            throw new IllegalArgumentException("not a decimal of digits with one optional point, at most "
                    + MAX_DECIMAL_LENGTH + " characters");
        }
        int point = text.indexOf('.');
        if (point < 0) {
            return new Fraction(new BigInteger(text), BigInteger.ONE);
        }
        String digits = text.substring(0, point) + text.substring(point + 1);
        int places = text.length() - point - 1;
        return new Fraction(new BigInteger(digits), BigInteger.TEN.pow(places));
    }

    public Fraction plus(Fraction other) {
        BigInteger top = numerator.multiply(other.denominator).add(other.numerator.multiply(denominator));
        return new Fraction(top, denominator.multiply(other.denominator));
    }

    public Fraction minus(Fraction other) {
        BigInteger top = numerator.multiply(other.denominator).subtract(other.numerator.multiply(denominator));
        return new Fraction(top, denominator.multiply(other.denominator));
    }

    public Fraction times(Fraction other) {
        return new Fraction(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
    }

    public Fraction dividedBy(Fraction other) {
        if (other.signum() == 0) {
            throw new ArithmeticException("division by zero");
        }
        return new Fraction(numerator.multiply(other.denominator), denominator.multiply(other.numerator));
    }

    /** This fraction to the power n, for n from 0 to 200, by repeated squaring. Anything to the power 0 is 1. */
    public Fraction pow(int n) {
        if (n < 0 || n > LIMIT) {
            throw new IllegalArgumentException("exponent " + n + " is outside 0 to " + LIMIT);
        }
        Fraction result = of(1);
        Fraction square = this;
        // each pass reads the lowest binary digit of what is left of n; square holds this^1, this^2, this^4 and so on
        for (int rest = n; rest > 0; rest = rest / 2) {
            if (rest % 2 == 1) {
                result = result.times(square);
            }
            if (rest > 1) {
                square = square.times(square);
            }
        }
        return result;
    }

    /** The numerator in lowest terms, for tests in this package. */
    BigInteger numerator() {
        return numerator;
    }

    /** The denominator in lowest terms, always positive, for tests in this package. */
    BigInteger denominator() {
        return denominator;
    }

    /** -1, 0 or 1 as this fraction is below, at or above zero. */
    public int signum() {
        return numerator.signum();
    }

    @Override
    public int compareTo(Fraction other) {
        // both denominators are positive, so multiplying across keeps the order
        return numerator.multiply(other.denominator).compareTo(other.numerator.multiply(denominator));
    }

    /**
     * The nearest multiple of 10^-places, a tie going to the larger magnitude (half up, docs/ASSUMPTIONS.md A1). It is
     * worked out in BigInteger and built from its unscaled value and scale, so every place shows: 3/2 at 6 places
     * is 1.500000.
     */
    public BigDecimal roundHalfUp(int places) {
        return new BigDecimal(roundedUnscaled(places), places);
    }

    /** The value of roundHalfUp(places) as a fraction, so exact work can go on from a rounded figure. */
    public Fraction roundedHalfUp(int places) {
        return new Fraction(roundedUnscaled(places), BigInteger.TEN.pow(places));
    }

    /** The rounded value as a whole number of units of 10^-places, with this fraction's sign. */
    private BigInteger roundedUnscaled(int places) {
        BigInteger[] wholeAndRest = scaledParts(places);
        BigInteger unscaled = wholeAndRest[0];
        if (wholeAndRest[1].multiply(BigInteger.TWO).compareTo(denominator) >= 0) {
            unscaled = unscaled.add(BigInteger.ONE);
        }
        return numerator.signum() < 0 ? unscaled.negate() : unscaled;
    }

    /** True when this value lies exactly halfway between two neighbouring multiples of 10^-places. */
    public boolean isTieAt(int places) {
        return scaledParts(places)[1].multiply(BigInteger.TWO).equals(denominator);
    }

    /** The whole part and the remainder of (size of numerator) x 10^places / denominator. */
    private BigInteger[] scaledParts(int places) {
        if (places < 0 || places > LIMIT) {
            throw new IllegalArgumentException("places " + places + " is outside 0 to " + LIMIT);
        }
        return numerator.abs().multiply(BigInteger.TEN.pow(places)).divideAndRemainder(denominator);
    }

    @Override
    public boolean equals(Object other) {
        // lowest terms with a positive denominator are unique, so equal values have equal parts
        return other instanceof Fraction f && numerator.equals(f.numerator) && denominator.equals(f.denominator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numerator, denominator);
    }

    /** The stored parts, for tests and messages: 3/4, -1/2, or 5 when the denominator is 1. */
    @Override
    public String toString() {
        return denominator.equals(BigInteger.ONE) ? numerator.toString() : numerator + "/" + denominator;
    }
}
