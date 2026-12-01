# Bond Auction Recompute: the model

What this repo computes for each auction record, and how it puts each published figure into one class. Every choice
behind these steps is in `ASSUMPTIONS.md` with its label (A1 to A13). The file formats and the trace layout are in
`FORMAT.md`, and the sources in `SOURCES.md`. The regulation is 31 CFR Part 356, Appendix B, cited by section only.

All arithmetic on figures is exact: every value below is a fraction of two whole numbers, kept in lowest terms. A value
is rounded only where an order in section 6 says so, and every rounding is half up (A1).

## 1. Records

A record is one row of `data/auctions-fixed-rate.csv`: one fixed-rate note or bond auction in a dated copy of public
auction results, read on 2026-11-26 and converted to CSV (`SOURCES.md`). Its key is (auction date, security term,
issue date). The reader refuses a file in which two rows share a key.

The model uses these fields of a record:

- C, the coupon per 100 a year (`int_rate`);
- the high yield in percent a year (`high_yield`); i is the high yield divided by 100;
- the auction, issue, maturity and dated dates;
- the first interest period (`first_int_period`);
- the published price per 100 (`price_per100`) and the published accrued interest per $1,000
  (`accrued_int_per1000`).

`null` in a field means that the figure is not published (A10).

## 2. The coupon schedule (A4)

A record's coupon schedule is its coupon frequency dates: the semiannual dates counted back from the maturity date
(II, Definitions).

- With a month-end maturity, every coupon date is the last day of its month.
- Otherwise every coupon date falls on the maturity's day of the month, moved to the month's last day when the month
  is shorter.

## 3. One record's quantities (A5)

- prev is the coupon date on or before the issue date.
- next is the first coupon date after the issue date.
- r is the number of days from the issue date to next.
- s is the number of days from prev to next.
- n is the number of full half-years from next to maturity. This is II's n: the full semiannual periods from the
  issue date to maturity, one less when the issue date is itself a coupon date.

Days are counted from, but not including, the first date, to and including the second.

A record fits the model when its first interest period is `Normal` and its dated date is prev (A6). When the issue
date is a coupon date, prev is the issue date, r equals s and A below is 0.

## 4. The price formula (II.D, which is II.A when r = s)

II.D covers a reopening during a regular interest period, whose price includes predetermined accrued interest, and a
new issue that accrues interest from the coupon frequency date just before its issue date. For a record that fits the
model:

- v = 1 / (1 + i/2);
- v^n is v raised to the power n, exactly;
- a_n = (1 - v^n) / (i/2), or a_n = n when i = 0 (A7);
- A = ((s - r)/s)(C/2), the interest accrued per 100;
- (P + A) = (C/2 + (C/2)a_n + 100v^n) / (1 + (r/s)(i/2)).

The formula is II.D's, (P + A)[1 + (r/s)(i/2)] = C/2 + (C/2)a_n + 100v^n, solved for (P + A). With r = s, A is 0 and
the formula is II.A's.

## 5. Accrued interest per $1,000 (I.D)

The accrual period runs from the dated date to the issue date (A3). Over each half-year of the coupon schedule that
the period touches, the interest is (C/2) x 10 x (days of the period inside that half-year) / (days in that
half-year), and the parts are summed. For a record that fits the model the period lies inside one half-year, from prev
to the issue date. Example I.D (2) spans two half-years, and its golden case tests the sum.

## 6. The orders (A2 and A3)

Price per 100, where P = (P + A) - A:

1. Rounded once (A2(a)): ((P + A) - A), exact, rounded half up to six places.
2. The worked-example order (A2(b)), an order modelled on the worked example of II.D: (P + A) rounded half up to six
   places, minus A rounded half up to six places. Every other intermediate is exact.
3. The published interest stand-in (A2(c)): (P + A) rounded half up to six places, minus the published accrued
   interest per $1,000 divided by 10. Tried only where accrued interest is published.

Accrued interest per $1,000:

