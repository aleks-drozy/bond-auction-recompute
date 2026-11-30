package auctions.exact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Fixed cases for Fraction, and seeded runs against BigDecimal at 200 significant digits (criterion 7). */
class FractionTest {

    /** 200 significant digits, far more than any value drawn here needs. */
    private static final MathContext DIGITS = new MathContext(200);
    private static final BigDecimal HALF = new BigDecimal("0.5");
    private static final long SEED = 20261130L;
    private static final int RUNS = 600;

    /**
     * Each run draws two fractions, the first a tie at a drawn number of places in one run of three, and an exponent
     * from 0 to 6. The first fraction and each result of plus, minus, times, dividedBy and pow must be in lowest
     * terms with a positive denominator, equal the BigDecimal result to within 10^-180 of the sizes involved, and,
     * at 0 to 12 places, round half up and test as a tie as BigDecimal does from the same value. Every run draws
     * from the seeded generator.
     */
    @Test
    void seededRunsFindNoDisagreementWithBigDecimalAt200Digits() {
        Random random = new java.util.Random(SEED);
        for (int run = 0; run < RUNS; run++) {
            Fraction a = run % 3 == 0 ? tie(random) : drawn(random);
            Fraction b = drawn(random);
            int e = random.nextInt(7);
            BigDecimal x = decimal(a);
            BigDecimal y = decimal(b);
            String what = "run " + run + ": " + a + " and " + b + ", exponent " + e;
            assertEquals(x.compareTo(y), a.compareTo(b), what);
            Fraction[] got = {a, a.plus(b), a.minus(b), a.times(b), a.dividedBy(b), a.pow(e)};
            BigDecimal[] want = {x, x.add(y, DIGITS), x.subtract(y, DIGITS), x.multiply(y, DIGITS),
                x.divide(y, DIGITS), x.pow(e, DIGITS)};
            for (int i = 0; i < got.length; i++) {
                BigInteger[] parts = parts(got[i]);
                assertTrue(parts[1].signum() > 0 && parts[0].gcd(parts[1]).equals(BigInteger.ONE), what);
                BigDecimal exact = decimal(got[i]);
                BigDecimal slack = exact.abs().add(x.abs()).add(y.abs()).add(BigDecimal.ONE).movePointLeft(180);
                assertTrue(exact.subtract(want[i]).abs().compareTo(slack) <= 0, what + ", result " + i);
                assertEquals(exact.signum(), got[i].signum(), what);
                for (int places = 0; places <= 12; places++) {
                    assertEquals(exact.setScale(places, RoundingMode.HALF_UP), got[i].roundHalfUp(places), what);
                    boolean tie = exact.movePointRight(places).remainder(BigDecimal.ONE).abs().compareTo(HALF) == 0;
                    assertEquals(tie, got[i].isTieAt(places), what + ", result " + i + ", places " + places);
                }
            }
        }
        System.out.println("FractionTest: no disagreement found in " + RUNS + " seeded runs against BigDecimal at"
                + " 200 digits; all " + RUNS + " of them used randomness (seed " + SEED + ").");
    }

    /** A numerator of up to 12 digits with either sign, over a denominator from 1 to 10^6. */
    private static Fraction drawn(Random random) {
        long top = random.nextLong(1, 1_000_000_000_000L);
        return Fraction.of(random.nextBoolean() ? top : -top, random.nextLong(1, 1_000_001L));
    }

    /** A value exactly halfway between two neighbouring multiples of 10^-p, for p from 0 to 8, with either sign. */
    private static Fraction tie(Random random) {
        long odd = 2 * random.nextLong(0, 1_000_000_000L) + 1;
        long twiceScale = 2 * BigInteger.TEN.pow(random.nextInt(9)).longValueExact();
        return Fraction.of(random.nextBoolean() ? odd : -odd, twiceScale);
    }

    /** The stored numerator and denominator, read from toString. */
    private static BigInteger[] parts(Fraction f) {
        String[] s = f.toString().split("/");
        return new BigInteger[] {new BigInteger(s[0]), s.length == 1 ? BigInteger.ONE : new BigInteger(s[1])};
    }

    /** The value at 200 significant digits: exact when it ends within them. */
    private static BigDecimal decimal(Fraction f) {
        BigInteger[] parts = parts(f);
        return new BigDecimal(parts[0]).divide(new BigDecimal(parts[1]), DIGITS);
    }

    @Test
    void aTieAtFivePlacesRoundsUp() {
        Fraction f = Fraction.of(1, 64);
        assertEquals(new BigDecimal("0.015625"), f.roundHalfUp(6));
        assertTrue(f.isTieAt(5));
        assertEquals(new BigDecimal("0.01563"), f.roundHalfUp(5));
        Fraction published = Fraction.parseDecimal("21.787505");
        assertTrue(published.isTieAt(5));
        assertEquals(new BigDecimal("21.78751"), published.roundHalfUp(5));
    }

    @Test
    void aTieAtSixPlacesRoundsUpAndANegativeTieRoundsAwayFromZero() {
        assertTrue(Fraction.of(1, 128).isTieAt(6));
        assertEquals(new BigDecimal("0.007813"), Fraction.of(1, 128).roundHalfUp(6));
        assertEquals(new BigDecimal("99.123457"), Fraction.parseDecimal("99.1234565").roundHalfUp(6));
        assertEquals(new BigDecimal("-0.007813"), Fraction.of(-1, 128).roundHalfUp(6));
    }

