# Bond Auction Recompute: assumptions

These orders were fixed in this file before this repo's first run on the data, after an exploratory comparison of the
same copy made outside this repo. A2(c) and A3(b) were added or kept after that comparison, to account for named
records. The commit order of this file and the code is checked; that check shows the order of commits only, not that
the orders were chosen without seeing the data.

Every entry carries one of two labels, and an entry that mixes both carries one label per part:

- **From a cited source:** taken from the named section of 31 CFR Part 356, Appendix B, or of the Fiscal Data API
  documentation, and applied as stated (`SOURCES.md`).
- **Model's own choice:** this repo's own choice or reading, stated in no cited source. Where it rests on something
  seen in the dated copy of the data, the entry says so.

Any later change to A1, A2, A3 or A8 needs an entry in `DECISIONS.md` with the reason. When a gap or an ambiguity is
found, an entry here is added or clarified, and the change is logged in `DECISIONS.md`.

## A1. Rounding

**Model's own choice (an assumption).** "Normal rounding procedures" (II, Definitions, the definition of P; I.D.4) is
read as round half up. A value exactly halfway between two neighbours goes to the larger one; every value rounded here
is positive. Java's `RoundingMode.HALF_UP` has the same meaning. The cited text does not define the phrase.

## A2. Price orders

Fixed in this file before this repo's first run on the data, after an exploratory comparison of the same copy made
outside this repo.

- **(a) Rounded once. From a cited source** (II, Definitions, the definition of P, which is rounded to six places):
  ((P + A) - A), exact, rounded half up to six places.
- **(b) An order modelled on the worked example. From a cited source** (II.D, Resolution, steps 4 to 6, where (P + A)
  and A are each printed to six places and P is their difference): (P + A) and A are each rounded half up to six
  places, then subtracted. **Model's own choice:** every other intermediate is exact. The example also prints
  1 + (r/s)(i/2) to nine places and v^n and a_n to ten; this order does not round them. This order is modelled on the
  example; it says nothing about how any publisher computes.
- **(c) Published interest stand-in. Model's own choice.** (P + A) rounded half up to six places, minus the published
  accrued interest per $1,000 divided by 10. It is a cross-field check, not a statement of how anyone computes.
  **Added after the exploratory comparison,** to account for one named record: the reopening auctioned on 2015-09-10.

## A3. Accrued interest orders

- **The accrual period. From a cited source** (I.D.1 to I.D.3): interest accrued before the issue date is paid as
  accrued interest, and a period that falls in two half-years is split between them. **Model's own choice:** the
  period runs from the dated date to the issue date and is split at the coupon dates of the schedule in A4.
- **(a) Exact. From a cited source** (I.D.2, I.D.4): the sum over the half-years of (C/2) x 10 x (days accrued in the
  half-year) / (days in the half-year), rounded half up to five places for a $1,000 par amount. **Model's own
  choice:** the sum is kept exact until that one rounding.
- **(b) Nine-place daily decimal. From a cited source** (I.A.2, Table 2, and both I.D examples): each half-year's
  daily decimal, (C/2) x 10 / (days in the half-year), is rounded half up to nine places, as Table 2 lists it. It is
  multiplied by the days, the products are summed exactly, and the sum is rounded half up to five places. **Kept in
  scope after the exploratory comparison,** because one named record matches only under it: the reopening auctioned
  on 2026-10-21.
- That Table 2 rounds rather than cuts at nine places is checked in the golden cases (`cases/table2` and
  `cases/NOTES.md`) on at least one printed decimal whose tenth decimal digit is 5 or more.

The two record names in A2(c) and A3(b) are the only data from outside this repo's own run that appear in this repo.
They name records, they are labelled as what the exploratory comparison found, and they carry no count. Every count,
and the full membership of each class, comes from this repo's run, in `docs/NUMBERS.md`.

## A4. The coupon schedule

**From a cited source** (II, Definitions): coupon frequency dates are the two semiannual dates based on the maturity
date. **Model's own choice, a reading:** with a month-end maturity, every coupon date is the last day of its month;
otherwise every coupon date falls on the maturity's day of the month, moved to the month's last day when the month is
shorter. This reading rests on I.A.1, examples (2) and (3) of half-year periods, and on the last-day columns of
Table 1 (I.A.2). The general statement is this repo's reading, not the regulation's.