1. Exact (A3(a)): the sum of section 5, exact, rounded half up to five places.
2. Nine-place daily decimal (A3(b)): for each half-year, the daily decimal (C/2) x 10 / (days in the half-year) is
   rounded half up to nine places, multiplied by the days of the period inside that half-year, and the products are
   summed exactly; the sum is rounded half up to five places.

## 7. The classes

Each record gets exactly one price class and exactly one interest class. The classes are tried in the order listed,
and the first that applies names the class. Each class is named by a code identifier, with its printed words in
brackets.

Published figures are compared by value. Zero-padding a published price to six or three places changes only how it
is written, never its value (A8, A9).

### Price per 100

The six-place boundary is the earliest auction date in the file whose published price string has six decimal places
(A8). If no price string has six places, there is no boundary and every price is compared at three places.

- `NOT_PUBLISHED` ("not published"): `price_per100` or `high_yield` is `null`.
- `OUTSIDE_MODEL` ("outside the model"): the first interest period is not `Normal`, or the dated date is not prev
  (A6).
- For an auction on or after the boundary, the published price, zero-padded to six places, is compared with:
  1. `ONCE` ("matches rounded once"): order 1;
  2. `WORKED_ORDER` ("matches only with the worked-example order"): order 2;
  3. `PUBLISHED_INTEREST` ("matches only with the published interest figure"): order 3, only where accrued interest
     is published;
  4. `DIFFERS` ("differs"): none of the three.
- For an auction before the boundary, the published price, zero-padded to three places, is compared with
  ((P + A) - A) rounded half up once, to three places:
  - `THREE_PLACE` ("matches at three places, before six-place prices began");
  - `THREE_PLACE_DIFFERS` ("differs at three places").

  A price string with more than three places before the boundary is still compared by value with that three-place
  figure, so it differs unless its extra places are zeros. On the copy read on 2026-11-26 no price string before the
  boundary has more than three places, and `WholeSliceTest` checks that.

  The reader refuses a price string with more than six decimal places (`FORMAT.md` section 1). So no price is compared
  at more than six places, and the boundary, which goes by the places a string shows, cannot miss a six-place value
  written with more places.

### Accrued interest per $1,000

Where it is published, it is compared with the two orders of section 6. Both orders are worked out for every such
record: the reader refuses a dated date more than 31 years before the maturity date (`FORMAT.md` section 1), and the
coupon schedule is searched half a year further back than that. The classes:

- `BOTH_ORDERS` ("matches both orders");
- `DAILY_DECIMAL_ONLY` ("matches only the nine-place daily decimal order");
- `EXACT_ONLY` ("matches only the exact order");
- `TIE_LOWER_NEIGHBOUR` ("matches neither; the exact value is a tie at five places and the published figure is the
  lower neighbour"): the exact sum lies exactly halfway between two neighbouring five-place values, and the published
  figure equals the lower of the two;
- `NEITHER` ("matches neither").

Where it is `null`:

- `NOT_PUBLISHED_NONE_ACCRUED` ("not published; the model accrues none"): the exact sum is 0;
- `NOT_PUBLISHED_BUT_ACCRUED` ("not published, though the model accrues some").

### The cross-field check

`PUBLISHED_INTEREST` exists so that an accrued-interest figure that matches neither order is not counted a second time
as a price that differs. The check: every record whose price class is `PUBLISHED_INTEREST` has an interest class of
`TIE_LOWER_NEIGHBOUR` or `NEITHER`. If this check ever fails, the failure and its handling are logged in
`DECISIONS.md`.

## 8. The headline record (A11)

The headline record is the one whose calculation the demo and the README show. It is the most recent auction whose
price class is `WORKED_ORDER` and whose coupon, high yield, price and accrued interest are all published. If no record
qualifies, it is the most recent reopening with all four published. The result sentence counts every price compared
at six places, whichever record is the headline, and says nothing about the worked-example order when no record is
`WORKED_ORDER`. `ASSUMPTIONS.md` A11 gives the full rule.

## 9. Counts

Every count, the six-place boundary date and the keys of the rarer classes come from this repo's own run, in
`docs/NUMBERS.md`. None is written into this file.