    @Test
    void nearTiesJustBelowAndAboveAHalfAreNotTies() {
        Fraction tie = Fraction.of(1, 128);
        Fraction tiny = Fraction.of(1, 1_000_000_000_000_000_000L);
        Fraction below = tie.minus(tiny);
        Fraction above = tie.plus(tiny);
        assertFalse(below.isTieAt(6));
        assertFalse(above.isTieAt(6));
        assertEquals(new BigDecimal("0.007812"), below.roundHalfUp(6));
        assertEquals(new BigDecimal("0.007813"), above.roundHalfUp(6));
    }

    @Test
    void everyOperationEndsInLowestTermsWithAPositiveDenominator() {
        // toString prints the stored numerator and denominator, and the numerator alone only when the denominator is 1
        assertEquals("-3/4", Fraction.of(6, -8).toString());
        assertEquals("0", Fraction.of(0, -5).toString());
        assertEquals("1/2", Fraction.of(1, 6).plus(Fraction.of(1, 3)).toString());
        assertEquals("1/2", Fraction.of(3, 4).minus(Fraction.of(1, 4)).toString());
        assertEquals("0", Fraction.of(1, 3).minus(Fraction.of(1, 3)).toString());
        assertEquals("1/2", Fraction.of(2, 3).times(Fraction.of(3, 4)).toString());
        assertEquals("-1/2", Fraction.of(1, 4).dividedBy(Fraction.of(-1, 2)).toString());
        assertEquals("1/8", Fraction.of(2, 4).pow(3).toString());
        assertEquals("5/2", Fraction.parseDecimal("2.50").toString());
        assertEquals("0", Fraction.parseDecimal("0.000").toString());
    }

    @Test
    void powOfZeroIsOneAndPowIsBoundedFromZeroTo200() {
        assertEquals(Fraction.of(1), Fraction.of(7, 3).pow(0));
        assertEquals(Fraction.of(1), Fraction.of(0).pow(0));
        assertEquals(Fraction.of(7, 3), Fraction.of(7, 3).pow(1));
        assertEquals("1594323/8192", Fraction.of(3, 2).pow(13).toString());
        assertEquals("1/" + BigInteger.TWO.pow(200), Fraction.of(1, 2).pow(200).toString());
        assertThrows(IllegalArgumentException.class, () -> Fraction.of(1, 2).pow(201));
        assertThrows(IllegalArgumentException.class, () -> Fraction.of(1, 2).pow(-1));
    }

    @Test
    void divisionByZeroIsRefused() {
        assertThrows(ArithmeticException.class, () -> Fraction.of(1).dividedBy(Fraction.of(0)));
        assertThrows(ArithmeticException.class, () -> Fraction.of(1).dividedBy(Fraction.of(3).minus(Fraction.of(3))));
        assertThrows(ArithmeticException.class, () -> Fraction.of(1, 0));
    }

    @Test
    void parseDecimalReadsPlainDecimalsExactly() {
        assertEquals("367403/1000000", Fraction.parseDecimal("0.367403").toString());
        assertEquals("100", Fraction.parseDecimal("100").toString());
        assertEquals("15/2", Fraction.parseDecimal("007.50").toString());
        assertEquals(Fraction.of(1234567890123456789L, 100), Fraction.parseDecimal("12345678901234567.89"));
    }

    @Test
    void parseDecimalRefusesAnythingButDigitsWithOneOptionalPoint() {
        List<String> refused = List.of("", ".5", "5.", "1.2.3", "-1", "+1", "1e5", " 1", "1 ", "1,5", "0x1A",
                String.valueOf((char) 0x0661), "123456789012345678901");
        for (String text : refused) {
            assertThrows(IllegalArgumentException.class, () -> Fraction.parseDecimal(text), "[" + text + "]");
        }
        assertThrows(IllegalArgumentException.class, () -> Fraction.parseDecimal(null));
    }

    @Test
    void equalValuesAreEqualAndOrderIsByValue() {
        assertEquals(Fraction.of(1, 2), Fraction.of(2, 4));
        assertEquals(Fraction.of(1, 2), Fraction.parseDecimal("0.5"));
        assertEquals(Fraction.of(1, 2).hashCode(), Fraction.parseDecimal("0.50").hashCode());
        assertNotEquals(Fraction.of(1, 2), Fraction.of(-1, 2));
        assertTrue(Fraction.of(1, 3).compareTo(Fraction.of(1, 2)) < 0);
        assertTrue(Fraction.of(-1, 2).compareTo(Fraction.of(1, 3)) < 0);
        assertEquals(0, Fraction.of(5, 10).compareTo(Fraction.of(1, 2)));
        assertEquals(-1, Fraction.of(3, -4).signum());
        assertEquals(0, Fraction.of(0, 7).signum());
        assertEquals(1, Fraction.of(-3, -4).signum());
    }

    @Test
    void roundingShowsEveryPlaceAndRefusesPlacesOutside0To200() {
        assertEquals(new BigDecimal("1.500000"), Fraction.of(3, 2).roundHalfUp(6));
        assertEquals(new BigDecimal("0.00000"), Fraction.of(0).roundHalfUp(5));
        assertEquals(new BigDecimal("0.6666666667"), Fraction.of(2, 3).roundHalfUp(10));
        assertEquals(new BigDecimal("-0.6666666667"), Fraction.of(-2, 3).roundHalfUp(10));
        assertTrue(Fraction.of(5, 2).isTieAt(0));
        assertEquals(new BigDecimal("3"), Fraction.of(5, 2).roundHalfUp(0));
        assertEquals(new BigDecimal("-3"), Fraction.of(-5, 2).roundHalfUp(0));
        assertThrows(IllegalArgumentException.class, () -> Fraction.of(1, 3).roundHalfUp(-1));
        assertThrows(IllegalArgumentException.class, () -> Fraction.of(1, 3).roundHalfUp(201));
        assertThrows(IllegalArgumentException.class, () -> Fraction.of(1, 3).isTieAt(201));
    }
}