## A5. r, s, n and the day count

**From a cited source** (II, Definitions; the day-count wording of I.A.3 and the I.D examples): r is the days from the
issue date to the first interest payment; s is the days in the full semiannual period ending on that payment; n is
the full semiannual periods from the issue date to maturity, one less when the issue date is a coupon frequency date.
Days are counted from, but not including, the start date, to and including the end date. In this repo's terms
(`MODEL.md` section 3): r is the days from the issue date to next, s the days from prev to next, and n the full
half-years from next to maturity, which is the same count.

## A6. Which records fit the model

**From a cited source** (II.D): its formula covers (1) a security reopened during a regular interest period, whose
price includes predetermined accrued interest, and (2) a new security accruing interest from the coupon frequency
date just before its issue date. With r = s it is II.A's formula. **Model's own choice:** a record fits the model when
its first interest period is `Normal` and its dated date is prev. A record that does not fit is classed
`OUTSIDE_MODEL` and never forced into the formula. It still gets an interest class, from the accrual period of A3.

## A7. A yield of zero

**From a cited source** (II, Definitions, special case): with i = 0, a_n = n.

## A8. The six-place boundary

**Model's own choice, resting on an observation of the copy, not on any statement of publisher practice.** Price
strings in the copy drop trailing zeros. The six-place boundary is the earliest auction date in the file with a
six-place price string; the run finds it and prints it in `docs/NUMBERS.md`. From that date on, a shorter price string
is zero-padded to six places and compared at six. Before it, every price is zero-padded to three places and compared
at three. This repo never uses a class that compares at the number of places a string happens to show.

## A9. Published accrued interest

**Model's own choice, resting on an observation of the copy.** Accrued interest strings carry ten decimal places.
They are compared by value with the five-place result. In the trace, a published accrued interest is printed with the
zeros after the fifth decimal place removed.

## A10. `null`

**From a cited source** (Fiscal Data API documentation): a missing value is returned as the string `null`. **Model's
own choice:** `null` means the figure is not published.

## A11. The headline record

**Model's own choice.** The headline record is the most recent auction whose price class is `WORKED_ORDER` and whose
coupon, high yield, price and accrued interest are all published. "Most recent" means the latest auction date, then
the latest issue date, then the security term that comes first in text order.

- If no record qualifies, the headline is the most recent reopening with all four published, and the README result
  sentence says nothing about the worked-example order. (Clarified after the review of the output layer: the result
  sentence counts every price compared at six places, whichever record is the headline, and leaves out a clause whose
  count is 0. So it says nothing about the worked-example order when no record is `WORKED_ORDER`, which is the case
  this bullet was written for. Where a record is `WORKED_ORDER` but none qualifies as the headline, the headline is a
  reopening and the sentence still gives that count, so that its counts add up to the total it names. On the copy
  read on 2026-11-26 a `WORKED_ORDER` record qualifies.)
- A record whose accrued interest is published as the lower neighbour of a tie is never the headline: its exact sum
  is a tie at five places and the published figure is the lower of the two neighbours, whatever its interest class.
  (Clarified after the first run: this entry first said "a record whose interest class is `TIE_LOWER_NEIGHBOUR`",
  which leaves out such a record when it also matches the nine-place daily decimal order and is classed
  `DAILY_DECIMAL_ONLY`.)
- Either record also fits the model and so has a trace, the calculation the demo prints: its first interest period
  is `Normal` and its dated date is prev (A6). (Clarified after the first run; on the copy read on 2026-11-26 the
  headline is the same.)
- The README result sentence never rests on a record with a `null` yield or price.

## A12. A dated copy

**Model's own choice, resting on an observation of the copy.** Every figure describes the copy read on 2026-11-26.
The publisher may correct records later.

## A13. Scope

**Model's own choice.** Fixed-rate notes and bonds with semiannual interest only. Bills, inflation-protected
securities and floating-rate notes are out of scope, and the reader refuses a record of any of these kinds.
