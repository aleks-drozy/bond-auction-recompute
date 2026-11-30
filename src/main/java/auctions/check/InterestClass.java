package auctions.check;

/**
 * The accrued interest class of a record (docs/MODEL.md section 7). The first five are for a published figure and are
 * tried in this order; the last two are for a figure that is not published.
 */
public enum InterestClass {
    BOTH_ORDERS("matches both orders"), DAILY_DECIMAL_ONLY("matches only the nine-place daily decimal order"),
    EXACT_ONLY("matches only the exact order"),
    TIE_LOWER_NEIGHBOUR("matches neither; the exact value is a tie at five places and the published figure is the"
            + " lower neighbour"),
    NEITHER("matches neither"),
    NOT_PUBLISHED_NONE_ACCRUED("not published; the model accrues none"),
    NOT_PUBLISHED_BUT_ACCRUED("not published, though the model accrues some");

    private final String words;

    InterestClass(String words) {
        this.words = words;
    }

    /** The printed words of the class. */
    public String words() {
        return words;
    }
}
