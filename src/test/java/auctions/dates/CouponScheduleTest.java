package auctions.dates;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Unit cases worked by hand from docs/ASSUMPTIONS.md A4 and A5. The regulation's tables are golden cases. */
class CouponScheduleTest {

    private static LocalDate d(String iso) {
        return LocalDate.parse(iso);
    }

    @Test
    void aFeb28MaturityInACommonYearIsMonthEndSoFebruaryCouponsMoveToTheLeapDay() {
        CouponSchedule s = CouponSchedule.fromMaturity(d("2027-02-28"));
        assertTrue(s.endOfMonth());
        assertEquals(d("2026-08-31"), s.onOrBefore(d("2026-11-26")));
        assertEquals(d("2027-02-28"), s.after(d("2026-11-26")));
        assertEquals(d("2024-02-29"), s.onOrBefore(d("2024-03-01")));
        assertEquals(181, CouponSchedule.days(d("2026-08-31"), d("2027-02-28")));
        // in a leap year the 28th is not the last day of February, so the 28th rule applies
        CouponSchedule leap = CouponSchedule.fromMaturity(d("2028-02-28"));
        assertFalse(leap.endOfMonth());
        assertEquals(d("2027-08-28"), leap.onOrBefore(d("2027-09-01")));
    }

    @Test
    void aFeb29MaturityGivesAugust31AndFebruary28InACommonYear() {
        CouponSchedule s = CouponSchedule.fromMaturity(d("2028-02-29"));
        assertTrue(s.endOfMonth());
        assertEquals(d("2027-08-31"), s.onOrBefore(d("2027-09-01")));
        assertEquals(d("2028-02-29"), s.after(d("2027-09-01")));
        assertEquals(d("2027-02-28"), s.onOrBefore(d("2027-08-30")));
        assertEquals(2, s.halfYearsAfter(d("2027-02-28")));
        assertEquals(182, CouponSchedule.days(d("2027-08-31"), d("2028-02-29")));
    }

    @Test
    void aNov30MaturityPaysOnMay31NotMay30() {
        CouponSchedule s = CouponSchedule.fromMaturity(d("2031-11-30"));
        assertTrue(s.endOfMonth());
        assertEquals(d("2026-11-30"), s.onOrBefore(d("2026-12-15")));
        assertEquals(d("2027-05-31"), s.after(d("2026-12-15")));
        assertEquals(d("2026-11-30"), s.onOrBefore(d("2027-05-30")));
        assertEquals(9, s.halfYearsAfter(d("2027-05-31")));
        assertEquals(182, CouponSchedule.days(d("2026-11-30"), d("2027-05-31")));
    }

    @Test
    void aMaturityOnThe15thGivesPrevNextRSAndN() {
        CouponSchedule s = CouponSchedule.fromMaturity(d("2036-08-15"));
        assertFalse(s.endOfMonth());
        LocalDate issue = d("2026-11-26");
        assertEquals(d("2026-08-15"), s.onOrBefore(issue));
        assertEquals(d("2027-02-15"), s.after(issue));
        assertEquals(81, CouponSchedule.days(issue, d("2027-02-15")));
        assertEquals(184, CouponSchedule.days(d("2026-08-15"), d("2027-02-15")));
        assertEquals(19, s.halfYearsAfter(d("2027-02-15")));
    }

    @Test
    void anIssueOnACouponDateIsItsOwnPrevSoREqualsSAndNIsOneLess() {
        CouponSchedule s = CouponSchedule.fromMaturity(d("2036-08-15"));
        LocalDate issue = d("2026-08-15");
        LocalDate next = s.after(issue);
        assertEquals(issue, s.onOrBefore(issue));
        assertEquals(d("2027-02-15"), next);
        assertEquals(184, CouponSchedule.days(issue, next));
        assertEquals(20, s.halfYearsAfter(issue));
        assertEquals(19, s.halfYearsAfter(next));
    }

    @Test
    void aMaturityOnThe30thMovesOnlyTheFebruaryCouponAndDoesNotDrift() {
        CouponSchedule s = CouponSchedule.fromMaturity(d("2030-08-30"));
        assertFalse(s.endOfMonth());
        assertEquals(d("2028-02-29"), s.onOrBefore(d("2028-03-01")));
        assertEquals(d("2028-08-30"), s.after(d("2028-03-01")));
        assertEquals(d("2027-02-28"), s.onOrBefore(d("2027-03-01")));
    }

    @Test
    void daysCountFromButNotIncludingTheStartToAndIncludingTheEnd() {
        assertEquals(0, CouponSchedule.days(d("2026-08-31"), d("2026-08-31")));
        assertEquals(1, CouponSchedule.days(d("2026-08-31"), d("2026-09-01")));
        assertEquals(366, CouponSchedule.days(d("2027-12-31"), d("2028-12-31")));
        assertThrows(IllegalArgumentException.class, () -> CouponSchedule.days(d("2026-09-01"), d("2026-08-31")));
    }

    @Test
    void datesOffTheScheduleOrPastItsLimitsAreRefused() {
        CouponSchedule s = CouponSchedule.fromMaturity(d("2036-08-15"));
        assertThrows(IllegalArgumentException.class, () -> s.after(d("2036-08-15")));
        assertThrows(IllegalArgumentException.class, () -> s.halfYearsAfter(d("2027-02-16")));
        assertThrows(IllegalArgumentException.class, () -> s.halfYearsAfter(d("2037-02-15")));
        // 31 years back, and one more half-year for prev, is as far as the search goes
        assertEquals(d("2005-08-15"), s.onOrBefore(d("2005-08-15")));
        assertEquals(d("2005-02-15"), s.onOrBefore(d("2005-08-14")));
        assertThrows(IllegalArgumentException.class, () -> s.onOrBefore(d("2005-02-14")));
    }
}
