package auctions.formula;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

import auctions.GoldenCases;
import auctions.dates.CouponSchedule;
import auctions.exact.Fraction;
import auctions.report.TracePrinter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Every figure of cases/II.D/trace.txt, written by the oracle step, is the figure this repo's code gives, at the places
 * the file shows it, and example II.D printed in the example form is that file once carriage returns are removed:
 * every line, the line count and the final line feed. Two of its figures, the price rounded once and the exact-order
 * accrued interest per $1,000, are not printed in the regulation, so for those two this shows that two programs agree,
 * and no more.
 */
class TraceGoldenTest {

    @Test
    void exampleIIDPrintedInTheExampleFormIsTraceTxt() throws IOException {
        Path folder = GoldenCases.ROOT.resolve("II.D");
        assertEquals(Files.readString(folder.resolve("trace.txt"), UTF_8).replace("\r", ""),
                TracePrinter.example("II.D", folder));
    }

    @Test
    void everyFigureOfTheTraceOfExampleIIDIsTheFigureTheCodeGives() throws IOException {
        GoldenCases.Line in = GoldenCases.inputs("II.D");
        Fraction coupon = Fraction.parseDecimal(in.get("coupon"));
        CouponSchedule schedule = CouponSchedule.fromMaturity(LocalDate.parse(in.get("maturity")));
        PriceTrace t = PriceFormula.trace(coupon, Fraction.parseDecimal(in.get("yield")).times(Fraction.of(100)),
                LocalDate.parse(in.get("issue")), schedule);
        String interest = AccruedInterest.exactOrder(coupon, LocalDate.parse(in.get("dated")), t.issue(), schedule)
                .toPlainString();
        // on each line past the title: the first word after two spaces, the symbol (6 wide) and the label (44 wide)
        List<String> shown = Files.readAllLines(GoldenCases.ROOT.resolve("II.D").resolve("trace.txt"), UTF_8).stream()
                .skip(1).map(line -> line.substring(52).split(" ")[0]).toList();
        String a = t.accrued().roundHalfUp(6).toPlainString();
        String pPlusA = t.pPlusA().roundHalfUp(6).toPlainString();
        assertEquals(List.of(in.get("coupon"), in.get("yield"), "" + t.r(), "" + t.s(), "" + t.n(),
                t.vn().roundHalfUp(10).toPlainString(), t.an().roundHalfUp(10).toPlainString(), a, a, pPlusA, pPlusA,
                t.roundedOnce().toPlainString(), t.workedOrder().toPlainString(), interest), shown);
    }
}
