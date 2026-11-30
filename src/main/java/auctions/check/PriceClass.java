package auctions.check;

/**
 * The price class of a record (docs/MODEL.md section 7), tried in this order; the first that applies names the class.
 * ONCE to DIFFERS are decided at six places, from the six-place boundary on; the last two at three places, before it.
 */
public enum PriceClass {
    NOT_PUBLISHED("not published"), OUTSIDE_MODEL("outside the model"),
    ONCE("matches rounded once"), WORKED_ORDER("matches only with the worked-example order"),
    PUBLISHED_INTEREST("matches only with the published interest figure"), DIFFERS("differs"),
    THREE_PLACE("matches at three places, before six-place prices began"),
    THREE_PLACE_DIFFERS("differs at three places");

    private final String words;

    PriceClass(String words) {
        this.words = words;
    }

    /** The printed words of the class. */
    public String words() {
        return words;
    }
}
