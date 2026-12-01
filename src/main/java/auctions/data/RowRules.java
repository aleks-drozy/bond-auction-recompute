package auctions.data;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The rules of docs/FORMAT.md section 1 for one data line: 19 fields, each kept to its column's rule, then the order
 * of the dates. A line that breaks a rule is refused with its line number and the first problem found.
 */
final class RowRules {

    /** The 19 column names of the header, in file order. */
    static final List<String> COLUMNS = List.of("security_type", "security_term", "auction_date", "issue_date",
            "maturity_date", "dated_date", "first_int_payment_date", "first_int_period", "int_rate", "high_yield",
            "price_per100", "accrued_int_per1000", "accrued_int_per100", "reopening", "inflation_index_security",
            "floating_rate", "int_payment_frequency", "back_dated", "original_issue_date");
    /** The only columns that may hold null, the string for a figure that is not published. */
    static final Set<String> NULLABLE = Set.of("high_yield", "price_per100", "accrued_int_per1000",
            "accrued_int_per100", "original_issue_date");
    static final int MAX_FIELD = 32;
    static final int MAX_DECIMAL = 20;
    static final int MAX_PLACES = 12;

    private static final Pattern DATE = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");
    private static final Pattern DECIMAL = Pattern.compile("[0-9]+(\\.[0-9]{1," + MAX_PLACES + "})?");
    /** A number of years or months has no leading zero, so one term has one spelling and one key (docs/FORMAT.md). */
    private static final Pattern TERM = Pattern.compile("[1-9][0-9]?-Year( [1-9][0-9]?-Month)?");

    private RowRules() {
    }

    /** The auction on one data line, or a refusal naming the line. */
    static Auction auction(String file, int line, String text) {
        // the commas are counted before the line is split, so a line of many commas makes no large array
        long fields = text.chars().filter(c -> c == ',').count() + 1;
        if (fields != COLUMNS.size()) {
            throw new InputException(file, line, COLUMNS.size() + " fields expected, found " + fields);
        }
        // the limit -1 keeps empty fields at the end of the line, so they are counted and refused
        String[] f = text.split(",", -1);
        for (int i = 0; i < f.length; i++) {
            String problem = fieldProblem(COLUMNS.get(i), f[i]);
            if (problem != null) {
                throw new InputException(file, line, problem);
            }
        }
        Auction auction = new Auction(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10], f[11],
                f[12], f[13], f[14], f[15], f[16], f[17], f[18], line);
        String problem = orderProblem(auction);
        if (problem != null) {
            throw new InputException(file, line, problem);
        }
        return auction;
    }

    /** What is wrong with one field, or null when it keeps its column's rule. */
    private static String fieldProblem(String name, String value) {
        if (value.isEmpty()) {
            return name + " is empty";
        }
        if (value.length() > MAX_FIELD) {
            return name + " is longer than " + MAX_FIELD + " characters";
        }
        if (value.equals(Auction.NOT_PUBLISHED)) {
            return NULLABLE.contains(name) ? null : name + " may not be null";
        }
        // a price is compared at six places at most (A8), so a price string with more places is refused, even when
        // the extra places are zeros; only digits and a point match here, so the value prints as it is
        if (name.equals("price_per100") && value.matches("[0-9]+\\.[0-9]{7,}")) {
            return name + " has more than 6 decimal places: " + value;
        }
        return switch (name) {
            case "security_type" -> oneOf(name, value, "Note", "Bond");
            case "security_term" -> TERM.matcher(value).matches() ? null
                    : name + " is not a term such as 10-Year or 9-Year 10-Month: " + shown(value);
            case "auction_date", "issue_date", "maturity_date", "dated_date", "first_int_payment_date",
                    "original_issue_date" -> dateProblem(name, value);
            case "first_int_period" -> oneOf(name, value, "Normal", "Short", "Long");
            case "int_rate", "high_yield", "price_per100", "accrued_int_per1000", "accrued_int_per100" ->
                    DECIMAL.matcher(value).matches() && value.length() <= MAX_DECIMAL ? null
                            : name + " is not digits with one optional point, at most " + MAX_PLACES + " places and "
                                    + MAX_DECIMAL + " characters: " + shown(value);
            case "reopening", "back_dated" -> oneOf(name, value, "Yes", "No");
            case "inflation_index_security", "floating_rate" -> oneOf(name, value, "No");
            case "int_payment_frequency" -> oneOf(name, value, "Semi-Annual");
            default -> throw new IllegalStateException("no rule for column " + name);
        };
    }

    private static String oneOf(String name, String value, String... allowed) {
        return List.of(allowed).contains(value) ? null
                : name + " must be " + String.join(" or ", allowed) + ", not " + shown(value);
    }

    private static String dateProblem(String name, String value) {
        String problem = name + " is not a real date written yyyy-mm-dd: " + shown(value);
        if (!DATE.matcher(value).matches()) {
            return problem;
        }
        try {
            // LocalDate.parse reads ISO dates strictly, so 2023-02-29 and 2023-13-01 are refused
            LocalDate.parse(value);
            return null;
        } catch (DateTimeException e) {
            return problem;
        }
    }

    /** The order checks, made once every field has passed its own rule. */
    private static String orderProblem(Auction a) {
        LocalDate issue = a.issueDate();
        if (!issue.isAfter(a.auctionDate())) {
            return "the issue date " + issue + " is not after the auction date " + a.auctionDate();
        }
        LocalDate maturity = a.maturityDate();
        if (maturity.isBefore(issue.plusMonths(6)) || maturity.isAfter(issue.plusYears(31))) {
            return "the maturity date " + maturity + " is not 6 months to 31 years after the issue date " + issue;
        }
        if (a.datedDate().isAfter(issue)) {
            return "the dated date " + a.datedDate() + " is after the issue date " + issue;
        }
        // the coupon schedule is searched back 31 years and one half-year from maturity, so it reaches every dated
        // date that passes this check, and both accrued interest orders can be worked out for the record
        if (a.datedDate().isBefore(maturity.minusYears(31))) {
            return "the dated date " + a.datedDate() + " is more than 31 years before the maturity date " + maturity;
        }
        return null;
    }

    /** A value or file name for a message, with any character outside printable ASCII shown as ?, so it prints. */
    static String shown(String value) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            text.append(c >= ' ' && c <= '~' ? c : '?');
        }
        return text.toString();
    }
}
