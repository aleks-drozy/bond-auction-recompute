# Bond Auction Recompute

Rebuilds the published prices of fixed-rate US Treasury note and bond auctions from their yields with the regulation's formulas, in a copy dated 2026-11-26.

<!-- sample:start -->
```text
29-Year 10-Month bond, reopening, auctioned 2026-10-08, issued 2026-10-15, due 2056-08-15
  C     coupon per 100, a year                      5.125000
  i     high yield, as a decimal                    0.056180
  r     days, issue date to next coupon             123   2026-10-15 to 2027-02-15
  s     days in that half-year                      184   2026-08-15 to 2027-02-15
  n     full half-years after the next coupon       59
  v^n   1 / (1 + i/2)^n                             0.1950576743   (10 places)
  a_n   (1 - v^n) / (i/2)                           28.6558321715   (10 places)
  A     interest accrued per 100, ((s - r)/s)(C/2)  0.8495244565   (10 places)
        rounded to 6 places                         0.849524
  P+A   (C/2 + (C/2)a_n + 100v^n)/(1 + (r/s)(i/2))  93.7386546868   (10 places)
        rounded to 6 places                         93.738655
  P     price, rounded once: (P+A) - A, 6 places    92.889130    published 92.889131    differs
  P     price, (P+A) and A rounded first            92.889131    published 92.889131    same
        accrued interest per $1,000, exact          8.49524      published 8.49524      same
```
<!-- sample:end -->

Of 1521 auctions priced from 2004-09-29 on, 1346 match the price rounded once, 174 more match only when the price with interest and the interest are each rounded to six places first, and 1 more only with the published interest figure.

This repo has no link to the US Treasury or its Fiscal Data service, and it gives no investment advice. It reads a copy of public auction results taken on 2026-11-26 and converted to CSV, not a live feed.

Commissioned by Alex. Researched, chosen, designed, written and tested by AI agents.

Run it with `.\demo.cmd` on Windows or `./demo.sh` elsewhere. Tested on JDK 26 only; the demo scripts ask for JDK 22 or newer, and the build compiles at release level 21.

## How it works

**The data.** `data/auctions-fixed-rate.csv` is a dated public copy of the US Treasury's auction results for fixed-rate notes and bonds, taken from the Fiscal Data service on 2026-11-26 and converted to CSV once, outside this repo, with one column dropped: the CUSIP identifiers, which are licensed by a third party. Every other field is kept byte for byte as published. `docs/SOURCES.md` gives the query, the licence and the hash of the file.

**The calculation.** For each auction in the copy read on 2026-11-26 whose high yield and price are both published, the price per 100 is rebuilt from that yield with the formula of 31 CFR Part 356, Appendix B, section II.D (II.A when the issue date is a coupon date); the others are classed `NOT_PUBLISHED`, and no price is rebuilt for them. The block at the top of this page is that calculation for the headline record that `docs/ASSUMPTIONS.md` A11 picks: in short, the most recent auction whose price matches only in the order modelled on the worked example, with its coupon, yield, price and accrued interest all published. Each line holds one figure, with its symbol and a plain label. C is the coupon per 100 a year and i the high yield as a decimal. r is the days from the issue date to the next coupon date, and s the days in that half-year. n is the number of full half-years after the next coupon. v^n is 1 / (1 + i/2)^n, a_n is (1 - v^n) / (i/2), and A, the interest accrued per 100, is ((s - r)/s)(C/2). The formula gives (P + A), the price with interest, and P is what is left after A. A figure marked `(10 places)` is the exact value rounded half up to ten places for display; the calculation keeps it exact. The last three lines set two computed prices and the accrued interest per $1,000 beside the published figures and say `same` or `differs`.

**The orders.** The regulation says the price is rounded to six places, and its worked example rounds (P + A) and A to six places before it subtracts them. So a price is worked in two orders: rounded once, ((P + A) - A) rounded to six places (section II, the definition of P), and an order modelled on the worked example, (P + A) and A each rounded to six places first (II.D, Resolution). A third, the published interest stand-in, subtracts the published accrued interest instead of A. In the block at the top, the price rounded once differs from the published price, and the order modelled on the worked example gives the same figure. Accrued interest per $1,000 is worked in two orders from section I.D: the exact sum rounded to five places, and the nine-place daily decimals of Table 2 multiplied by the days. "Normal rounding" is read as round half up, an assumption (`docs/ASSUMPTIONS.md` A1). These orders were fixed in `docs/ASSUMPTIONS.md` before this repo's first run on the data, after an exploratory comparison of the same copy made outside this repo; the published interest stand-in and the daily decimal order were added or kept to account for named records.

