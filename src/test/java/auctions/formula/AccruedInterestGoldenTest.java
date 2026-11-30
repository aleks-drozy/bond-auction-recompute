package auctions.formula;

import auctions.GoldenCases;
import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Accrued interest against three golden cases, one dynamic test per expected line: the daily decimals of Table 2
 * (I.A.2), and examples I.D (1) and (2) line by line in both orders of docs/ASSUMPTIONS.md A3.
 */
class AccruedInterestGoldenTest {

    @TestFactory
    List<DynamicTest> tableTwoDecimals() throws IOException {
        return GoldenCases.eachLine("table2", line -> {
            Fraction rate = Fraction.parseDecimal(line.get("rate"));
            int days = Integer.parseInt(line.get("days"));
            return Map.of("rate", rate, "days", days, "decimal", AccruedInterest.dailyDecimal(rate, days));
        });
    }

    @TestFactory
    List<DynamicTest> exampleOne() throws IOException {
        return example("I.D-1");
    }

    @TestFactory
    List<DynamicTest> exampleTwo() throws IOException {
        return example("I.D-2");
    }

    /** The tool's lines for an I.D example, in the order the example prints its figures. */
    private static List<DynamicTest> example(String name) throws IOException {
        GoldenCases.Line inputs = GoldenCases.inputs(name);
        Fraction coupon = Fraction.parseDecimal(inputs.get("coupon"));
        LocalDate from = LocalDate.parse(inputs.get("dated"));
        LocalDate to = LocalDate.parse(inputs.get("issue"));
        CouponSchedule schedule = CouponSchedule.fromMaturity(LocalDate.parse(inputs.get("maturity")));
        List<HalfYearPart> parts = AccruedInterest.parts(coupon, from, to, schedule);
        List<Map<String, ?>> tool = new ArrayList<>();
        Fraction sum = Fraction.of(0);
        for (HalfYearPart part : parts) {
            tool.add(Map.of("start", part.halfYearStart(), "end", part.halfYearEnd(), "days", part.halfYearDays(),
                    "decimal", part.dailyDecimal()));
            tool.add(Map.of("start", part.accruedFrom(), "end", part.accruedTo(), "days", part.accruedDays(),
                    "product", part.product()));
            sum = sum.plus(part.product());
        }
        // the example prints a sum only where it adds two products or more
        if (parts.size() > 1) {
            tool.add(Map.of("sum", sum));
        }
        tool.add(Map.of("ai_daily", AccruedInterest.dailyDecimalOrder(coupon, from, to, schedule)));
        tool.add(Map.of("ai_exact", AccruedInterest.exactOrder(coupon, from, to, schedule)));
        return GoldenCases.inOrder(name, tool);
    }
}
