package auctions.exact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Fixed cases for Fraction. The seeded runs against BigDecimal are a separate test. */
class FractionTest {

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