**The classes.** Each auction gets one price class and one accrued interest class. Where the figures are published, the first order that matches names the class. Price strings in the copy drop trailing zeros, and six-place prices begin on one date, the six-place boundary. From that date on a price is compared at six places; before it, at three.

**Exact fractions.** Every figure is an exact fraction of two `BigInteger` values, rounded half up only where an order says. A value exactly halfway between two neighbours must stay a tie until it is rounded, and binary floating point cannot hold most decimal fractions exactly, so it cannot tell a tie from a near tie.

More in `docs/MODEL.md`, `docs/FORMAT.md`, `docs/ASSUMPTIONS.md` and `docs/SOURCES.md`.

## How the results were checked

- The golden cases were written by a separate AI agent in a folder without this repo's code; `cases/NOTES.md` says where each expected line comes from. Figures the regulation prints, in its worked examples and tables, are transcribed as printed, including each printed figure that is checked at fewer places because the regulation computed it from already-rounded figures (`cases/NOTES.md` lists them). Figures it does not print (the `month-end` schedules, the `i-zero` case, the exact-order interest values of the two I.D examples and two lines of `cases/II.D/trace.txt`) were computed by that agent's own small Python program, `cases/oracle/oracle.py`, with exact fractions. For those figures the golden tests show that two programs agree, and no more.
- That program was written without sight of this repo's code and before the price and accrued-interest code existed. The fraction, coupon-schedule and reader code already existed and was not shown to the agent. Its output and the SHA-256 of both files were committed with the cases, before the price and accrued-interest code. The program file itself was committed after that code passed its golden tests, and until then the agents writing that code were told not to open it. That was an instruction to agents, not an enforced barrier. This is a statement of commit order only.
- The program is Python, standard library only. Python is not needed to build, test or run the demo, and nothing in the build, the tests, the demo or the workflow file runs it. It covers the worked examples and the constructed cases only and never reads the auction data. To rerun it, copy `cases/oracle/oracle.py` into an empty folder, run `python -I oracle.py` there and compare the `oracle-output.txt` it writes with `cases/oracle/oracle-output.txt`.
- Any change to the program or its output after they were first copied in is listed in `DECISIONS.md`.
- One check made before the cases were copied in did not pass. The agent that wrote the cases was told to run nothing but its own program and to write its files with its file tools. Its recorded commands show that it also used shell text commands, in its own folder, to list, write, search and compare its files, and in one command shell arithmetic to count lines. No recorded command read or wrote a file outside that folder, and none ran another interpreter. The person who commissioned this repo accepted the run with that on record; `DECISIONS.md` (Oracle step) has the detail.
- `docs/ASSUMPTIONS.md` was committed before the code that uses it. That is a check of commit order only: it does not show that the orders were chosen without seeing the data.
- Every record of the data file goes through the classifier in `WholeSliceTest`. The keys of the rarer classes are pinned from the first run, recorded in `DECISIONS.md`, and the six-place boundary and the class totals must equal those in `docs/NUMBERS.md`.
- Four contrasts in `ContrastTest`, each the model with one choice changed, pin the named records for which each gives a different figure: the formula in binary floating point, the rounded-once order alone, a coupon schedule without the end-of-month rule, and rounding half to even.
- `FractionTest` compares `Fraction` with `BigDecimal` at 200 significant digits in seeded runs, and says how many runs found no disagreement and how many used randomness.
- `TraceGoldenTest` builds example II.D in the layout of the block at the top and compares it with `cases/II.D/trace.txt`: every line, the line count and the final line feed, once carriage returns are removed. It also compares each figure in that file with the figure the code gives. `MainTest` compares what the `example II.D` command prints with the same file, line by line.
- `TracePrinterTest` builds the calculation of every record in the data file that has one, in memory, and checks that each is 15 lines, none longer than 100 characters and none ending in a space. It also checks fixed cases: the headline record, a record before the six-place boundary, a new issue with no published accrued interest, a published accrued interest of 0, example II.D, a made-up record with the widest figures, and the one record whose accrued interest matches only the daily decimal order, with a high yield and a price made up for it, as it publishes neither.
- `ReadmeBlocksTest` checks that the block and the result sentence at the top of this page are what `sample` prints now, and that `docs/NUMBERS.md` is what `counts` prints now. `ReadmeFirstScreenTest` checks the layout of this page above its first heading, and `AsciiOutputTest` checks that every command prints ASCII only and exits with its own code.
- Each folder under `src/test/resources/bad/` holds one file that the reader must refuse, with the refusal it must give.
- Where a test and a case file disagreed, the disagreement and what was done are logged in `DECISIONS.md`.

## What the classes mean

Price per 100:

