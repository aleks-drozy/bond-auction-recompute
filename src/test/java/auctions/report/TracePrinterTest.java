package auctions.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import auctions.check.Classifier;
import auctions.check.Headline;
import auctions.check.Outcome;
import auctions.check.PriceClass;
import auctions.data.Auction;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The trace layout of docs/FORMAT.md section 4, on every record of the data file that has a trace and on fixed cases:
 * the headline record, example II.D, a record before the six-place boundary, a made-up record with the longest term in
 * the data file and prices of 10 characters, a new issue with no published accrued interest, a published accrued
 * interest of 0, and the one DAILY_DECIMAL_ONLY record with a high yield and a price made up for it. The printer
 * refuses a label longer than 44 characters, so every trace built here also shows that no label is longer.
 */
class TracePrinterTest {

    private static final List<Outcome> ALL = SampleOutput.outcomes(Path.of(""));
    private static final Auction MADE_UP = new Auction("Bond", "29-Year 11-Month", "2026-09-10", "2026-09-15",
            "2056-08-15", "2026-08-15", "2027-02-15", "Normal", "6.750000", "1.2340", "123.456789", "1.2345600000",
            "null", "Yes", "No", "No", "Semi-Annual", "Yes", "2026-08-17", 2);
    /** Line 1694 of the data file, which publishes no high yield and no price, with both made up for it. */
    private static final Auction DAILY = new Auction("Bond", "19-Year 10-Month", "2026-10-21", "2026-10-23",
            "2046-08-15", "2026-08-15", "2027-02-15", "Normal", "5.125000", "5.0000", "101.000000", "9.6093700000",
            "null", "Yes", "No", "No", "Semi-Annual", "Yes", "2026-08-31", 1694);

    @Test
    void everyRecordWithATraceIsFifteenLinesOfAtMost100CharactersWithNoTrailingSpace() {
        List<Outcome> traced = ALL.stream().filter(o -> o.trace().isPresent()).toList();
        // a record has a trace unless its price class is NOT_PUBLISHED or OUTSIDE_MODEL, so the loop cannot pass by
        // skipping
        assertEquals(ALL.stream().filter(o -> o.price() != PriceClass.NOT_PUBLISHED
                && o.price() != PriceClass.OUTSIDE_MODEL).count(), traced.size());
        traced.forEach(o -> fits(lines(o)));
    }

    @Test
    void eachFixedCaseIsFifteenLinesOfAtMost100CharactersAndComparesTheWayItsClassDoes() {
        List<String> headline = lines(Headline.pick(ALL));
        List<String> madeUp = lines(Classifier.classify(List.of(MADE_UP)).get(0));
        List<String> before = record("1998-01-27 2-Year 1998-02-02");
        List<String> newIssue = record("2008-04-23 2-Year 2008-04-30");
        List<String> example = TracePrinter.example("II.D", Path.of("cases", "II.D")).lines().toList();
        List.of(headline, madeUp, before, newIssue, example).forEach(TracePrinterTest::fits);
        // the title, the two price lines and the interest line are the widest, each figure inside its 13 columns
        assertEquals(List.of(89, 95, 95, 95), madeUp.stream().map(String::length).filter(n -> n > 88).toList());
        // WORKED_ORDER: rounded once differs, the worked-example order is the same
        assertTrue(headline.get(12).endsWith(" differs") && headline.get(13).endsWith(" same"), headline.get(12));
        assertTrue(before.get(12).endsWith("3 places    99.878       published 99.878       same"), before.get(12));
        assertTrue(before.get(13).endsWith("99.877917    published 99.878       not used"), before.get(13));
        assertTrue(newIssue.get(0).contains(", new issue, "), newIssue.get(0));
        assertEquals(List.of("0.0000000000   (10 places)", "0.000000"), List.of(newIssue.get(8).substring(52),
                newIssue.get(9).substring(52)));
        assertTrue(newIssue.get(14).endsWith(", exact          0.00000      published none"), newIssue.get(14));
        // a published accrued interest of 0, written 0.0000000000 in the data file, is shown with five places (A9)
        assertEquals("        accrued interest per $1,000, exact          0.00000      published 0.00000      same",
                record("1998-03-24 2-Year 1998-03-31").get(14));
        // DAILY_DECIMAL_ONLY: the label names the daily decimal order and the line shows that order's value, 9.60937;
        // the exact sum is the tie 9.609375, which the exact order rounds up to 9.60938
        assertEquals("        accrued interest per $1,000, daily decimal  9.60937      published 9.60937      same",
                lines(Classifier.classify(List.of(DAILY)).get(0)).get(14));
        assertThrows(IllegalArgumentException.class, () -> record("1998-02-10 3-Year 1998-02-17"));
    }

    /** Exactly 15 lines, none over 100 characters and none ending in a space. */
    private static void fits(List<String> trace) {
        assertEquals(15, trace.size(), String.join("\n", trace));
        trace.forEach(line -> assertTrue(line.length() <= 100 && !line.endsWith(" "), "width or space: " + line));
    }

    private static List<String> record(String key) {
        return lines(ALL.stream().filter(o -> o.auction().key().equals(key)).findFirst().orElseThrow());
    }

    private static List<String> lines(Outcome outcome) {
        return TracePrinter.auction(outcome).lines().toList();
    }
}
