package auctions.dates;

import auctions.GoldenCases;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * The coupon schedule against two golden cases, one dynamic test per expected line: the 48 cells of Table 1 (I.A.2),
 * and the month-end schedules computed by the oracle step's program from docs/ASSUMPTIONS.md A4 and A5.
 */
class ScheduleGoldenTest {

    /** A schedule maturing on a cell's end date gives the cell's start as the coupon date before it, and its days. */
    @TestFactory
    List<DynamicTest> tableOneCells() throws IOException {
        return GoldenCases.eachLine("table1", line -> {
            LocalDate end = LocalDate.parse(line.get("end"));
            LocalDate start = CouponSchedule.fromMaturity(end).onOrBefore(end.minusDays(1));
            return Map.of("start", start, "end", end, "days", CouponSchedule.days(start, end));
        });
    }

    /** prev, next, r, s and n for an issue date and a maturity date (docs/MODEL.md section 3). */
    @TestFactory
    List<DynamicTest> monthEndSchedules() throws IOException {
        return GoldenCases.eachLine("month-end", line -> {
            LocalDate issue = LocalDate.parse(line.get("issue"));
            LocalDate maturity = LocalDate.parse(line.get("maturity"));
            CouponSchedule schedule = CouponSchedule.fromMaturity(maturity);
            LocalDate prev = schedule.onOrBefore(issue);
            LocalDate next = schedule.after(issue);
            return Map.of("issue", issue, "maturity", maturity, "prev", prev, "next", next,
                    "r", CouponSchedule.days(issue, next), "s", CouponSchedule.days(prev, next),
                    "n", schedule.halfYearsAfter(next));
        });
    }
}
