package auctions.data;

import auctions.exact.Fraction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * One row of data/auctions-fixed-rate.csv: one fixed-rate note or bond auction (docs/MODEL.md section 1). The 19
 * strings are kept exactly as published, each named after its column; where a typed accessor below has the plain
 * name, the string's name ends in Text, so issueDateText is the string and issueDate() the date. line is the row's
 * line number in the file. For a record the reader made, the typed accessors cannot fail, as AuctionCsvReader has
 * checked every string of it; the public constructor itself takes the strings unchecked.
 */
public record Auction(String securityType, String securityTerm, String auctionDateText, String issueDateText,
        String maturityDateText, String datedDateText, String firstIntPaymentDate, String firstIntPeriod,
        String intRate, String highYieldText, String pricePer100, String accruedIntPer1000, String accruedIntPer100,
        String reopening, String inflationIndexSecurity, String floatingRate, String intPaymentFrequency,
        String backDated, String originalIssueDate, int line) {

    /** The string the data file writes for a figure that is not published (docs/ASSUMPTIONS.md A10). */
    public static final String NOT_PUBLISHED = "null";

    public LocalDate auctionDate() {
        return LocalDate.parse(auctionDateText);
    }

    public LocalDate issueDate() {
        return LocalDate.parse(issueDateText);
    }

    public LocalDate maturityDate() {
        return LocalDate.parse(maturityDateText);
    }

    public LocalDate datedDate() {
        return LocalDate.parse(datedDateText);
    }

    /** C, the coupon per 100 a year, from int_rate. */
    public Fraction coupon() {
        return Fraction.parseDecimal(intRate);
    }

    /** The high yield in percent a year, or empty when it is not published. */
    public Optional<Fraction> highYield() {
        return published(highYieldText).map(Fraction::parseDecimal);
    }

    /** The published price per 100 with the places its string shows, or empty when it is not published. */
    public Optional<BigDecimal> price() {
        // the string constructor holds the published digits exactly: it neither divides nor rounds
        return published(pricePer100).map(BigDecimal::new);
    }

    /** The published accrued interest per $1,000 with the places its string shows, or empty. */
    public Optional<BigDecimal> accruedPer1000() {
        return published(accruedIntPer1000).map(BigDecimal::new);
    }

    public boolean isReopening() {
        return reopening.equals("Yes");
    }

    /** True when the first interest period is Normal, the only kind the model covers. */
    public boolean normalFirstPeriod() {
        return firstIntPeriod.equals("Normal");
    }

    /** The key of docs/MODEL.md section 1: the auction date, the security term and the issue date, space separated. */
    public String key() {
        return auctionDateText + " " + securityTerm + " " + issueDateText;
    }

    private static Optional<String> published(String text) {
        return text.equals(NOT_PUBLISHED) ? Optional.empty() : Optional.of(text);
    }
}