- `NOT_PUBLISHED`: the price or the high yield is not published.
- `OUTSIDE_MODEL`: the first interest period is not a normal one, or the interest does not run from the coupon date on or before the issue date.
- `ONCE`: matches the price rounded once.
- `WORKED_ORDER`: matches only with the order modelled on the worked example.
- `PUBLISHED_INTEREST`: matches only with the published interest stand-in.
- `DIFFERS`: from the six-place boundary on, matches none of these.
- `THREE_PLACE`: before the six-place boundary, matches the price rounded once at three places.
- `THREE_PLACE_DIFFERS`: before the boundary, differs at three places.

Accrued interest per $1,000:

- `BOTH_ORDERS`: matches the exact order and the daily decimal order.
- `DAILY_DECIMAL_ONLY`: matches only the nine-place daily decimal order.
- `EXACT_ONLY`: matches only the exact order.
- `TIE_LOWER_NEIGHBOUR`: matches neither; the exact value is a tie at five places and the published figure is the lower neighbour.
- `NEITHER`: matches neither.
- `NOT_PUBLISHED_NONE_ACCRUED`: not published, and the model accrues none.
- `NOT_PUBLISHED_BUT_ACCRUED`: not published, though the model accrues some.

`docs/NUMBERS.md` gives the six-place boundary, the total of each class and the key of each record in a class other than the five commonest.

## Commands

- `demo` (or no argument): the worked calculation of the headline record and the result sentence, as at the top of this page, then the disclaimer and a hint.
- `check [csv]`: the class totals for price and accrued interest, one line each with its words and count, then the result sentence. It reads `data/auctions-fixed-rate.csv`, or the file named, and writes no file. A path given to it is opened as given, so a network path is read over the network.
- `example II.D`: the regulation's worked example II.D in the same layout, from `cases/II.D/inputs.txt` and the price the regulation prints in `cases/II.D/expected.txt`. A and (P + A) are shown at the six places the regulation prints, and `printed` takes the place of `published`. `MainTest` checks that its output equals `cases/II.D/trace.txt`. No other example name is accepted.
- `sample`: the worked calculation and the result sentence at the top of this page.
- `counts`: the text of `docs/NUMBERS.md`.

Exit codes: 0 on success, whatever the classes; 2, with one line, for bad usage (the usage line `usage: [demo] | check [csv] | example II.D | sample | counts`), a refused file (the line names the file, the line and the problem), a file name that is not a valid path, a data file in which no record qualifies as the headline, case files that `example II.D` cannot use, or `counts` run where there is no source tree; 3 from the demo scripts when the JDK check or the compile fails.

Timings, from `docs/evidence/timings.txt`: in the latest pass (section 10.4, on 2026-12-01, with the demo printing the worked calculation) the median of three demo runs was 0.346 s, beside 0.250 s for `java Hello.java` on the same machine, and the first run, which compiles the sources once, took 1.177 s. The earlier passes (sections 8 and 9.4) timed the demo before it printed the worked calculation.

## Limits

- Fixed-rate notes and bonds only, with no bills, inflation-protected securities or floating-rate notes.
- Only II.D, with II.A as its case where the issue date is a coupon date. Short and long first periods (II.B, C, E, F and G) are not implemented, and no record in the copy needs them.
- "Normal rounding" is read as round half up, an assumption.
- The order modelled on the worked example is a model, not a statement of how anyone computes.
- The figures describe the copy taken on 2026-11-26, and records may be corrected later.
- No CUSIPs.
- No yield from price, duration, convexity or curves.
- The worked calculation is printed for the headline record and for example II.D only. No command prints it for another auction, though `TracePrinterTest` lays it out, in memory, for every record that has one.
- Built and run on JDK 26 only.
- The computed expected figures come from a second program, written by a separate AI agent from the same model documents. Both programs were written by AI agents that may share one underlying model. A misreading of the regulation shared by both programs, or a slip written into the model documents both were built from, would pass unnoticed.
- The regulation's printed examples and tables, transcribed as printed, are the check that depends on neither program. `month-end` and `i-zero` have no printed figure behind them. For a printed figure that the regulation computed from rounded figures (an `agree` line), the number of places asserted comes from a bound that the program computed.
- That bound carries half a unit of the last printed place of each rounded figure through one step of the calculation only. Where the regulation worked such a figure in turn from another rounded figure, as a_n comes from the rounded v^n, a bound carried through both steps would be wider.
- The workflow file first ran on GitHub Actions on 2026-12-02 and passed on Ubuntu and Windows.

## Next step (not built)

- Solving the yield from a price.
- Long and short first periods.
- A command that prints the worked calculation of any one auction in the copy.

## Licence and sources

MIT (`LICENSE`). 31 CFR Part 356, Appendix B, sections I.A, I.D, II, II.A and II.D, read from the eCFR, which is an editorial compilation and not the official legal edition. The Fiscal Data API documentation says its data "is offered free, without restriction". See `docs/SOURCES.md`.
