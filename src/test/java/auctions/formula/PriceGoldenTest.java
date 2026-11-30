package auctions.formula;

import static org.junit.jupiter.api.Assertions.assertEquals;

import auctions.GoldenCases;
import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 * The price formula against three golden cases, one dynamic test per expected line: examples II.A and II.D, every
 * printed intermediate and P, and the case with a yield of zero computed by the oracle step's program
 * (docs/ASSUMPTIONS.md A7).
 */
class PriceGoldenTest {

    @TestFactory
    List<DynamicTest> exampleIIA() throws IOException {
        return example("II.A");
    }

    @TestFactory
    List<DynamicTest> exampleIID() throws IOException {
        return example("II.D");
    }

    @TestFactory
    List<DynamicTest> yieldOfZero() throws IOException {
        return example("i-zero");
    }

    @Test
    void theThreeOrdersRoundOnlyWhereTheySay() {
        // made-up figures: (P + A) is 100.0000001 and A is 0.0000016, so (P + A) - A is 99.9999985, a tie at six places
        LocalDate day = LocalDate.parse("2026-11-26");
        Fraction zero = Fraction.of(0);
        PriceTrace trace = new PriceTrace(zero, zero, day, day, day, 0, 1, 0, zero, zero, Fraction.of(16, 10_000_000),
                Fraction.of(1_000_000_001L, 10_000_000L));
        assertEquals("99.999999", trace.roundedOnce().toPlainString());
        // 100.000000 less 0.000002
        assertEquals("99.999998", trace.workedOrder().toPlainString());
        // 100.000000 less 0.0000015, not rounded: the published figure over 10 has eleven places here
        assertEquals("99.99999850000", trace.withPublishedInterest(new BigDecimal("0.0000150000")).toPlainString());
    }

    /**
     * The tool's lines in the order the Resolution prints them. A and (P + A) are II.D's, so they are shown only where
     * the issue date is not a coupon date; with i = 0, a_n is the sum of the powers of v, so v is shown too.
     */
    private static List<DynamicTest> example(String name) throws IOException {
        GoldenCases.Line inputs = GoldenCases.inputs(name);
        Fraction yieldPercent = Fraction.parseDecimal(inputs.get("yield")).times(Fraction.of(100));
        CouponSchedule schedule = CouponSchedule.fromMaturity(LocalDate.parse(inputs.get("maturity")));
        PriceTrace trace = PriceFormula.trace(Fraction.parseDecimal(inputs.get("coupon")), yieldPercent,
                LocalDate.parse(inputs.get("issue")), schedule);
        assertEquals(LocalDate.parse(inputs.get("dated")), trace.prev(), name + " fits the model: dated is prev");
        boolean accrues = trace.r() < trace.s();
        List<Map<String, ?>> tool = new ArrayList<>();
        tool.add(Map.of("r", trace.r()));
        tool.add(Map.of("s", trace.s()));
        tool.add(Map.of("n", trace.n()));
        if (trace.yield().signum() == 0) {
            tool.add(Map.of("v", trace.v()));
        }
        tool.add(Map.of("vn", trace.vn()));
        tool.add(Map.of("an", trace.an()));
        if (accrues) {
            tool.add(Map.of("accrued", trace.accrued()));
        }
        tool.add(Map.of("factor", trace.factor()));
        tool.add(Map.of("rhs", trace.rightSide()));
        if (accrues) {
            tool.add(Map.of("p_plus_a", trace.pPlusA()));
        }
        // P as II.D gets it, (P + A) less A at six places each; with A = 0 that is P rounded once, as in II.A
        tool.add(Map.of("price", trace.workedOrder()));
        return GoldenCases.inOrder(name, tool);
    }
}
