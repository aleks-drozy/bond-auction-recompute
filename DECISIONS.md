# Decisions: bond-auction-recompute

Non-obvious calls made while building this repo, with the date, written by the AI agents that built it.

## Preparation record

### P1. The data file was converted outside this repo (2026-11-26)

- Before this repo's first commit, the saved copy of the auction records was converted to CSV with this command, the
  saved input named by file name only:

  ```
  python -I convert.py fiscaldata-auctions-notes-bonds-1998-2026.json.txt auctions-fixed-rate.csv
  ```

- It printed these three lines:

  ```
  input sha256 f3a5001576e9886e3e21cb399cada715f2ae79bd79594dc585c2dd3576ccf06b
  rows 1693
  output sha256 bb2af6e7245650122e71ed330d8fb58c3effe2b75b259b3bf2ab8ce557c62b40
  ```

- The converter's source is kept outside this repo. The conversion keeps the fixed-rate records, drops the `cusip`
  column and keeps every other string as published (`docs/SOURCES.md`).
- Checked again in this repo on 2026-11-26, with no Java run: `sha256sum data/auctions-fixed-rate.csv` prints the
  output SHA-256 above, `tail -n +2 data/auctions-fixed-rate.csv | wc -l` prints 1693, and `sha256sum` of the saved
  input file prints the input SHA-256 above. The same three lines are in `docs/SOURCES.md`.

## Build and toolchain log

### B1. Skeleton copied from a sibling project's skeleton-green tag, with the listed edits (2026-11-26)

- Copied in Git Bash with `git archive skeleton-green` in a local copy of eu261-rules-engine, piped to `tar -x` in
  this folder. In that copy the tag resolves to commit `93a2634`. That brought the Maven Wrapper 3.3.4 running
  Maven 3.9.16, `pom.xml`, `.gitattributes`, `.gitignore`, `LICENSE`, `tools/JavaCheck.java`, `Main`, `MainTest`,
  `Counts`, `LineCounter` and their tests. The wrapper, its properties, every plugin and dependency version and
  `.gitignore` are unchanged.
- Edits made, the skeleton edit list of the build spec (kept outside this repo), items 1 to 11. Nothing else changed.
  1. `pom.xml`: artifactId `bond-auction-recompute`, `<name>` `Bond Auction Recompute`. No version, plugin or
     dependency change.
  2. Package root `rights` renamed `auctions`: the folders and every `package` and `import` line.
  3. `LineCounter`, `LineCounterTest`, `Counts` and `CountsTest` replaced by route-reconcile's at commit `57cb35e`
     (taken with `git show`), package renamed. They already walk `tools/` and carry `DRILL_HEADROOM`.
     `MAX_TOTAL_LINES` stays 3000, `DRILL_HEADROOM` 200, `MAX_LINE_LENGTH` 120 and `MAX_CLASS_LINES` 200. Added
     `SIZE_SLACK = 150`, lines kept unused below the build limit for later fixes. `Counts.block()` prints seven
     lines: the counted Java lines with the cap, the drill headroom, the size slack, the build limit (cap less drill
     headroom), the stop line (build limit less size slack), the longest line and the largest class. Every figure
     is computed from the constants. The drill headroom line now says "held back for practice drills".
     `CountsTest` checks the seven lines, computed from the constants.
  4. `demo.cmd` and `demo.sh` replaced by fund-report-preflight's at commit `0abbcbb` (taken with `git archive`),
     with every package token changed: `auctions\Main.class`, `auctions\Main.java`, `$src/auctions/Main.java`,
     `auctions.Main` and `-Dauctions.root`. A search of both files for the old package name finds 0 lines in each.
  5. `Main.DEMO_LINE` is "Bond Auction Recompute skeleton: build and demo wiring only." `Main` with no arguments
     prints it and exits 0, as `demo` does. It reads the repo root from the property `auctions.root`, or else the
     current folder, and `counts` counts under that root. Its doc comment now says the scripts compile it once, and
     the usage line shows `[demo]`. `MainTest`: a no-argument test (exit 0, the demo line) replaces the no-argument
     half of the old bad-usage test, and the unknown-command test also checks the usage line.
  6. `tools/JavaCheck.java`: the fallback line names `auctions.Main demo`. The JDK 22 floor stays.
  7. `.github/workflows/ci.yml` replaced byte for byte by route-reconcile's at `57cb35e`: every action pinned to a
     40-character commit id with its version in a comment, `persist-credentials: false`, `contents: read`,
     `timeout-minutes: 30`, and the upload path `target/surefire-reports` only. The skeleton's own workflow file
     was never committed here. The workflow has not been run.
  8. `.gitattributes`: `*.txt text eol=lf`, `data/** text eol=lf` and `cases/** text eol=lf` appended. The
     skeleton's lines stay, `*.csv text eol=lf` among them.
  9. `README.md` (the title and one line, for now) and this file: new content. This file was emptied first.
  10. `StructureTest` copied from route-reconcile at `57cb35e`, package renamed. It pins `MAX_TOTAL_LINES` (3000),
     `MAX_LINE_LENGTH` (120), `MAX_CLASS_LINES` (200) and `SIZE_SLACK` (150), but not `DRILL_HEADROOM`, so the
     headroom can be set to 0 for a drill. It asserts that the counted lines are at most
     `MAX_TOTAL_LINES - DRILL_HEADROOM - SIZE_SLACK`, the stop line, from this first commit. Its doc comment names
     those limits.
  11. No planning file, brief or reference to notes kept outside this repo was added.
- `mvnw` and `demo.sh` are marked executable with `git update-index --chmod=+x`.

### B2. Skeleton checks and the data file (2026-11-26)

- Free memory was read before every Maven and demo run below and was above the memory floor each time.
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 14 tests run, 0 failures, 0 errors, 0 skipped, `StructureTest` among them.
- `.\demo.cmd`: exit 0. The first run compiled into `target/demo-classes` and printed the skeleton line. A second
  run printed it again without compiling: `target\demo-classes\auctions\Main.class` kept its modification time.
- `.\demo.cmd counts`: "376 in 8 files (cap 3000)", "Drill headroom: 200", "Size slack: 150",
  "Build limit: 2800" and "Stop line: 2650".
- `.\mvnw.cmd -o -B validate` prints "Building Bond Auction Recompute 1.0.0".
- `git ls-files --eol demo.cmd` after the first commit: `i/lf w/crlf`, so no fresh checkout of it was needed.
- The CI file: the diff against route-reconcile's `ci.yml` at `57cb35e` prints nothing; 3 `uses:` lines, all 3
  pinned to a commit id with a version comment; `persist-credentials: false`, `contents: read` and
  `timeout-minutes: 30` once each.
- The wording, company-name and dash searches of the build spec printed nothing on the tracked files and the
  commit messages.
- `data/auctions-fixed-rate.csv` was copied with `cp` from the converted file made outside this repo and committed
  on its own. `sha256sum` prints `bb2af6e7245650122e71ed330d8fb58c3effe2b75b259b3bf2ab8ce557c62b40`, equal to the
  output SHA-256 printed by the conversion. `git ls-files --eol data` shows `i/lf w/lf`.

### B3. The four model documents, written before any code that reads the data (2026-11-26)

- `docs/MODEL.md`, `docs/FORMAT.md`, `docs/ASSUMPTIONS.md` and `docs/SOURCES.md` were written from the build spec,
  kept outside this repo, and committed before the oracle step and before any code that reads the data. No Java was
  run for this step.
- Clarifications made while writing them, where the build spec left a choice open:
  - The case-file key list in `FORMAT.md` also holds `rate`, `prev`, `next`, `v` and `agree`: the Table 2 lines are
    `rate <percent> days <d> decimal <9 places>`, the month-end cases expect prev and next, example II.C prints v,
    and `agree <k>` ends a line asserted at fewer places than printed.
  - A case-file line may hold several `key value` pairs, as the Table 1 lines do, so a value holds no space, and a
    rate printed as a fraction of a percent is written as its exact decimal.
  - A decimal in the data file has at most 20 characters in all, the longest that `Fraction.parseDecimal` reads, so
    a longer one is refused at its line rather than thrown as an exception.
  - The accrual period runs from the dated date to the issue date (A3). A record outside the model still gets an
    interest class from it.
  - The last tie-break of the headline rule (A11) is the security term that comes first in text order.
  - In the trace, i is printed as the published high yield with its decimal point moved two places to the left.
  - The 2 MB size limit is 2,097,152 bytes. `FORMAT.md` section 2 sets the refusal line for an empty file, a last
    line with no line feed, too many rows and a repeated key.

### B4. Fraction and the exact-number scan (2026-11-26)

- `auctions.exact.Fraction` holds a `BigInteger` numerator over a positive `BigInteger` denominator. Every result
  goes through one private constructor, which reduces it to lowest terms and moves any minus sign to the numerator.
  `pow` takes exponents 0 to 200, and `roundHalfUp` and `isTieAt` take 0 to 200 places, so no value grows without
  limit.
- `parseDecimal` reads the decimal shape of `docs/FORMAT.md` only: one or more ASCII digits, then optionally a point
  and one or more digits, at most 20 characters. A bare point (`.5` or `5.`), a sign, an exponent, a space or a digit
  outside ASCII is refused.
- `Fraction` has no public getters for its parts. `toString` prints them as `n/d`, or `n` when the denominator is 1,
  and `FractionTest` reads the lowest-terms form from it.
- `ExactNumbersRuleTest` reports a `setScale(` call unless it has one argument holding no comma or bracket, or that
  argument and `RoundingMode.HALF_UP`. So a call split over two lines, or one whose first argument is itself a call,
  is reported too; the fix is to work the argument out first. The format check also covers `%a`, `%E` and `%G`,
  the other floating-point conversions.
- Known gap: the scan matches names, so a floating-point literal such as `0.1` held without a written type (for
  example through `var`) is not caught. The banned forms of the build spec, kept outside this repo, list no literals.
- `.\demo.cmd counts` after this step: 681 Java lines in 11 files, stop line 2650.

### B5. The coupon schedule (2026-11-26)

- `auctions.dates.CouponSchedule` works out the coupon date k half-years back straight from the maturity date, with
  `minusMonths(6 * k)`, never by stepping from the coupon date before it. So a day moved back in a short month, such
  as February 28 for a maturity on August 30, never carries into later months. `minusMonths` already moves a day the
  month lacks to the month's last day; with a month-end maturity the date is then moved to its month's last day
  (`docs/ASSUMPTIONS.md` A4).
- A maturity on February 28 is month-end only in a common year. In a leap year it is not the last day of its month,
  so its coupon dates stay on the 28th, as A4 reads.
- The search back from maturity stops after 63 half-years: the 31-year limit of `docs/FORMAT.md` for the issue date,
  and one more half-year for prev. A date further back is refused with an exception. Known gap: the reader rules do
  not bound how far the dated date is before the issue date, so an accrual period that starts further back than that
  would be refused by the schedule rather than at its line. A Git Bash `awk` pass over the dates in the data file
  found at most 366 months from a dated date to its maturity, inside the limit.
- `after` refuses a date on or after maturity, `halfYearsAfter` refuses a date off the schedule, and `days` refuses an
  end before its start. No method recurses.
- The class is final with a private constructor, so the schedule without the end-of-month rule, wanted later as a
  contrast, is a separate test class with the same method names.
- `CouponScheduleTest` holds 8 tests worked by hand from A4 and A5: month-end maturities on February 28, February 29
  and November 30, a 15th maturity, a 30th maturity, an issue date on a coupon date, the day count and the refusals.
- `.\demo.cmd counts` after this step: 826 Java lines in 13 files, stop line 2650.

### B6. The reader, Auction and InputException (2026-11-26)

- `auctions.data.AuctionCsvReader.read(Path)` checks the whole file first and refuses it at line 0. The order is: a
  symbolic link (`Files.isSymbolicLink`); a path that is not a regular file (`Files.isRegularFile` with
  `LinkOption.NOFOLLOW_LINKS`; a missing path says "no such file"); a size above 2,097,152 bytes, from `Files.size`
  before any byte is read; then a byte order mark, a carriage return or a byte above 127. The file is opened with
  `NOFOLLOW_LINKS` and read to at most one byte past the limit, so a file that grows after the size check is still
  refused. The bytes are decoded as UTF-8, stated in the call; for ASCII bytes that changes nothing.
- A carriage return or a byte above 127 is reported with its position, counted from the file's first byte as byte 1.
  Only the UTF-8 byte order mark is named as one; a UTF-16 mark is refused as a byte above 127.
- Line refusals follow `docs/FORMAT.md` section 2. For each line the checks run in this order: the missing line feed
  of a last line; the header (line 1) or the row limit (line 5002); the field count; each field from left to right
  (empty, longer than 32 characters, `null` where it is not allowed, then the column's own rule); the three order
  checks; the key. The first problem found is reported. A message quotes the value it refuses, with any character
  outside printable ASCII shown as `?`.
- The order check "at least 6 months and at most 31 years" compares the maturity date with `issue.plusMonths(6)` and
  `issue.plusYears(31)`. Both ends are allowed.
- `InputException.refusalLine()` builds the line `<file name> line <n>: <message>`, so the command line and the tests
  print a refusal the same way.
- `Auction` keeps the 19 strings exactly as published. A record component already has an accessor of its own name, so
  where a typed accessor uses a column's plain name (`auctionDate()`, `issueDate()`, `maturityDate()`, `datedDate()`,
  `highYield()`), the string component's name ends in `Text`. The other typed accessors are `coupon()`, `price()`,
  `accruedPer1000()`, `isReopening()`, `normalFirstPeriod()` and `key()`. A typed accessor parses its string on each
  call, because a record holds only its components.
- `price()` and `accruedPer1000()` hold the published string in a `BigDecimal` through its string constructor, which
  neither divides nor rounds, so the value and its places stay as published.
- `key()` is the auction date, the security term and the issue date, separated by single spaces. The key check keeps
  the first line of each key in a `TreeMap` and refuses the later line, naming the earlier one.
- `AuctionCsvReaderTest`: four accepted shapes (a new issue with every typed value; a reopening with no published
  yield or price; values at each limit, and a file holding only the header; 5,000 rows read and one more refused at
  line 5002) and the six whole-file refusals, made under `target/`. On this machine a symbolic link could be made, so
  the link case itself ran; where none can be made, the test checks a folder instead and never skips.
- A table of 20 made-up line refusals was run green against the reader while it was built, then left out of the
  commit: it went beyond the minimum unit tests for the reader, and `RefusalCaseTest` with its folders under
  `src/test/resources/bad/`, a later step, checks the same rules as data at no cost in Java lines. Until those folders
  are added, no committed test checks the line refusals.
- `DataFileTest`: the SHA-256 and the row count of the CSV equal the figures in `docs/SOURCES.md`, and the reader reads
  every row; the header equals the one in `docs/FORMAT.md`, and no column name contains `cusip`; no whole field
  matches the 9-character identifier shape, tested with `matches()`. Its self-test shows that `find()` would hit the
  digits inside a ten-place decimal.
- `.\demo.cmd counts` after this step: 1285 Java lines in 19 files, stop line 2650.

### B7. Accrued interest and the golden case reader (2026-11-30)

- Written with Claude Opus 5.5, after the cases of the oracle step were committed in `94d6517`. This step did not open
  the oracle step's folder or any copy of its program: the files under `cases/` were its only view of that step.
- `auctions.formula.AccruedInterest` splits the accrual period at the coupon dates of the schedule into one
  `HalfYearPart` for each half-year it touches, in date order. `exactPer1000` sums the parts exactly, `exactOrder`
  rounds that sum half up to five places (A3(a)), and `dailyDecimalOrder` sums each part's nine-place daily decimal
  times its days, then rounds to five places (A3(b)). A period of no days has no parts and accrues 0. A period that
  ends before it starts is refused, and so is one that runs past maturity, where the schedule has no coupon date to
  end its last half-year.
- `HalfYearPart` holds the coupon, the half-year and the part of the period inside it. Its nine-place daily decimal is
  read back from the rounded value as a whole number of 10^-9 units held in a `long`, so no decimal arithmetic is done
  on it. Known limit: a coupon so large that this number does not fit in a `long` (a daily decimal above 9 x 10^9) is
  refused with an exception, never cut.
- The golden case reader, `GoldenCases` under `src/test`, lists the folders under `cases/`, skips the one named
  `oracle` by exact name, fails when any other folder has no `expected.txt`, and leaves out `II.B` and `II.C`, kept
  for practice only. It reads the `key value` lines of `docs/FORMAT.md` section 3, with a closing `agree <k>`. Every
  golden test first checks that the listing holds its case.
- A line is compared both ways. The expected line and the tool's values for it must hold the same keys, so no expected
  figure goes unchecked and no tool value goes without an expected line. A figure the tool holds as a fraction is
  compared on both sides rounded half up to the `agree` places, or else to the places printed, and `agree` must be
  below the places printed. A date or a whole number must read as printed, and so must a final five-place figure,
  which may not carry `agree`. Where the tool gives its lines in order, as for the I.D examples, each tool line past
  the last expected line is a failing test of its own.
- The I.D examples print a sum only where there are two products or more, so the tool's lines for `I.D-1`, with one
  half-year, have no sum line. Its one product is checked on its own line.
- `ScheduleGoldenTest`: `table1`, 48 lines (a schedule maturing on the end date gives the start as the coupon date on
  or before the day before the end, and the days from start to end) and `month-end`, 30 lines (prev, next, r, s and n
  from the issue and maturity dates). `AccruedInterestGoldenTest`: `table2`, 24 lines (the exact daily decimal at the
  nine places printed), `I.D-1`, 4 lines, and `I.D-2`, 7 lines (each half-year with its days and daily decimal, each
  part of the period with its days and product, the sum, and both orders), and one unit test of a period of no days,
  a reversed period and one past maturity. `GoldenCasesTest`: the listing of `cases/` is `I.D-1`, `I.D-2`, `II.A`,
  `II.D`, `i-zero`, `month-end`, `table1` and `table2` (the price code, not built yet, is to read `II.A`, `II.D` and
  `i-zero`); a made-up folder without `expected.txt` fails the listing; and an `agree` line is compared at its places.
- `.\mvnw.cmd -B "-Dtest=ScheduleGoldenTest,AccruedInterestGoldenTest" test`: 114 tests, 0 failures, 0 errors,
  0 skipped. Every expected line of the five cases matched at its printed places; no line of these cases carries
  `agree`. Disagreement log: nothing to add.
- The tests were seen to fail for the right reasons with three temporary changes, run once together and not
  committed: coupon dates without the month-end rule, products made from the exact daily decimal, and a sum line
  added for a single half-year. They failed 22 of the 78 schedule tests, and 7 of the accrued interest tests: in
  `I.D-1` the product line, the two expected lines the added sum line put out of step, and one tool line left with
  no expected line; in `I.D-2` both product lines and the sum.
- `.\mvnw.cmd -B verify`: 162 tests, 0 failures, 0 errors, 0 skipped. Free memory was read before every Maven and
  demo run of this step and was above the floor each time.
- `.\demo.cmd counts` after this step: 1619 Java lines in 25 files, stop line 2650. That is 334 counted lines more
  than after the reader (B6).

### B8. The price formula and its trace (2026-11-30)

- Written with Claude Opus 5.5, after the cases of the oracle step were committed in `94d6517`. This step did not open
  the oracle step's folder, the copy made for its checks or any copy of its program: the files under `cases/` were
  its only view of that step.
- `auctions.formula.PriceFormula.trace` takes the coupon per 100 a year, the high yield in percent a year, the issue
  date and the coupon schedule. It works out prev, next, r, s and n from the schedule (`docs/MODEL.md` section 3),
  then v^n, a_n, A and (P + A) of section 4, every figure exact. With i = 0, a_n is n (A7): v is 1 there, so the sum
  v + v^2 + ... + v^n is n, and (1 - v^n)/(i/2) would divide by zero. The schedule refuses an issue date on or after
  maturity.
- `PriceTrace` holds the twelve figures of the build spec, kept outside this repo. Its `yield` is i, the yield as a
  decimal: the percent figure divided by 100. It also gives v, the factor 1 + (r/s)(i/2) and the right side
  C/2 + (C/2)a_n + 100v^n, worked out from its own figures by the methods `PriceFormula` uses, so each formula is
  written once.
- The three price orders of A2:
  - `roundedOnce()`: ((P + A) - A), exact, rounded half up to six places.
  - `workedOrder()`: (P + A) and A each rounded half up to six places, read back as whole numbers of millionths, and
    subtracted. The difference already has six places.
  - `withPublishedInterest(aiPer1000)`: (P + A) rounded half up to six places, less the published accrued interest
    per $1,000 divided by 10, read exactly from its string. The difference is not rounded: A2(c) names no rounding
    after the subtraction, and `docs/MODEL.md` rounds a value only where an order says so. It is given at six places,
    or at one place more than the published figure shows where that is more, so it is exact and is compared by
    value. A published figure with no digit past the fifth place gives a difference of six places.
- `PriceGoldenTest`: `II.A`, 8 lines; `II.D`, 10 lines; `i-zero`, 9 lines; one dynamic test per expected line through
  `GoldenCases.inOrder`, so a tool line past the last expected line fails too. The tool's lines follow the order of
  the Resolution: r, s, n, v^n, a_n, A, the factor, the right side, (P + A) and P.
  - A and (P + A) are II.D's figures, so they are lines only where r is less than s. Where the issue date is a coupon
    date, A is 0 and the formula is II.A's, which prints neither.
  - v is a line only where i is 0, where a_n is the sum of the powers of v.
  - P is the worked-example order, as II.D's Resolution gets it; with A = 0 it equals P rounded once, as II.A gets it.
  - Each case's dated date must equal prev, so the case fits the model (A6).
- Every expected line matched. The four lines with `agree 8` (a_n and the right side of `II.A` and of `II.D`) matched
  at 8 places, every other line at its printed places, and the final P of each case exactly as printed: 99.057893,
  99.730918 and 108.500000. Disagreement log: nothing to add.
- One unit test, on made-up figures: (P + A) is 100.0000001 and A is 0.0000016, so (P + A) - A is 99.9999985, a tie
  at six places. Rounded once gives 99.999999 (half up; half to even would give 99.999998), the worked order gives
  99.999998 (100.000000 less 0.000002), and with a published figure of 0.0000150000 the stand-in gives
  99.99999850000, not rounded. No golden case reaches the stand-in order or tells the first two orders apart: they
  agree on all three cases.
- The tests were seen to fail for the right reasons with two temporary changes, run once together and not committed:
  A worked out as (r/s)(C/2) in place of ((s - r)/s)(C/2), and the stand-in rounded to six places. They failed 5 of
  the 28 tests: the A line of `II.D`, the P line of each of the three cases, and the unit test.
- The class comment of `GoldenCasesTest` now names `PriceGoldenTest` among the readers of the cases. No code there
  changed.
- `.\mvnw.cmd -B "-Dtest=PriceGoldenTest" test`: 28 tests, 0 failures, 0 errors. The first `.\mvnw.cmd -B verify`
  failed in `StructureTest` on a comment line of 121 characters in `PriceFormula`, which was rewrapped. The next
  `.\mvnw.cmd -B verify`: 190 tests, 0 failures, 0 errors, 0 skipped. Free memory was read before every Maven and
  demo run of this step and was above the floor each time.
- Counted lines of the new files, by an awk copy of the `LineCounter` rule: `PriceFormula` 33 and `PriceTrace` 31
  (64 main), `PriceGoldenTest` 66.
- `.\demo.cmd counts` after this step: 1749 Java lines in 28 files, stop line 2650. That is 130 counted lines more
  than after the accrued interest step (B7). It is the size checkpoint: C1 below.

### B9. The classes, the classifier and the headline record (2026-11-30)

- Written with Claude Opus 5.5, after the oracle step's program was committed (O10). This step did not open the
  oracle step's folder, the copy made for its checks or any copy of its program, `cases/oracle/oracle.py` included.
- `auctions.check` holds `PriceClass` and `InterestClass`, each class with its printed words from `docs/MODEL.md`
  section 7 (`words()`); `Outcome`, one record with its trace and its two classes; `Classifier`; and `Headline`.
- `Classifier.sixPlaceBoundary` is the earliest auction date whose published price string has exactly six decimal
  places (A8). `Classifier.classify` gives one outcome for each record, in the order of the records, and tries the
  classes of `docs/MODEL.md` section 7 in their order. Every published figure is compared by value (`compareTo`), so
  zero-padding it to six or three places changes nothing.
  - Price: `NOT_PUBLISHED`; then `OUTSIDE_MODEL` (first interest period not `Normal`, or the dated date not prev);
    then, from the boundary on, the three orders of A2 through `PriceTrace` (`roundedOnce`, `workedOrder`, and
    `withPublishedInterest` only where accrued interest is published), and else `DIFFERS`. Before the boundary,
    ((P + A) - A) rounded half up to three places gives `THREE_PLACE` or `THREE_PLACE_DIFFERS`. With no boundary,
    every price is compared at three places, as `docs/MODEL.md` says.
  - The trace is present exactly where the price class comes from the formula: the price and the high yield are
    published and the record fits the model.
  - Interest, where published: the exact order and the nine-place daily decimal order of A3, through
    `AccruedInterest`, over the period from the dated date to the issue date. `TIE_LOWER_NEIGHBOUR` is decided on the
    exact sum: it is a tie at five places (`Fraction.isTieAt(5)`), and the published figure equals the sum less half
    a unit of the fifth place (1/200000), which is the lower of its two five-place neighbours.
  - Interest, where not published: the exact sum is 0 exactly when the coupon is 0 or the period has no days, so the
    two classes are told apart by that test, with no part of the period worked out.
- `Headline.pick` follows A11. A record has its high yield and price published whenever its price class is not
  `NOT_PUBLISHED`, so the rule checks the price class and the published accrued interest; the reader refuses a record
  with no coupon. The most recent record has the latest auction date, then the latest issue date, then the security
  term first in text order.
- Readings, where `docs/MODEL.md` and `docs/ASSUMPTIONS.md` do not say what to do. None of them changes A1, A2, A3 or
  A8.
  1. A dated date further back than the schedule reaches (B5: 63 half-years before maturity; the reader sets no limit
     on it). Such a dated date is not prev, so the price class is `OUTSIDE_MODEL`, as `docs/MODEL.md` says, with no
     trace. Where accrued interest is published, the schedule refuses the accrual period and neither order can be
     worked out, so the interest class is `NEITHER`. Where it is not published, the class comes from the test above,
     which needs no schedule: `NOT_PUBLISHED_BUT_ACCRUED` for a coupon above 0.
  2. A figure too large for a `long`: the nine-place daily decimal of `HalfYearPart` (B7), and the six-place (P + A)
     and A that `PriceTrace` reads back as whole numbers of millionths for the worked order and the published
     interest stand-in (B8). An order that cannot be worked out for a record does not match it, and the next class is
     tried, so the run goes on.
  3. A list in which no record qualifies for the headline, not even a reopening: `Headline.pick` refuses it with an
     exception, as A11 names no record for that case. The data file has a record that qualifies (below).
- Readings 1 and 2 were seen to work with a temporary test of five made-up records, run once and not committed, as it
  went beyond the minimum set of unit tests: a dated date of 1900-01-15 with accrued interest published
  (`OUTSIDE_MODEL`, `NEITHER`, no trace) and not published (`OUTSIDE_MODEL`, `NOT_PUBLISHED_BUT_ACCRUED`); a coupon of
  99999999999999999999 per 100 and a price of 100.5 after the boundary (`DIFFERS`, `NEITHER`); a coupon of
  1000000000000 with one day accrued in a half-year of 182 days and a published figure of 27472527472.52747, the exact
  order (`EXACT_ONLY`, as its daily decimal order cannot be worked out); and one record with a six-place price, to
  set the boundary. The run went on past each of them. The largest `int_rate` in the data file is 6.75 (an `awk` pass
  in Git Bash).
- `WholeSliceTest` reads `data/auctions-fixed-rate.csv` with the reader and classifies it, in one test:
  - one outcome for each record, in order, each holding its record; an outcome holds one price class and one interest
    class by its type;
  - every record of a rarer class, written as the class and the record's key, equals the set pinned after the first
    run. The rarer classes are every class except `ONCE`, `WORKED_ORDER`, `THREE_PLACE`, `BOTH_ORDERS` and
    `NOT_PUBLISHED_NONE_ACCRUED`, so a rarer class with no record in the pinned set must stay empty;
  - the headline record (A11): no record of class `WORKED_ORDER` with accrued interest published and an interest class
    other than `TIE_LOWER_NEIGHBOUR` has a later auction date, and the headline's key and two classes equal the first
    run's.
  - The class totals are checked against `docs/NUMBERS.md` in a later step, which writes that file.
- The first run. A first version of `WholeSliceTest` pinned no key. It printed the counts, the six-place boundary,
  the total of each class, each record of a rarer class and the headline record, then failed on its empty pin. It was
  run on JDK 26.0.2.1 with `.\mvnw.cmd -B -q "-DargLine=-Xmx512m" "-Dtest=WholeSliceTest" test`, after free memory
  was read and was above the floor, and printed:

  ```
  records 1693 outcomes 1693
  boundary Optional[2004-09-29]
  total InterestClass BOTH_ORDERS 990
  total InterestClass DAILY_DECIMAL_ONLY 1
  total InterestClass NOT_PUBLISHED_NONE_ACCRUED 701
  total InterestClass TIE_LOWER_NEIGHBOUR 1
  total PriceClass NOT_PUBLISHED 8
  total PriceClass ONCE 1346
  total PriceClass PUBLISHED_INTEREST 1
  total PriceClass THREE_PLACE 164
  total PriceClass WORKED_ORDER 174
  key DAILY_DECIMAL_ONLY 2026-10-21 19-Year 10-Month 2026-10-23
  key NOT_PUBLISHED 1998-02-10 3-Year 1998-02-17
  key NOT_PUBLISHED 1998-02-11 10-Year 1998-02-17
  key NOT_PUBLISHED 1998-02-12 29-Year 9-Month 1998-02-17
  key NOT_PUBLISHED 1998-05-12 3-Year 1998-05-15
  key NOT_PUBLISHED 1998-05-13 10-Year 1998-05-15
  key NOT_PUBLISHED 1998-08-12 9-Year 9-Month 1998-08-17
  key NOT_PUBLISHED 1998-08-13 30-Year 1998-08-17
  key NOT_PUBLISHED 2026-10-21 19-Year 10-Month 2026-10-23
  key PUBLISHED_INTEREST 2015-09-10 29-Year 11-Month 2015-09-15
  key TIE_LOWER_NEIGHBOUR 2015-09-10 29-Year 11-Month 2015-09-15
  headline 2026-10-08 29-Year 10-Month 2026-10-15 WORKED_ORDER BOTH_ORDERS
  ```

  - The classes it printed no line for had no record: `OUTSIDE_MODEL`, `DIFFERS`, `THREE_PLACE_DIFFERS`,
    `EXACT_ONLY`, `NEITHER` and `NOT_PUBLISHED_BUT_ACCRUED`. The price totals sum to 1693, and so do the interest
    totals.
  - The committed test pins the 11 records of the lines that start with `key`, and the headline's key and classes.
  - The classifier was then shortened to fit this step's line limit, with no change to what it computes. The
    committed test, run on the committed code, passes with the pins of that first run.
- The cross-field check of `docs/MODEL.md` section 7: the one `PUBLISHED_INTEREST` record, the reopening auctioned on
  2015-09-10, has the interest class `TIE_LOWER_NEIGHBOUR`. The check holds on the first run, and nothing is logged
  under it. Its own test is a later step's.
- The two records named in A2(c) and A3(b) are the run's one `PUBLISHED_INTEREST` record (auctioned on 2015-09-10)
  and its one `DAILY_DECIMAL_ONLY` record (auctioned on 2026-10-21).
- The test was seen to fail for the right reasons with two temporary changes, each run once and not committed: the
  published interest stand-in and the tie test switched off (`WholeSliceTest` failed with the 2015-09-10 record in
  `DIFFERS` and `NEITHER`), and `Headline` taking the least recent record in place of the most recent (it failed at
  the headline check, on `2005-06-09 9-Year 11-Month 2005-06-15`).
- Size. Counted lines of the new files, by an awk copy of the `LineCounter` rule: `Classifier` 78, `Headline` 22,
  `InterestClass` 17, `PriceClass` 15 and `Outcome` 6 (138 main), and `WholeSliceTest` 46: 184 in all. This step's
  line limit, set in its brief kept outside this repo, was 185. To keep inside it, the six-place boundary, the list of
  outcomes and the headline search are short streams, two class constants share a line where they fit, and the price
  class and the interest class are each chosen by a chain of conditions, one class to a line.
- Cut order (C2): no unit test beyond the minimum set was written. The classifier's own unit tests and the
  cross-field test are later steps.
- `docs/ASSUMPTIONS.md` was added in `fd7bc94`, an ancestor of the commit that adds `Classifier`.
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 180 tests, 0 failures, 0 errors, 0 skipped (the 179 of C2 and
  `WholeSliceTest`). Free memory was read before every Maven and demo run of this step and was above the floor each
  time.
- `.\demo.cmd counts` after this step: 1801 Java lines in 33 files, stop line 2650. That is 184 counted lines more
  than after the removal in C2 (1617).

### B10. The hygiene tests copied; the command line waits for the printers (2026-11-30)

- Written with Claude Opus 5.5, in the command line step. This step did not open the oracle step's folder, the copy
  made for its checks or any copy of its program. `AsciiSourceTest` reads the bytes of `cases/oracle/oracle.py` and
  `cases/oracle/oracle-output.txt` to check that they are ASCII; no test runs or parses the program.
- Copied from route-reconcile at `57cb35e`, read with `git show`, package renamed, with these changes only:
  - `RepoFiles`: none.
  - `DeterminismRulesTest`: the criterion number in its class comment. The scan found nothing in the main code.
  - `AsciiSourceTest`: `.py` added to the text suffixes, and the walk must reach `cases/oracle/oracle.py` and
    `cases/oracle/oracle-output.txt` as well as `ci.yml` and `mvnw`, so those two files are scanned.
  - `FixturePathCaseTest`: the fixed paths are the ones this repo's code and tests open by name. A case folder holds
    `inputs.txt` and `expected.txt`, and its name may hold capitals and points, as `II.D` does. `cases/oracle` is not
    a case and must hold `oracle.py` and `oracle-output.txt`. A refusal folder holds `auctions.csv` and `refusal.txt`
    and has a lower-case name; none exists yet, so that part checks nothing until the refusal folders are added.
- Counted lines, by an awk copy of the `LineCounter` rule: 195 as copied, 199 after the changes (`RepoFiles` 38,
  `AsciiSourceTest` 47, `DeterminismRulesTest` 57, `FixturePathCaseTest` 57).
- Seen to fail for the right reasons once, with a temporary folder `src/test/resources/bad/Upper` holding only a
  `refusal.txt` with a byte above 127: `AsciiSourceTest` reported that byte and its offset, and `FixturePathCaseTest`
  reported the name and the missing `auctions.csv`. The folder was removed and not committed.
- Not built in this step: `Main` with its commands, `MainTest`, `AsciiOutputTest`, `docs/NUMBERS.md` and the totals
  check of `WholeSliceTest`. Each calls or is written from `TracePrinter`, `SampleOutput` or `Numbers.page()`, and
  the step that builds them stopped before its commit because it did not fit its line limit. `Main` and `MainTest`
  stay as the skeleton left them until those classes are committed.
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 186 tests, 0 failures, 0 errors, 0 skipped. Free memory was read before every
  Maven and demo run of this step and was above the floor each time.
- `.\demo.cmd counts` after this step: 2000 Java lines in 37 files, stop line 2650. That is 199 counted lines more
  than after B9 (1801).

### B11. The test step: seeded runs, contrasts, cross-field and classifier tests, refusal folders (2026-11-30)

- Written with Claude Opus 5.5, in a test step that wrote none of the modules under test. This step did not open the
  oracle step's folder, the copy made for its checks or `cases/oracle/oracle.py`. It changed no file under `cases/`
  and no file under `src/main`.
- JDK 26.0.2.1. Free memory was read before every Maven and demo run of this step and was above the floor each time.
  The first run of the new tests: `.\mvnw.cmd -B "-DargLine=-Xmx512m"
  "-Dtest=FractionTest,CrossFieldTest,ClassifierTest,RefusalCaseTest,ContrastTest" test`, with every contrast pinning
  nothing yet, printing what it found and failing. Every pin below is that run's output.

#### Seeded runs of Fraction (criterion 7)

- `FractionTest` has one more test, so it holds the 10 fixed cases and the seeded runs. One `java.util.Random` with a
  fixed seed, 600 runs. Each run draws two fractions, a numerator of up to 12 digits with either sign over a
  denominator from 1 to 10^6, except that in one run of three the first is a tie at a drawn number of places from 0 to
  8; and an exponent from 0 to 6. The first fraction and the results of `plus`, `minus`, `times`, `dividedBy` and
  `pow` must be in lowest terms with a positive denominator, must equal the same operations worked in `BigDecimal` at
  200 significant digits to within 10^-180 of the sizes involved, and must give, at every place from 0 to 12, the same
  half-up rounding and the same tie test as `BigDecimal` gives from the fraction's own value. Every run draws from the
  generator. The test prints:

  ```
  FractionTest: no disagreement found in 600 seeded runs against BigDecimal at 200 digits; all 600 of them used randomness (seed 20261130).
  ```

#### The four contrasts (criterion 10)

- `ContrastTest`, with three classes for tests only under `src/test/java/auctions/`: `DoubleRecompute`,
  `NoMonthEndSchedule` and `HalfEvenOrders`. Each contrast changes one choice of the model and pins by key the records
  it gets wrong, with the value it gives there.
- **The double version.** `DoubleRecompute` follows the fixed path of the build spec, kept outside this repo: the steps
  of `PriceFormula` in `double`, with i = yield / 100, v = 1 / (1 + i / 2), v^n by `Math.pow`, a_n = (1 - v^n) / (i / 2)
  or n at i = 0, A = ((s - r) / (double) s) * (C / 2) and (P + A) = (C / 2 + (C / 2) * a_n + 100 * v^n) /
  (1 + (r / (double) s) * (i / 2)), rounded only at the end through `BigDecimal.valueOf(d).setScale(6,
  RoundingMode.HALF_UP)`, for both price orders. r, s and n are whole numbers, taken from the exact trace. The contrast
  takes every record whose exact price class is `ONCE` or `WORKED_ORDER` and compares the double version's price for
  that same order with the published price. The first run printed `first run double: checked 1520` and these 2:

  ```
  double | 2018-10-10 9-Year 10-Month 2018-10-15 | WORKED_ORDER published 97.065145 double 97.065146 (other order 97.065146, exact once 97.065146, exact worked 97.065145)
  double | 2019-07-11 29-Year 10-Month 2019-07-15 | WORKED_ORDER published 104.742265 double 104.742266 (other order 104.742266, exact once 104.742266, exact worked 104.742265)
  ```

  On both records A is a tie at six places: their exact accrued interest per $1,000, ten times A, is a tie at five
  places (the half-to-even contrast below lists both). The test pins the two keys with their class, published price
  and double price.
- **Rounded once only.** A classifier with the rounded-once order only, over the records decided at six places. The
  first run printed `first run once-only: later 175 differs 175 equal true`: the 175 records that are not `ONCE` (the
  174 `WORKED_ORDER` and the 1 `PUBLISHED_INTEREST` of B9) are exactly the 175 whose rounded-once price differs from
  the published one, so with that order alone each goes to `DIFFERS`. It printed one line for each; the lines behind
  the two pinned keys:

  ```
  once-only | 2015-09-10 29-Year 11-Month 2015-09-15 | PUBLISHED_INTEREST published 97.927845 once 97.927844
  once-only | 2026-10-08 29-Year 10-Month 2026-10-15 | WORKED_ORDER published 92.889131 once 92.889130
  ```

  The second is the headline record of B9. The test pins the equality of the two sets, the count 175 and the
  rounded-once value of these two keys.
- **No end-of-month rule.** `NoMonthEndSchedule` puts every coupon date on the maturity's day of the month, moved to
  the month's last day only when the month is shorter, even for a month-end maturity. The contrast compares its prev
  and next with the coupon schedule's for every record. The first run printed 340 records, one line each, and
  `first run no-month-end by maturity day: {02-28=51, 02-29=18, 04-30=69, 06-30=69, 09-30=68, 11-30=65}`: every one
  matures on February 28 or 29 or on the 30th of a 30-day month. The lines behind the six pinned keys, one for each
  of those maturity days:

  ```
  no-month-end | 1998-02-24 2-Year 1998-03-02 | maturity 2000-02-29 prev 1998-02-28 next 1998-08-29 r 180 s 182 (real prev 1998-02-28 next 1998-08-31 r 182 s 184, dated 1998-02-28, eom true, class THREE_PLACE)
  no-month-end | 2012-02-21 2-Year 2012-02-29 | maturity 2014-02-28 prev 2012-02-28 next 2012-08-28 r 181 s 182 (real prev 2012-02-29 next 2012-08-31 r 184 s 184, dated 2012-02-29, eom true, class ONCE)
  no-month-end | 2012-04-24 2-Year 2012-04-30 | maturity 2014-04-30 prev 2012-04-30 next 2012-10-30 r 183 s 183 (real prev 2012-04-30 next 2012-10-31 r 184 s 184, dated 2012-04-30, eom true, class ONCE)
  no-month-end | 2012-06-26 2-Year 2012-07-02 | maturity 2014-06-30 prev 2012-06-30 next 2012-12-30 r 181 s 183 (real prev 2012-06-30 next 2012-12-31 r 182 s 184, dated 2012-06-30, eom true, class ONCE)
  no-month-end | 2012-09-25 2-Year 2012-10-01 | maturity 2014-09-30 prev 2012-09-30 next 2013-03-30 r 180 s 181 (real prev 2012-09-30 next 2013-03-31 r 181 s 182, dated 2012-09-30, eom true, class ONCE)
  no-month-end | 2012-11-27 2-Year 2012-11-30 | maturity 2014-11-30 prev 2012-11-30 next 2013-05-30 r 181 s 181 (real prev 2012-11-30 next 2013-05-31 r 182 s 182, dated 2012-11-30, eom true, class ONCE)
  ```

  The test pins the count by maturity day and the wrong prev, next, r and s of these six keys. The 2012-02-21 record
  is the one where prev moves too: its dated date, 2012-02-29, would no longer be prev.
- **Half to even.** `HalfEvenOrders` rounds the daily decimal to nine places and both orders to five places half to
  even in place of half up, and classes the published accrued interest in the order of `docs/MODEL.md` section 7. The
  first run printed 17 records whose exact accrued interest is a tie at five places:

  ```
  tie | 2002-06-28 2-Year 2002-07-01 | BOTH_ORDERS published 0.0781300000 exact up 0.07813
  tie | 2013-06-13 29-Year 11-Month 2013-06-17 | BOTH_ORDERS published 2.5781300000 exact up 2.57813
  tie | 2013-07-11 29-Year 10-Month 2013-07-15 | BOTH_ORDERS published 4.7656300000 exact up 4.76563
  tie | 2015-09-10 29-Year 11-Month 2015-09-15 | TIE_LOWER_NEIGHBOUR published 2.4218700000 exact up 2.42188
  tie | 2015-10-08 29-Year 10-Month 2015-10-15 | BOTH_ORDERS published 4.7656300000 exact up 4.76563
  tie | 2018-06-11 9-Year 11-Month 2018-06-15 | BOTH_ORDERS published 2.4218800000 exact up 2.42188
  tie | 2018-09-12 9-Year 11-Month 2018-09-17 | BOTH_ORDERS published 2.5781300000 exact up 2.57813
  tie | 2018-10-10 9-Year 10-Month 2018-10-15 | BOTH_ORDERS published 4.7656300000 exact up 4.76563
  tie | 2019-06-13 29-Year 11-Month 2019-06-17 | BOTH_ORDERS published 2.5781300000 exact up 2.57813
  tie | 2019-07-11 29-Year 10-Month 2019-07-15 | BOTH_ORDERS published 4.7656300000 exact up 4.76563
  tie | 2022-05-11 10-Year 2022-05-16 | BOTH_ORDERS published 0.0781300000 exact up 0.07813
  tie | 2022-05-12 30-Year 2022-05-16 | BOTH_ORDERS published 0.0781300000 exact up 0.07813
  tie | 2022-06-08 9-Year 11-Month 2022-06-15 | BOTH_ORDERS published 2.4218800000 exact up 2.42188
  tie | 2022-06-09 29-Year 11-Month 2022-06-15 | BOTH_ORDERS published 2.4218800000 exact up 2.42188
  tie | 2022-07-12 9-Year 10-Month 2022-07-15 | BOTH_ORDERS published 4.7656300000 exact up 4.76563
  tie | 2022-07-13 29-Year 10-Month 2022-07-15 | BOTH_ORDERS published 4.7656300000 exact up 4.76563
  tie | 2026-10-21 19-Year 10-Month 2026-10-23 | DAILY_DECIMAL_ONLY published 9.6093700000 exact up 9.60938
  ```

  and 12 whose class changes, each the half-to-even value of the exact order, then of the daily decimal order:

  ```
  half-even | 2002-06-28 2-Year 2002-07-01 | BOTH_ORDERS to NEITHER exact 0.07812 daily 0.07812 (published 0.0781300000)
  half-even | 2013-06-13 29-Year 11-Month 2013-06-17 | BOTH_ORDERS to NEITHER exact 2.57812 daily 2.57812 (published 2.5781300000)
  half-even | 2013-07-11 29-Year 10-Month 2013-07-15 | BOTH_ORDERS to NEITHER exact 4.76562 daily 4.76562 (published 4.7656300000)
  half-even | 2015-10-08 29-Year 10-Month 2015-10-15 | BOTH_ORDERS to NEITHER exact 4.76562 daily 4.76562 (published 4.7656300000)
  half-even | 2018-09-12 9-Year 11-Month 2018-09-17 | BOTH_ORDERS to NEITHER exact 2.57812 daily 2.57812 (published 2.5781300000)
  half-even | 2018-10-10 9-Year 10-Month 2018-10-15 | BOTH_ORDERS to NEITHER exact 4.76562 daily 4.76562 (published 4.7656300000)
  half-even | 2019-06-13 29-Year 11-Month 2019-06-17 | BOTH_ORDERS to NEITHER exact 2.57812 daily 2.57812 (published 2.5781300000)
  half-even | 2019-07-11 29-Year 10-Month 2019-07-15 | BOTH_ORDERS to NEITHER exact 4.76562 daily 4.76562 (published 4.7656300000)
  half-even | 2022-05-11 10-Year 2022-05-16 | BOTH_ORDERS to NEITHER exact 0.07812 daily 0.07812 (published 0.0781300000)
  half-even | 2022-05-12 30-Year 2022-05-16 | BOTH_ORDERS to NEITHER exact 0.07812 daily 0.07812 (published 0.0781300000)
  half-even | 2022-07-12 9-Year 10-Month 2022-07-15 | BOTH_ORDERS to NEITHER exact 4.76562 daily 4.76562 (published 4.7656300000)
  half-even | 2022-07-13 29-Year 10-Month 2022-07-15 | BOTH_ORDERS to NEITHER exact 4.76562 daily 4.76562 (published 4.7656300000)
  ```

  The other 5 ties round half up to a figure ending in 8, which half to even keeps, so their class does not change.
  The test pins the 12 keys, each with its change of class and its two half-to-even values.

#### Cross-field, classifier and refusal tests

- `CrossFieldTest` (criterion 9): over every record, each `PUBLISHED_INTEREST` record has the interest class
  `TIE_LOWER_NEIGHBOUR` or `NEITHER`, and the class is not empty. It holds on this copy: the one such record, auctioned
  on 2015-09-10, is `TIE_LOWER_NEIGHBOUR` (B9). Nothing is logged under the cross-field check.
- `ClassifierTest`, six tests on eight made-up records, written under `target/` and read with the reader. Each is a new
  issue on a coupon date with a coupon and a high yield of 4.5, so A is 0 and P is 100 exactly, and the records differ
  in term, auction date, dated date, first period and published strings. The tests: the six-place boundary is the
  earliest auction date with a six-place price string, not the first row's, and with no such string there is none;
  from the boundary on, a price string of `100` is zero-padded and matches rounded once, and `99.999999` differs; before
  the boundary, or with no boundary, a price is compared at three places (`THREE_PLACE` and `THREE_PLACE_DIFFERS`);
  where rounded once and the worked-example order both match, the class is `ONCE`, and a `Short` record with no
  published price is `NOT_PUBLISHED` before it is `OUTSIDE_MODEL`; a dated date that is not prev is `OUTSIDE_MODEL`
  with no trace; and so is a `Short` first period.
- `RefusalCaseTest` (criterion 13), adapted from route-reconcile's at `57cb35e` for the one file kind here: it lists
  the folders under `src/test/resources/bad/`, needs at least 15, and for each compares the whole refusal line, file
  name, line and message, with the folder's `refusal.txt`. There are 26 folders. Each `auctions.csv` is the header and
  one to three rows copied from lines 2 and 3 of the data file, with one thing changed. Against the refusals of
  `docs/FORMAT.md` section 2:
  - the six whole-file refusals and the 5,001st row: `AuctionCsvReaderTest`, with files made under `target/`;
  - an empty file: `empty-file`; a line 1 that is not the header: `header-renamed` (the file of criterion 5); a last
    line with no line feed: `no-final-line-feed`;
  - the field count: `eighteen-fields`, `twenty-fields`; an empty field: `empty-field`; a field over 32 characters:
    `field-too-long`;
  - dates: `date-not-iso`, `date-not-real`; decimals: `decimal-signed`, `decimal-exponent`, `decimal-too-many-places`,
    `decimal-too-long`; `null` where it is not allowed: `null-not-allowed`;
  - values outside their allowed values: `type-not-note-or-bond`, `inflation-indexed`, `floating-rate`,
    `frequency-not-semi-annual`, `first-period-unknown`, `reopening-not-yes-or-no`; the term pattern:
    `term-not-matched`;
  - the order checks: `issue-not-after-auction`, `maturity-too-soon`, `maturity-too-late`, `dated-after-issue`; a
    repeated key: `key-repeated`.
  - `FixturePathCaseTest` now checks these folders too: each holds both files and has a plain lower-case name.

#### The golden tests, both ways

- Read in `GoldenCases`, `ScheduleGoldenTest`, `AccruedInterestGoldenTest` and `PriceGoldenTest`, no change needed.
  For `table1`, `table2` and `month-end`, each expected line is one test, and the tool's values for it must hold
  exactly the line's keys. For `I.D-1`, `I.D-2`, `II.A`, `II.D` and `i-zero`, each expected line is one test against
  the tool's line in the same place, and a tool line past the last expected line is a failing test of its own; every
  key of these five `inputs.txt` files is read. `GoldenCasesTest` pins the listing of cases to the eight that these
  tests read. `cases/II.D/trace.txt` is read by no test yet: `TraceGoldenTest` comes with the printers, not built yet.
- Disagreement log: nothing to add. Every expected line matched, and no new test disagreed with a case file.

#### Runs and size

- No run against a changed main class was made: a temporary change to main code, to see the new tests fail against
  it, was refused by this session's permission check and not made. Each contrast above is itself a change of one
  choice that fails on named records.
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 224 tests, 0 failures, 0 errors, 0 skipped. That is the 186 of B10 and 38
  more: the seeded runs, 6 classifier tests, the cross-field test, 4 contrasts and 26 refusal folders.
- Counted lines of the new and changed files, by an awk copy of the `LineCounter` rule: `ContrastTest` 112,
  `HalfEvenOrders` 41, `DoubleRecompute` 25, `NoMonthEndSchedule` 20, `ClassifierTest` 82, `CrossFieldTest` 20,
  `RefusalCaseTest` 35, and `FractionTest` 166, 55 more than before.
- `.\demo.cmd counts` after this step: 2390 Java lines in 44 files, stop line 2650. That is 390 counted lines more
  than after B10 (2000), and 260 under the stop line.

### B12. The co-author line of each commit, by date, as `git log` shows it (2026-11-30)

- Written with Claude Opus 5.5, in the step that fixes the review findings (F1). No earlier entry is changed.
- Read with `git log --reverse` on 2026-11-30, with each commit's date and co-author line:
  - 2026-11-26: 9 commits, `d148529` to `0befd04`, each with the Claude Opus 5.5 line.
  - 2026-11-29: 4 commits, `77c11b5`, `d6c52da`, `245d1fd` and `cc895a9`, each with the Claude Fable 5.2 line.
  - 2026-11-30: 12 commits, `b9f0dc5` to `d3ab218`, each with the Claude Opus 5.5 line. The commits of the step that
    fixes the review findings carry the same line.
- O3 says that commits from 2026-11-29 on carry the co-author line of the model of that day's run, and that the
  earlier commits keep theirs. That sentence held for the commits of 2026-11-29 only. The steps from 2026-11-30 on
  were run with Claude Opus 5.5 again, as the "Written with" line of each entry from then on says (B7 to B11, C2, O8
  to O10, S1). O8 names `d6c52da`, `245d1fd` and `cc895a9` as commits of the run of 2026-11-29; `77c11b5`, of the
  same day, carries the same line. The earlier commits keep their lines, and O3 and O8 stay as written.

### B13. The clean-clone pass and the demo timing (2026-11-30)

- Written with Claude Opus 5.5, in the DevOps step. This step did not open the oracle step's folder, the copy made
  for its checks or any copy of its program, and changed no file under `src`, `cases`, `data` or `tools`.
- In a fresh `git clone` of `f62e669` in a scratch folder, with JDK 26.0.2.1: `bash ./mvnw -B verify` in Git Bash, a
  cold-cache build with an empty local repository folder, five runs of `.\mvnw.cmd -B verify` in a row, the demo
  timing against a `java Hello.java` baseline, `bash ./demo.sh` against `.\demo.cmd`, `git status --porcelain` and
  the `git ls-files -s` and `--eol` checks. Every build was green with 227 tests, 0 failures, 0 errors and 1 skipped
  (the drill); the demo median was 0.110 s against a baseline median of 0.238 s, a PASS. The figures and commands
  are in `docs/evidence/timings.txt`.
- Nothing broke on the clean clone, so no file was changed to make it pass. No code was changed for a timing figure.
- The demo timed is the skeleton's command line, which is all `Main` holds at this commit (B10, F1). The timing is to
  be taken again once the command line with its printers is committed.
- The workflow file has not been run. Its committed blob is the same as route-reconcile's at `57cb35e`.
- Free memory was read before every Maven, demo and java run of this step and was above the floor each time. Other
  programs were open during the runs, as `timings.txt` says, and none was closed. The scratch folders were deleted
  after the pass.

### B14. The author and committer fields of every commit (2026-12-01)

- Written with Claude Fable 5.2, in the step that fixes the review findings of the output layer (F2). No earlier
  entry is changed.
- `git log --format='%an|%cn'` shows one author name and one committer name, the same, on every commit. The author
  and committer of every commit is the git identity set on the machine the AI agents ran on. Each commit was made by
  an AI agent, and its co-author line names the model.
- B12 gives the co-author lines by date up to `d3ab218`. Read again with `git log` on 2026-12-01: of the 44 commits
  up to `41c11e8`, 40 carry the Claude Opus 5.5 line and 4 the Claude Fable 5.2 line. The commits of this step carry
  the Claude Fable 5.2 line.

## Size checkpoint

### C1. 1749 counted lines at core green, over 1,650: the cut order applies (2026-11-30)

- Run in the price formula step (B8), on the files of its commit, after `.\mvnw.cmd -B verify` was green: `Fraction`,
  `CouponSchedule`, the reader, `AccruedInterest` and `PriceFormula` are built and green, with their golden tests.
  Free memory was read first and was above the floor. `.\demo.cmd counts` printed:

  ```
  Java lines (non-blank, non-comment, src/main, src/test and tools): 1749 in 28 files (cap 3000)
  Drill headroom: 200 lines held back for practice drills
  Size slack: 150 lines kept unused for later fixes
  Build limit: 2800 lines (cap less drill headroom)
  Stop line: 2650 lines (build limit less size slack)
  Longest line: 120 characters at src/main/java/auctions/formula/PriceTrace.java:46 (limit 120)
  Largest class: 126 lines in src/test/java/auctions/data/AuctionCsvReaderTest.java (limit 200)
  ```

- Section 17 of the build spec, kept outside this repo, puts this figure at about 1,630, applies its cut order when
  the figure is over 1,650, and stops the build when it is over the stop line of 2,650. 1749 is over 1,650 and under
  2,650, so the cut order is applied now, in its order:
  1. The `trace <auction-date> <term>` command, and acceptance criterion 34, which runs it: not built. The command
     line builds `demo`, `check`, `example II.D`, `sample` and `counts`. `demo` and `example II.D` stay.
  2. Unit tests beyond the minimums of the test plan in section 11 of the build spec: later steps write none. This
     item also reaches tests already committed: `CouponScheduleTest`, `GoldenCasesTest`, the period test of
     `AccruedInterestGoldenTest` and the orders test of `PriceGoldenTest` are not among those minimums. Which of them
     go is left to the manager; this step removed none.
  3. `MainTest` cases beyond one per command and exit code: the command line step writes one test per command and
     exit code.
  4. The `month-end` golden cases beyond the eight required: not applied. They are lines of a case file written by
     the oracle step, which no agent that has seen the Java code edits, and `ScheduleGoldenTest` reads them with no
     Java line of their own, so removing them would free no counted line. The Table 1 test stays.
  5. Because item 1 is cut, `TracePrinterTest` checks four fixed cases in place of a loop over every committed
     record: the headline record, example II.D, one record before the six-place boundary, and one made-up record
     with the longest term and 10-character prices.
- 901 lines remain under the stop line (2650 less 1749) and 1051 under the build limit (2800 less 1749). Nothing on
  the never-cut list of section 17 of the build spec is cut.

### C2. The checkpoint run again, and the committed unit tests beyond the minimum set removed (2026-11-30)

- Written with Claude Opus 5.5. Run after the commit that adds the oracle step's program (O10, `0489444`), which adds
  no Java file. JDK 26.0.2.1. Free memory was read before every Maven and demo run of this step and was above the
  floor each time.
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 190 tests, 0 failures, 0 errors, 0 skipped. Then `.\demo.cmd counts`
  printed "1749 in 28 files (cap 3000)" and "Stop line: 2650 lines (build limit less size slack)", the figure of C1.
  It is over 1,650, so the cut order of C1 stands.
- Why the rest of cut item 2 is taken now. The files still to be copied from route-reconcile at `57cb35e` (the two
  ASCII tests, `DeterminismRulesTest`, `FixturePathCaseTest`, `RepoFiles`, the two README tests and
  `RefusalCaseTest`) count 358 lines, by an awk copy of the `LineCounter` rule run on `git show` output of that
  commit. Those come on top of the classes and classifier, the printers, the command line and the test engineer's
  tests, so the 901 lines left under the stop line do not hold the remaining work at the sizes set for it.
- Cut item 2 on the tests already committed. Each one below is outside the minimum set of section 11 of the build
  spec, kept outside this repo. The build was green before the removal. The tests were removed for size under the
  cut order, not to make a test pass, and no code under `src/main` changed.
  - `src/test/java/auctions/dates/CouponScheduleTest.java`, 8 tests, 91 counted lines: the file is removed. The
    schedule's tests in the minimum set are the golden ones, `ScheduleGoldenTest` over `table1` and `month-end`. No
    committed test now covers a February 28 maturity in a leap year, which is not month-end (B5); a maturity on the
    30th, whose February coupon moves without carrying into later months; or the schedule's refusals (a date on or
    after maturity, a date off the schedule, an end before its start, and the limit of 63 half-years on the search).
  - `GoldenCasesTest`: the test of the `agree` comparison, 13 counted lines. The four `agree 8` lines of `II.A` and
    `II.D` still go through that comparison in `PriceGoldenTest`. The test of the listing stays: the folder named
    `oracle` is skipped by exact name, `II.B` and `II.C` are left out, and a folder without `expected.txt` fails,
    which section 11 requires of the golden tests.
  - `AccruedInterestGoldenTest`: the unit test of a period of no days, a reversed period and a period past maturity,
    16 counted lines.
  - `PriceGoldenTest`: the unit test of the three price orders on made-up figures, 12 counted lines. Until the
    classifier and the contrasts are built, no committed test tells the rounded-once order from the worked order or
    reaches the published-interest order (B8).
  - B5, B7 and B8 keep their words.
- After the removal: `.\mvnw.cmd -B verify`: BUILD SUCCESS, 179 tests, 0 failures, 0 errors, 0 skipped.
  `.\demo.cmd counts` printed:

  ```
  Java lines (non-blank, non-comment, src/main, src/test and tools): 1617 in 27 files (cap 3000)
  Drill headroom: 200 lines held back for practice drills
  Size slack: 150 lines kept unused for later fixes
  Build limit: 2800 lines (cap less drill headroom)
  Stop line: 2650 lines (build limit less size slack)
  Longest line: 120 characters at src/main/java/auctions/formula/PriceTrace.java:46 (limit 120)
  Largest class: 126 lines in src/test/java/auctions/data/AuctionCsvReaderTest.java (limit 200)
  ```

  That is 132 counted lines fewer (1749 less 1617). 1033 lines remain under the stop line (2650 less 1617).
- The whole cut order as it now stands: item 1 (no `trace` command, no criterion 34), item 3 (`MainTest`, one test
  per command and exit code) and item 5 (`TracePrinterTest`, four fixed cases) hold for the later steps as C1 says;
  item 2 is taken on the committed tests above and holds for every later step, which writes no unit test beyond the
  minimum set; item 4 is not taken, for the reason C1 gives. Nothing on the never-cut list is cut.
- Each later step is given a line limit in its brief, kept outside this repo, so that together they stay inside the
  stop line with lines left for the fixes after the reviews. A step that cannot keep to its limit stops and reports
  before it commits.

## Oracle step

### O1. The folder given to the oracle step (2026-11-26)

- Made in Git Bash from this repo's root after the model documents were committed in `fd7bc94`, with no Java run.
  `ls /c/scratch/bond-auction-recompute-oracle` first reported no such folder, so nothing was renamed. Then:

  ```
  mkdir /c/scratch/bond-auction-recompute-oracle
  cp docs/MODEL.md docs/FORMAT.md docs/ASSUMPTIONS.md /c/scratch/bond-auction-recompute-oracle/
  cp <saved copy>/ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt /c/scratch/bond-auction-recompute-oracle/
  ```

  The saved copy is named by its file name only; `docs/SOURCES.md` gives its URL and read date.
- `BRIEF.md` was then written into the folder with an editor. It holds the required cases, the trace layout with its
  `example` form, the rule for printed figures that the regulation computed from rounded figures (the method only),
  the rule for the two figures the regulation does not print, the ASCII rule, the ending of `cases/NOTES.md` and the
  wording lists. It is never copied into this repo.
- Files given: `MODEL.md`, `FORMAT.md` and `ASSUMPTIONS.md`, byte for byte as committed in `fd7bc94`; the saved
  regulation text; and `BRIEF.md`. No source code, no tests and no data file.
- Listing before the oracle step, from `ls -A1`, `wc -c` and `sha256sum` in the folder:

  ```
  ASSUMPTIONS.md                                              8435  f1208066cfffa58fe720376ff33c6f6f23756317c9756d43f85c73efe5d00dbc
  BRIEF.md                                                   14385  345d3bfe2b7b1c0d8db5917e7e9615aae992eb9af3bc07278dd811710eb58298
  FORMAT.md                                                  12463  41830c17f44b83fb5fcd96a1969fab7828490896fcf4cbacb6f4df57bf3c8fbd
  MODEL.md                                                    7896  b6c3c74f2a5b6e0ae70b9c4a9b68d5cbcac6d09e9789804fd672d571dc173936
  ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt  173587  4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae
  ```

- Still to record here: the listing after the oracle step, the copy-back command, the commit hash and the
  disagreement log.

### O2. The oracle step returned no files (2026-11-26)

- The separate agent's run ended with an empty report: no account of its work and no list of what it left undone.
  This entry was written with no Java run.
- Listing after the oracle step, from the same `ls -A1`, `wc -c` and `sha256sum` in the folder:

  ```
  ASSUMPTIONS.md                                              8435  f1208066cfffa58fe720376ff33c6f6f23756317c9756d43f85c73efe5d00dbc
  BRIEF.md                                                   14385  345d3bfe2b7b1c0d8db5917e7e9615aae992eb9af3bc07278dd811710eb58298
  FORMAT.md                                                  12463  41830c17f44b83fb5fcd96a1969fab7828490896fcf4cbacb6f4df57bf3c8fbd
  MODEL.md                                                    7896  b6c3c74f2a5b6e0ae70b9c4a9b68d5cbcac6d09e9789804fd672d571dc173936
  ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt  173587  4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae
  ```

  These are the same five files, sizes and SHA-256 as the listing before, in O1. `find . -mindepth 1` in the folder
  lists only these five files: no case folder and no `NOTES.md`. No other scratch folder of this build holds a file
  written after `BRIEF.md`.
- Copy-back command: none was run, because there was nothing to copy. This repo has no `cases/` folder.
- Commit hash: none. The commit `test: worked examples and tables transcribed by the oracle step` was not made. With
  no files it would be an empty commit: it would record a transcription that did not happen, and it would not add
  `cases/II.D/expected.txt`, so it could not show the cases committed before `PriceFormula`.
- The cases were not written in this step either. They must come from an author other than the agents that build
  the code, worked by hand from the regulation's text and the three model documents only.
- Disagreement log: empty, as no case exists yet.
- What the build does instead:
  1. The oracle step is run again as its own step, by a new separate agent, in the same folder. The folder is
     unchanged, and `docs/MODEL.md`, `docs/FORMAT.md` and `docs/ASSUMPTIONS.md` still have the SHA-256 listed above
     (no change since `fd7bc94`), so the same five files can be given again as they are.
  2. Until its cases are committed, no module that uses them starts: the golden case reader with `AccruedInterest`,
     `PriceFormula` with `PriceTrace`, the classes with `Classifier`, the printers and the command line. `Fraction`,
     `CouponSchedule` and the reader use no case and are done.
  3. When a run returns files, they are copied back and checked, the commit above is made, and a new entry here
     records the listing after, the copy-back command and the commit hash.
  4. If the next run also returns nothing, the build waits at this point. No case file is written by an agent that
     builds the code, and no golden test is skipped or weakened to go on.

### O3. The second run of the oracle step returned no files (2026-11-29)

- How the build got here: it started on 2026-11-26 on another machine, and the first run of the oracle step
  returned no files (O2). The person who commissioned this repo then approved a second run of that step by a
  separate agent. That run was made on 2026-11-29 on this machine, a different PC, with a different model. Commits
  from 2026-11-29 on carry that model's co-author line, and the earlier commits keep theirs. This entry was written
  with no Java run.
- The second run ended as the first did. Its report reads "agent returned nothing", and its list of work left undone
  holds the one word "unknown": no account of its work and no file.
- Listing before the second run: the listing in O2, taken on 2026-11-26 after the first run. This step started after
  the second run had ended, so it could take no new listing before it. On this machine the folder
  `/c/scratch/bond-auction-recompute-oracle` and its five files have modification times from 21:20:28 to 21:21:37
  on 2026-11-26 (`ls -lA --time-style=full-iso`, and `stat` on the folder), all earlier than the second run.
- Listing after the second run, taken on 2026-11-29 with the same `ls -A1`, `wc -c` and `sha256sum` in the folder:

  ```
  ASSUMPTIONS.md                                              8435  f1208066cfffa58fe720376ff33c6f6f23756317c9756d43f85c73efe5d00dbc
  BRIEF.md                                                   14385  345d3bfe2b7b1c0d8db5917e7e9615aae992eb9af3bc07278dd811710eb58298
  FORMAT.md                                                  12463  41830c17f44b83fb5fcd96a1969fab7828490896fcf4cbacb6f4df57bf3c8fbd
  MODEL.md                                                    7896  b6c3c74f2a5b6e0ae70b9c4a9b68d5cbcac6d09e9789804fd672d571dc173936
  ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt  173587  4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae
  ```

  These are the same five files, sizes and SHA-256 as in O1 and O2. `find . -mindepth 1` in the folder lists only
  these five files: no case folder and no `NOTES.md`.
- The other scratch folders of this build: a `find` over all of them for a file named `NOTES.md`, `inputs.txt`,
  `expected.txt` or `trace.txt`, and for a folder named `cases` or after one of the required cases, prints nothing.
  Four files there are newer than `BRIEF.md`: the memory log, and three files of the tooling that restarted the
  build on this machine. None of them is a case file.
- Copy-back command: none was run, because there was nothing to copy. This repo still has no `cases/` folder, and
  `git ls-files cases` prints nothing.
- Checks before a commit of copied files: none could be made, as no case file and no notes file came back. The
  company-name, publish wording, dash and non-ASCII searches of the build spec, kept outside this repo, were typed
  on the command line in Git Bash and run on this file with this entry in it, and on the message of the commit
  that adds this entry. They printed nothing.
- Commit hash: none. The commit `test: worked examples and tables transcribed by the oracle step` was not made, for
  the reason given in O2: with no files it would be an empty commit, it would record a transcription that did not
  happen, and it would not add `cases/II.D/expected.txt`.
- The cases were not written in this step either. As O2 says, they must come from an author other than the agents
  that build the code.
- Disagreement log: empty, as no case exists yet.
- State of this repo when this entry was written: `git status --porcelain` and `git remote -v` print nothing, and
  the last commit is `0befd04`, the one that added O2. `sha256sum` of `docs/MODEL.md`, `docs/FORMAT.md` and
  `docs/ASSUMPTIONS.md` prints the SHA-256 listed above, and `git diff --stat fd7bc94 HEAD` on those three files
  prints nothing.
- What the build does instead, as item 4 of O2 set out:
  1. The build waits at this point. No module that uses the cases starts: the golden case reader with
     `AccruedInterest`, `PriceFormula` with `PriceTrace`, the classes with `Classifier`, the printers and the
     command line. `Fraction`, `CouponSchedule` and the reader use no case and stay as committed.
  2. No case file is written by this step or by any agent that builds the code. No golden test is written against
     made-up expected values, and none is skipped or weakened to go on.
  3. Two runs by a separate agent have now returned nothing. Whether the oracle step is run a third time, by which
     separate author and with what change, is for the person who commissioned this repo to settle. This step cannot
     start another agent and does not settle it.
  4. A further run can use the same folder as it is: its five files are unchanged since O1.
  5. When a run returns files, they are copied back to `cases/` and `cases/NOTES.md` and checked, and the commit
     named above is made before any module in item 1 is added. A new entry here then records the listing after, the
     copy-back command and the commit hash.

### O4. The oracle step's method changed to a program of its own (2026-11-29)

- The first two runs of the oracle step returned no files (O2, O3). What is known: each run was ended by the model
  provider's automated safeguards before a file was written.
- The build's own inference, not a known cause: the first method asked for every figure to be worked by hand with all
  the arithmetic written out, and that long written working may be what was stopped.
- The person who commissioned this repo then chose a program-based method from three options the build put to him.
  The method was designed by AI agents, and the program is written by a separate AI agent.
- This replaces the sentence in O2 that the cases must be worked by hand from the regulation's text and the three
  model documents only. O1 to O3 stay as written.
- What changed in the method:
  - The author is still a separate agent that works only in the oracle folder and is given none of this repo's code,
    tests or data. Its inputs are still five files: `MODEL.md`, `FORMAT.md` and `ASSUMPTIONS.md`, the saved
    regulation text and a brief. `FORMAT.md` is copied again after this commit and the brief is rewritten for the
    new method; the next entry records both.
  - It no longer works the arithmetic by hand. It writes one small program of its own, `oracle.py`, from the
    regulation's text and the model documents only, and runs it in its folder with `python -I oracle.py`. The
    program is Python, standard library only, and holds every number as a whole number or an exact fraction.
  - Figures the regulation prints are transcribed as printed, as before, the 48 day counts of Table 1 among them.
    The program computes the figures the regulation does not print: the exact-order interest values of `I.D-1` and
    `I.D-2`, two lines of `cases/II.D/trace.txt`, the `month-end` schedules and the `i-zero` case. It also compares
    each printed figure of the required cases with its own value. Where the two differ, the printed figure stays
    the expected line and the difference is logged in this file.
  - k on an `agree <k>` line comes from a bound on the rounded figures the regulation used, which the program
    computes and prints beside the observed gap. It never comes from the observed gap.
  - `cases/NOTES.md` says where each expected line comes from, `printed` or `computed`. It holds no hand working.
  - `II.B` and `II.C` are transcribed only. The program computes nothing for them.
- Documents edited in the commit that adds this entry, because they described the first method:
  - `docs/FORMAT.md` section 3, first paragraph: the figures of the case files are transcribed from the regulation's
    printed examples and tables or, where it prints none, computed by the oracle step's own program;
    `cases/NOTES.md` says where each expected line comes from; and `cases/oracle/` is not a case folder.
  - `docs/FORMAT.md` section 4, the last sentence of "The `example` form": every figure in `cases/II.D/trace.txt` is
    either printed in the regulation or computed by the oracle step's program.
  - `docs/SOURCES.md` section 1: the "Transcribed" line is now "Transcribed and computed", and it names the program
    as a Python file kept with its output under `cases/oracle/`.
  - No model rule, key or layout changed. `docs/MODEL.md` and `docs/ASSUMPTIONS.md` are as committed in `fd7bc94`.
- Not in that commit: the class comment of `src/test/java/auctions/dates/CouponScheduleTest.java` still says that its
  unit cases were worked by hand. They are the schedule's own unit cases, not figures of the oracle step. The comment
  is to read "Unit cases written from". A Java file is changed only with a full build run before its commit, and
  this step ran no Java, so that change is left for a later commit.
- Where the program and its output will live, and when each is committed:
  - `cases/oracle/oracle.py` and `cases/oracle/oracle-output.txt`, kept as evidence. `cases/oracle/` is not a case
    folder, and every listing of case folders skips the one folder named `oracle`. Nothing in the build, the tests,
    the demo or the workflow file runs the program, and none of them needs Python.
  - `oracle-output.txt` is committed with the case files. The SHA-256 of `oracle.py` and of `oracle-output.txt` are
    recorded in this file in that same commit.
  - `oracle.py` is committed later: only after the price and accrued-interest code is committed with its golden
    tests passing. Until then the agents that write that code are told not to open the oracle folder or any copy of
    the program. That is an instruction to agents, not an enforced barrier.
- If the run returns no files, stops part way or fails the checks made before anything is copied back, nothing is
  copied back, a dated entry here records it, and the build waits for the person who commissioned this repo.
- This entry was written with no Java run. The company-name, publish wording, dash and non-ASCII searches of the
  build spec, kept outside this repo, were typed on the command line in Git Bash and run on the three edited files
  and on the message of the commit that adds this entry. They printed nothing.

### O5. The folder given to the oracle step for the program-based run (2026-11-29)

- Made in Git Bash from this repo's root after the documents were edited in `d6c52da` (O4), with no Java run. The
  folder is `/c/scratch/bond-auction-recompute-oracle`, the one of O1. Its copy of `FORMAT.md` was replaced with:

  ```
  cp docs/FORMAT.md /c/scratch/bond-auction-recompute-oracle/FORMAT.md
  ```

  `cmp` of the new copy against `git show HEAD:docs/FORMAT.md`, with `d6c52da` as HEAD, prints nothing.
- `BRIEF.md` was then rewritten in the folder with an editor, for the new method. It holds the required cases and
  the case-file rules; the method; the rules of the program (its header words, its two imports, the barred number
  forms, the one rounding function with its start-up checks, the one output function, the one file it writes, the
  size limits and what to do at them); the line format of the output file; the rule for `agree <k>` and the rule
  for the two figures the regulation does not print (the method only); the trace layout with its `example` form;
  the ASCII rule; what `cases/NOTES.md` holds and how it ends; and the wording lists. It is never copied into this
  repo.
- Files given: `MODEL.md` and `ASSUMPTIONS.md`, byte for byte as committed in `fd7bc94`; `FORMAT.md`, byte for byte
  as committed in `d6c52da`; the saved regulation text; and `BRIEF.md`. No source code, no tests and no data file.
- Listing before the run, from `ls -A1`, `wc -c` and `sha256sum` in the folder:

  ```
  ASSUMPTIONS.md                                              8435  f1208066cfffa58fe720376ff33c6f6f23756317c9756d43f85c73efe5d00dbc
  BRIEF.md                                                   36501  210f8c25f591204e15f615f6823018a7d8bccfcba120a86fd86a3d07d9587f0f
  FORMAT.md                                                  12864  74569d08207cd4396125d5b80f65625a80703d218b77e21bf96e015aad42ae83
  MODEL.md                                                    7896  b6c3c74f2a5b6e0ae70b9c4a9b68d5cbcac6d09e9789804fd672d571dc173936
  ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt  173587  4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae
  ```

  `ASSUMPTIONS.md`, `MODEL.md` and the saved regulation text are unchanged: the same sizes and SHA-256 as in O1.
  The size and SHA-256 of `FORMAT.md` and of `BRIEF.md` are new. `find . -mindepth 1` in the folder lists only
  these five files.
- The interpreter, recorded in Git Bash before the run with `command -v python` and `python -I --version`:

  ```
  /c/Users/aleks/AppData/Local/Programs/Python/Python312/python
  Python 3.12.10
  ```

  The command is always `python`. These two were the only Python commands of this step.
- The one command the separate agent may run: `python -I oracle.py`, in its folder, in Git Bash, as often as it
  needs. It runs nothing else: no other interpreter, no package install, no network and no command outside its
  folder. It writes its files with its file tools, inside the folder only.
- What the run is to leave in the folder: `oracle.py` and the `oracle-output.txt` that the program writes, at the
  folder's top level; and under `cases/` there, the ten case folders (`table1`, `table2`, `I.D-1`, `I.D-2`, `II.A`,
  `II.D`, `month-end`, `i-zero`, `II.B` and `II.C`) and `NOTES.md`.
- Still to record here: the listing after the run, the results of the checks made before anything is copied back,
  the copy-back commands, the SHA-256 of `oracle.py` and of `oracle-output.txt`, the commit hash and the
  disagreement log.
- This entry was written with no Java run. The company-name, publish wording, dash and non-ASCII searches of the
  build spec, kept outside this repo, were typed on the command line in Git Bash and run on this file with this
  entry in it, and on the message of the commit that adds this entry. They printed nothing.

### O6. The program-based run returned files, and one check made before copy-back did not pass (2026-11-29)

- The third run of the oracle step was made on 2026-11-29 on this machine by a separate agent, with the method of
  O4 and the folder of O5. It ended with a report and left files in `/c/scratch/bond-auction-recompute-oracle`.
  The report names two things the run did not do: it did not ask the interpreter for its version, and it ran
  searches of its own but not the checks that follow the run. This entry was written with no Java run.
- Listing after the run, from `ls -A1`, `wc -c` and `sha256sum` in the folder, with the files under its `cases`
  folder listed by path:

  ```
  ASSUMPTIONS.md                                              8435  f1208066cfffa58fe720376ff33c6f6f23756317c9756d43f85c73efe5d00dbc
  BRIEF.md                                                   36501  210f8c25f591204e15f615f6823018a7d8bccfcba120a86fd86a3d07d9587f0f
  FORMAT.md                                                  12864  74569d08207cd4396125d5b80f65625a80703d218b77e21bf96e015aad42ae83
  MODEL.md                                                    7896  b6c3c74f2a5b6e0ae70b9c4a9b68d5cbcac6d09e9789804fd672d571dc173936
  cases/I.D-1/expected.txt                                     427  4ba33e1c3aa078c3f67a4c3151623b9d55c9ff9f7329cfc393b5be2f368c0fdf
  cases/I.D-1/inputs.txt                                       357  9a6966471db0630ce62646578b2f8fcb98c9f0b8d46d3550d212780ec603974f
  cases/I.D-2/expected.txt                                     648  244b75d6f850d6d2e5707cdf8b9f5dd11c8130d7712ac133d951785a9fc2f9f3
  cases/I.D-2/inputs.txt                                       425  be7ce5f13f5c8b39db9c18c154eec53fc15c9bbf38eebc98a5e78877512daf1a
  cases/II.A/expected.txt                                      224  c091dbdd8286902d003c7fb2bf21292b4d15fc1d4245f48b5c54e1b4dea3972f
  cases/II.A/inputs.txt                                        221  92e34023c1b797e28ecf619b86a26fad4cd767e8b1d12f409c642b48c995448d
  cases/II.B/expected.txt                                      300  df1997bb0e6f046156894e8603e8a816ae9166437dee1f03729e14e42b5712ce
  cases/II.B/inputs.txt                                        140  eec747c489ed561db7aa1d2af5c5ab38b8c13ec572766f4ee118bd399a3f7b70
  cases/II.C/expected.txt                                      411  87884b913cb8efb5a6e936f9ae2bea2d34f6724393b9105ae4f3b424907b1106
  cases/II.C/inputs.txt                                        140  1c625e52b0ed58abaebea16d65eb0edbb1cf2a1c24e38f6e198a3770fbc2c7cb
  cases/II.D/expected.txt                                      266  842fd67e40e3841204b44b899fb2be8652b06cdf575949365749155250731344
  cases/II.D/inputs.txt                                        115  56f40a86445237bed19be932bcbbb9c553d6114edccb9bd0d459d331263434dd
  cases/II.D/trace.txt                                        1123  1b4ea05358edee9327ffb8a96dbb08b40e0618cba6a613d397d8d3dc20cf99bf
  cases/NOTES.md                                             15833  a07c85dff95320b55092323a9bef9836eaed53a864fdb870eff10607c9633a35
  cases/i-zero/expected.txt                                    330  738d483bed785cc4cba480a4d1aa869478d73314051bb3360b14f8153ed4bf4d
  cases/i-zero/inputs.txt                                      255  9a7c2035cb7723515b122ee6076e033e8edb29c82c452a9fc57deaf00c6039b6
  cases/month-end/expected.txt                                3107  c987498592ebfd647ea5ed3c5d80220ec63c3b15d34c95afbad4e6a98c193b12
  cases/month-end/inputs.txt                                   184  e354b6b01bdf7fd9f6c9be3ee93fe1ffa6909bc4c4d4ad191da40e006cf8777d
  cases/table1/expected.txt                                   2480  182fc806bd34184782c679251260e02e8e9f476d2e5be30bb63c766c4c28a568
  cases/table1/inputs.txt                                      130  6402553889efbfb5029a1fc1db16cec0be38069b9791ee7258171e7f53b97d10
  cases/table2/expected.txt                                   1202  be9a5835e08b775d6551503c851b4922adac43c7e7f2f52bc90de6a333227cf5
  cases/table2/inputs.txt                                      128  b727c0372fe842f5cc3f6baff0e1ecb11be908cfc6acfa1203a5bff48174602c
  ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt  173587  4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae
  oracle-output.txt                                          14701  db786e79b73f1175c2acf09035e97f963b1ab7663091d7773f1f226ac41b366b
  oracle.py                                                  17783  1f090fad723bf3ec7e64dda97b3b5ae565372c9eeedd0d4b556085527f8d29c9
  ```

  The five files given are unchanged: the same sizes and SHA-256 as in O5. The run added 24 files: `oracle.py`,
  `oracle-output.txt`, `cases/NOTES.md` and the 21 files of the ten case folders. `find . -mindepth 1` in the
  folder lists these 29 files and 11 folders and nothing else. `wc -l` prints 334 for `oracle.py` and 248 for
  `oracle-output.txt`.
- Four checks were made in Git Bash before anything was copied back. Three passed and one did not.
  1. **The rerun: passed.** The folder was copied with `cp -r` to `/c/scratch/bond-auction-recompute-oracle-check`,
     which did not exist before. In the copy, `oracle-output.txt` was removed and `python -I oracle.py` was run. It
     exited 0, printed nothing and wrote the file again. `cmp` of the new file against the oracle folder's
     `oracle-output.txt` printed nothing. `grep -U -c` for a carriage return printed 0 for `oracle.py` and 0 for
     `oracle-output.txt`.
  2. **The files: passed.** The ten case folders are present (`table1`, `table2`, `I.D-1`, `I.D-2`, `II.A`,
     `II.D`, `month-end`, `i-zero`, `II.B` and `II.C`). Each holds `inputs.txt` and `expected.txt` and nothing
     else, except `II.D`, which also holds `trace.txt`. `NOTES.md`, `oracle.py` and `oracle-output.txt` are
     present.
  3. **The separate agent's recorded tool calls: not passed.** They were read with a script kept outside this
     repo, which lists every call and ends with PASS, REVIEW or FAIL.
     - The script: `audit-oracle.mjs`, SHA-256
       `191b2e2321b58a9fd2beeb586a9f11db80f72812392885c3c9b2b4e8a9ed1633`.
     - Tool calls read: 63. One read of the brief with a file tool, one call to a task list, 60 calls in Git Bash
       and the final report.
     - Paths outside the oracle folder: none. Each of the 60 Git Bash calls starts with `cd` into the folder.
     - Commands run: `python` three times, each time as `python -I oracle.py`; the text tools `cat`, `grep`,
       `sed`, `head`, `tail`, `od`, `tr`, `sort`, `find`, `ls`, `mkdir`, `printf` and `echo`; and the shell's own
       `for`, `while`, `case`, `if`, `read` and `[`. No other interpreter, no package install and no network
       command.
     - How the files were written: with those shell commands, not with the agent's file tools as O5 set out.
       `oracle.py`, the `inputs.txt` files, `NOTES.md` and the `expected.txt` of `II.B` and `II.C` were written
       with `cat` and here-documents, and `oracle.py` was then changed twice with `sed -i`. The `expected.txt` of
       the other eight cases were made with `printf` for the comment lines and `sed` over the lines of
       `oracle-output.txt`. `II.D/trace.txt` was written with `printf`. The script counts none of this as a
       finding.
     - The script's result: `RESULT: FAIL (1 findings, 20 to review)`.
     - The one finding: call 48 uses the shell's own arithmetic, `$(( ))`, twice. Both are counters in a loop
       over the `expected.txt` of eight case folders: one counts the expected lines, the other those with no
       equal line in `oracle-output.txt`. The call printed the counts and wrote no file. The script counts any
       shell arithmetic as a computation made outside the program and ends with FAIL for it.
     - The 20 items the script left for reading are pieces of shell text it could not sort: the closing brace of
       nine grouped commands whose output went into a case file (calls 44 and 45), a command substitution in each
       of five calls (46, 47, 48, 60 and 62), four words of `case` statements (calls 48 and 62) and two pieces of
       a quoted pattern cut at a bar (calls 47 and 48). Read against the recorded commands, none of them names a
       path outside the folder or runs a program other than those listed above.
  4. **The searches on `oracle.py` and `oracle-output.txt`: passed.** They were run in the oracle folder with the
     patterns of the build spec, kept outside this repo.
     - On `oracle.py`: the import search printed nothing, and the file has two import lines; the two searches
       for barred number forms printed nothing; `grep -c 'open('` printed 1; `wc -l` printed 334; and
       `awk 'length > 100'` printed nothing.
     - On both files: the dash search, the two company-name searches, the three wording searches and the two
       publish wording searches printed nothing. The search for a byte that is neither printable ASCII nor a tab
       printed 0 for each file.
- What was done: nothing was copied back, as O4 set out for a run that fails a check made before copy-back. This
  repo has no `cases/` folder, and `git ls-files cases` prints nothing. The oracle folder is as the run left it.
  The copy made for the rerun is kept beside it, and `diff -r` of the two folders prints nothing.
- The build waits at this point for the person who commissioned this repo. No rerun is made, no other model is
  used and the method is not changed without him. What is done with the files of this run is for him to settle.
  Until then no module that uses the cases starts, no case file is written by an agent that builds the code, and
  no check is weakened or skipped to go on.
- Python commands of this step: `python -I oracle.py`, once, in the copy, for check 1; and `python -I --version`,
  which printed `Python 3.12.10`. `command -v python` printed the path recorded in O5.
- The company-name, publish wording, dash and non-ASCII searches of the build spec were typed on the command line
  in Git Bash and run on this file with this entry in it, and on the message of the commit that adds this entry.
  They printed nothing.

### O7. The program-based run was accepted with one check not passed (2026-11-30)

- One check made before copy-back did not pass for this run (the entry above): the check of the recorded commands of
  the agent that wrote the cases. What the record shows: 63 tool calls were read. No file outside the agent's folder
  was read or written; one command sent its error text to the shell's null device. Python was run three times, each
  time as `python -I oracle.py`. No other interpreter, no network program and no git command was run.
- Against its brief, which allowed only that Python command and its file tools, the agent also ran shell text
  commands in its folder to list, read, search, write and compare its files, and one of those commands used shell
  arithmetic as two line counters.
- What is known about why: the session the agent ran in carried a general instruction to do file work through shell
  commands. The agent's own report says it followed that instruction and names most of the commands; the entry above
  lists them all. That instruction does not account for the shell arithmetic. The report gives no reason for it and
  says the counters counted lines and computed no figure.
- The person who commissioned this repo was told on 2026-11-29 what this check found and accepted the run. The check
  stays recorded as not passed.
- What the acceptance rests on: the program, run again in a copy of the folder, gave the same output byte for byte,
  and every expected line of the eight cases the program backs, and each of the two figures of
  `cases/II.D/trace.txt` that the regulation does not print, is matched against the program's output before the
  cases are committed. The import entry gives the result of both matches.
- The three comparisons made on 2026-11-30 in Git Bash before anything was copied, with no Java or Python run, found
  no change since O6: `sha256sum` of `oracle.py` and of `oracle-output.txt` in the oracle folder prints the two values
  listed in O6; the name, size (`wc -c`) and SHA-256 of each of the 29 files that `find` lists there equal the listing
  in O6 line for line, and `diff` of the two listings prints nothing; and `cmp` of `oracle-output.txt` against the one
  in `/c/scratch/bond-auction-recompute-oracle-check` prints nothing.

### O8. The cases of the program-based run were copied in (2026-11-30)

- This is the third run of the oracle step and the first on the program-based method of O4. The first two runs
  returned no files (O2, O3). The third run was accepted with one check made before copy-back recorded as not
  passed (O7). This entry records the copy-back and the checks made before the commit that adds the cases. It was
  written with Claude Opus 5.5, with no Java and no Python run.
- Listing before the run: the five files of O5, from `ls -A1`, `wc -c` and `sha256sum` in the folder:

  ```
  ASSUMPTIONS.md                                              8435  f1208066cfffa58fe720376ff33c6f6f23756317c9756d43f85c73efe5d00dbc
  BRIEF.md                                                   36501  210f8c25f591204e15f615f6823018a7d8bccfcba120a86fd86a3d07d9587f0f
  FORMAT.md                                                  12864  74569d08207cd4396125d5b80f65625a80703d218b77e21bf96e015aad42ae83
  MODEL.md                                                    7896  b6c3c74f2a5b6e0ae70b9c4a9b68d5cbcac6d09e9789804fd672d571dc173936
  ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt  173587  4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae
  ```

- Listing after the run, taken again on 2026-11-30 before anything was copied, with `find`, `wc -c` and
  `sha256sum` in `/c/scratch/bond-auction-recompute-oracle`, sorted by name, with the files under its `cases`
  folder listed by path:

  ```
  ASSUMPTIONS.md                                              8435  f1208066cfffa58fe720376ff33c6f6f23756317c9756d43f85c73efe5d00dbc
  BRIEF.md                                                   36501  210f8c25f591204e15f615f6823018a7d8bccfcba120a86fd86a3d07d9587f0f
  FORMAT.md                                                  12864  74569d08207cd4396125d5b80f65625a80703d218b77e21bf96e015aad42ae83
  MODEL.md                                                    7896  b6c3c74f2a5b6e0ae70b9c4a9b68d5cbcac6d09e9789804fd672d571dc173936
  cases/I.D-1/expected.txt                                     427  4ba33e1c3aa078c3f67a4c3151623b9d55c9ff9f7329cfc393b5be2f368c0fdf
  cases/I.D-1/inputs.txt                                       357  9a6966471db0630ce62646578b2f8fcb98c9f0b8d46d3550d212780ec603974f
  cases/I.D-2/expected.txt                                     648  244b75d6f850d6d2e5707cdf8b9f5dd11c8130d7712ac133d951785a9fc2f9f3
  cases/I.D-2/inputs.txt                                       425  be7ce5f13f5c8b39db9c18c154eec53fc15c9bbf38eebc98a5e78877512daf1a
  cases/II.A/expected.txt                                      224  c091dbdd8286902d003c7fb2bf21292b4d15fc1d4245f48b5c54e1b4dea3972f
  cases/II.A/inputs.txt                                        221  92e34023c1b797e28ecf619b86a26fad4cd767e8b1d12f409c642b48c995448d
  cases/II.B/expected.txt                                      300  df1997bb0e6f046156894e8603e8a816ae9166437dee1f03729e14e42b5712ce
  cases/II.B/inputs.txt                                        140  eec747c489ed561db7aa1d2af5c5ab38b8c13ec572766f4ee118bd399a3f7b70
  cases/II.C/expected.txt                                      411  87884b913cb8efb5a6e936f9ae2bea2d34f6724393b9105ae4f3b424907b1106
  cases/II.C/inputs.txt                                        140  1c625e52b0ed58abaebea16d65eb0edbb1cf2a1c24e38f6e198a3770fbc2c7cb
  cases/II.D/expected.txt                                      266  842fd67e40e3841204b44b899fb2be8652b06cdf575949365749155250731344
  cases/II.D/inputs.txt                                        115  56f40a86445237bed19be932bcbbb9c553d6114edccb9bd0d459d331263434dd
  cases/II.D/trace.txt                                        1123  1b4ea05358edee9327ffb8a96dbb08b40e0618cba6a613d397d8d3dc20cf99bf
  cases/NOTES.md                                             15833  a07c85dff95320b55092323a9bef9836eaed53a864fdb870eff10607c9633a35
  cases/i-zero/expected.txt                                    330  738d483bed785cc4cba480a4d1aa869478d73314051bb3360b14f8153ed4bf4d
  cases/i-zero/inputs.txt                                      255  9a7c2035cb7723515b122ee6076e033e8edb29c82c452a9fc57deaf00c6039b6
  cases/month-end/expected.txt                                3107  c987498592ebfd647ea5ed3c5d80220ec63c3b15d34c95afbad4e6a98c193b12
  cases/month-end/inputs.txt                                   184  e354b6b01bdf7fd9f6c9be3ee93fe1ffa6909bc4c4d4ad191da40e006cf8777d
  cases/table1/expected.txt                                   2480  182fc806bd34184782c679251260e02e8e9f476d2e5be30bb63c766c4c28a568
  cases/table1/inputs.txt                                      130  6402553889efbfb5029a1fc1db16cec0be38069b9791ee7258171e7f53b97d10
  cases/table2/expected.txt                                   1202  be9a5835e08b775d6551503c851b4922adac43c7e7f2f52bc90de6a333227cf5
  cases/table2/inputs.txt                                      128  b727c0372fe842f5cc3f6baff0e1ecb11be908cfc6acfa1203a5bff48174602c
  ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt  173587  4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae
  oracle-output.txt                                          14701  db786e79b73f1175c2acf09035e97f963b1ab7663091d7773f1f226ac41b366b
  oracle.py                                                  17783  1f090fad723bf3ec7e64dda97b3b5ae565372c9eeedd0d4b556085527f8d29c9
  ```

  `diff` of this listing against the one in O6 prints nothing. `find` there counts 29 files, 11 folders and no other
  entry.
- The four checks made before copy-back, with their results as O6 records them. O6 has the detail of each check.
  1. The rerun: passed.
  2. The files: passed.
  3. The separate agent's recorded tool calls: not passed. The run was accepted with this check recorded as not
     passed (O7).
  4. The searches on `oracle.py` and `oracle-output.txt`: passed.
- The SHA-256 of the program and of its output, taken with `sha256sum` in the oracle folder at those checks on
  2026-11-29 (O6), with one check not passed, and found unchanged before copy-back (O7, and again in the listing
  above):

  ```
  1f090fad723bf3ec7e64dda97b3b5ae565372c9eeedd0d4b556085527f8d29c9  oracle.py
  db786e79b73f1175c2acf09035e97f963b1ab7663091d7773f1f226ac41b366b  oracle-output.txt
  ```

  `wc -l` prints 334 for `oracle.py`. The program was written by Claude Fable 5.2, the model of the run of 2026-11-29
  whose other steps made the commits `d6c52da`, `245d1fd` and `cc895a9`, each of which carries that model's co-author
  line. The program file itself is kept outside this repo until the price and accrued-interest code is committed
  with its golden tests passing, and is committed then.
- Copy-back commands, run in Git Bash from this repo's root, where no `cases` folder existed before. The `cp -r`
  command is shown split at its arguments:

  ```
  mkdir -p cases/oracle
  cp -r /c/scratch/bond-auction-recompute-oracle/cases/table1 \
        /c/scratch/bond-auction-recompute-oracle/cases/table2 \
        /c/scratch/bond-auction-recompute-oracle/cases/I.D-1 \
        /c/scratch/bond-auction-recompute-oracle/cases/I.D-2 \
        /c/scratch/bond-auction-recompute-oracle/cases/II.A \
        /c/scratch/bond-auction-recompute-oracle/cases/II.D \
        /c/scratch/bond-auction-recompute-oracle/cases/month-end \
        /c/scratch/bond-auction-recompute-oracle/cases/i-zero \
        /c/scratch/bond-auction-recompute-oracle/cases/II.B \
        /c/scratch/bond-auction-recompute-oracle/cases/II.C \
        cases/
  cp /c/scratch/bond-auction-recompute-oracle/cases/NOTES.md cases/NOTES.md
  cp /c/scratch/bond-auction-recompute-oracle/oracle-output.txt cases/oracle/oracle-output.txt
  ```

  Not copied: `oracle.py`, which is committed later as O4 says, `BRIEF.md`, the three model documents and the
  regulation text. `find cases` then lists 23 files (the 21 files of the ten case folders, `cases/NOTES.md` and
  `cases/oracle/oracle-output.txt`), 12 folders and nothing else.
- Checks made in Git Bash before the commit that adds the cases:
  1. The two match commands of acceptance criterion 35, run on the copied files from this repo's root, each printed
     nothing. The first matched each of the 140 expected lines of the eight cases the program backs (every case but
     `II.B` and `II.C`) to a `printed` or `computed` line of `cases/oracle/oracle-output.txt`. The second found the
     output's `II.D trace price_once` value, 99.730918, on the `price, rounded once` line of `cases/II.D/trace.txt`,
     and its `II.D trace ai_exact` value, 3.67403, on the `accrued interest per $1,000` line.
  2. Expected lines against output lines, case by case. The expected lines are the lines of `expected.txt` that are
     not blank and do not start with `#`. The output lines are the `printed` and `computed` lines for that case.

     ```
     case       expected  output  printed  computed
     table1           48      48       48         0
     table2           24      24       24         0
     I.D-1             4       4        3         1
     I.D-2             7       7        6         1
     II.A              8       8        8         0
     II.D             10      10       10         0
     month-end        30      30        0        30
     i-zero            9       9        0         9
     II.B              8       0        0         0
     II.C             10       0        0         0
     ```

     The two counts are equal for each of the eight cases the program backs, 140 in all. `II.B` and `II.C` are
     transcribed only, and the program writes no line for them, as O4 says.
  3. Every decimal in `cases/NOTES.md` has a source. One search took each of its 83 decimals (47 distinct) and looked
     for it as a fixed string in `cases/oracle/oracle-output.txt`, in the saved regulation text
     (`ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt`, SHA-256
     `4bd00613685ddaa56f325ced89332c66606daf7f00a1f7af7cb99c4ac70f4bae`, the copy listed above) and in the ten
     `inputs.txt` files. Each was found in at least one of them, and none was missing.
  4. The dash, company-name, wording and publish wording searches of acceptance criteria 22 to 25, with the patterns
     of the build spec, kept outside this repo, typed on the command line, printed nothing on the 23 copied files.
     The search for a byte that is neither printable ASCII nor a tab, and the search for a carriage return, each
     printed 0 for every one of the 23 files.
  5. After `git add cases`, `git ls-files --eol cases` shows `i/lf` and `w/lf` for all 23 files. `sha256sum` of each
     copied file, and of its staged copy read with `git show`, equals its line in O6, where
     `cases/oracle/oracle-output.txt` is set against the line `oracle-output.txt`: `diff` of each of the two lists
     against the O6 lines prints nothing. `git ls-files cases/oracle` prints `cases/oracle/oracle-output.txt` only.
  6. The verdicts in `cases/oracle/oracle-output.txt`: 105 check lines, of which 98 end `same` and 7 take the gap
     form and end `within`. None ends `over` or `differs`. The last list of `cases/NOTES.md`, the readings of the
     regulation that differ from the model documents, reads "none found".
- No line of a copied file was changed, and no word had to be replaced in `cases/NOTES.md`.
- Disagreement log: empty. No check line ends `over` or `differs`, and no golden test exists yet.
- No module that uses the cases exists yet: `git ls-files src/main/java/auctions/formula` prints nothing. So the
  commit that adds `cases/II.D/expected.txt` and `cases/oracle/oracle-output.txt` comes before the commits that will
  add `AccruedInterest` and `PriceFormula`.
- The commit: `test: worked examples and tables transcribed and computed by the oracle step`. It holds the ten case
  folders, `cases/NOTES.md`, `cases/oracle/oracle-output.txt` and this entry. Its hash is added below by the next
  commit, because a commit cannot hold its own hash.
- The company-name, publish wording, dash and non-ASCII searches of the build spec were also typed on the command
  line and run on this file with this entry in it, and on the message of the commit that adds this entry. They
  printed nothing.
- Commit hash: `94d6517`, `test: worked examples and tables transcribed and computed by the oracle step`, added by
  the commit after it. `git log --diff-filter=A` names `94d6517` as the commit that added `cases/II.D/expected.txt`
  and `cases/oracle/oracle-output.txt`. In that commit, `sha256sum` of each of the 23 files, read with `git show`,
  equals its line in O6, and `DECISIONS.md` holds both SHA-256 above.

### O9. The class comment of CouponScheduleTest (2026-11-30)

- Done: the class comment of `src/test/java/auctions/dates/CouponScheduleTest.java` now reads "Unit cases written
  from", the change O4 left for a later commit, made with Claude Opus 5.5 after `.\mvnw.cmd -B verify` ran green under
  the memory guard (46 tests, 0 failures, 0 errors, 0 skipped). B5 keeps its words.

### O10. The oracle step's program was committed after the price code (2026-11-30)

- Written with Claude Opus 5.5, at the size checkpoint (C1). The program was copied in and its SHA-256 and line count
  taken. Its text was not read, and it was not run.
- The commits that add the two classes exist. `git log --diff-filter=A` names `bac64d1`
  (`feat: accrued interest in both orders, checked against the golden cases`) as the commit that added
  `src/main/java/auctions/formula/AccruedInterest.java`, and `14d6c25`
  (`feat: price formula and its trace, checked against the golden cases`) as the commit that added
  `src/main/java/auctions/formula/PriceFormula.java`. Both come after `94d6517`, which added the cases.
- The golden tests, run first on JDK 26.0.2.1 with free memory read first and above the floor:
  `.\mvnw.cmd -B "-Dtest=*GoldenTest" test` printed BUILD SUCCESS, 142 tests, 0 failures, 0 errors, 0 skipped
  (`ScheduleGoldenTest` 78, `AccruedInterestGoldenTest` 36, `PriceGoldenTest` 28).
- The SHA-256 check, in Git Bash from this repo's root. `sha256sum /c/scratch/bond-auction-recompute-oracle/oracle.py`
  printed `1f090fad723bf3ec7e64dda97b3b5ae565372c9eeedd0d4b556085527f8d29c9`, equal to the value recorded in O8, taken
  at the checks before copy-back (O6). No change to the program has been logged since, so that value is the record.
- Then:

  ```
  cp /c/scratch/bond-auction-recompute-oracle/oracle.py cases/oracle/oracle.py
  git add cases/oracle/oracle.py
  ```

  After `git add`, `git ls-files --eol cases/oracle` shows `i/lf` and `w/lf` for `cases/oracle/oracle-output.txt` and
  `cases/oracle/oracle.py`. `sha256sum cases/oracle/oracle.py`, and `sha256sum` of its staged copy read with
  `git show`, each still print the recorded value. `wc -l` prints 334, as in O6.
- No search was run again on the program. It was searched at the checks before copy-back (O6, check 4, which passed),
  and the SHA-256 shows it is the same file.
- Which model wrote which code: the program was written by Claude Fable 5.2 (O8). The accrued-interest code
  (`bac64d1`, B7) and the price code (`14d6c25`, B8) were written with Claude Opus 5.5, and each of those commits
  carries that model's co-author line.
- The sessions that wrote the accrued-interest and price code were not given the program. Their briefs held no copy
  of it and told them not to open the oracle step's folder, the copy made for its checks or any copy of the program,
  and B7 and B8 record that they did not. That was an instruction to agents, not an enforced barrier. The files under
  `cases/` were their only view of the oracle step.
- After the commit, `git ls-files cases/oracle` prints exactly `cases/oracle/oracle-output.txt` and
  `cases/oracle/oracle.py`. Nothing in the build, the tests or the demo runs the program.
- The commit: `test: the oracle step's own program, added after the price code`.

## Review findings

### F1. The code, honesty and adversarial reviews, and what was done (2026-11-30)

- Written with Claude Opus 5.5, in a step that fixes the findings of the four reviews and wrote none of them. This step
  did not open the oracle step's scratch folder or the copy made for its checks, and read and changed nothing under
  `cases/`. JDK 26.0.2.1. Free memory was read before every Maven and demo run of this step and was above the floor
  each time.
- The code, honesty and adversarial reviews read the tree at `b3fcd76` and `d3ab218`. Their findings are recorded here
  for the first time, each with what was done. The findings of the security review are in S1, and what was done with
  each is in S2.
- Each behaviour fix has a test where a test can show it. Each such test was seen to fail for the right reason in a
  temporary run with the fix taken out of main code, which was then put back and compared with `cmp`: the headline
  with the old class filter, the term order not reversed, the published interest stand-in rounded to six places, the
  check in `withPublishedInterest` removed, the old term pattern, the file name not passed through `RowRules.shown`,
  and `DRILL_HEADROOM` set to 0.
- The code and test fixes are in commit `94bedb3`; the model documents and these entries are in the docs commit after
  it.
- After this step: `.\mvnw.cmd -B verify`: BUILD SUCCESS, 227 tests, 0 failures, 0 errors, 1 skipped (the drill).
  `.\demo.cmd counts`: 2453 Java lines in 45 files, stop line 2650. That is 63 counted lines more than after B11
  (2390), and 197 under the stop line.

#### Code review

1. Blocker. `Main` is still the skeleton: there is no `TracePrinter`, `SampleOutput`, `Numbers` or main-side case
   reader and no `check [csv]`, `example II.D` or `sample`; `counts` could exit 1, a code outside 0, 2 and 3; and
   `MainTest` compared the output with `Main.DEMO_LINE`, `Main.USAGE` and `Counts.block()`, the same constants and
   method the code prints, so a wrong text could not fail it.
   - Done in part. `Main.run` takes the repo root, `counts` exits 2 on a source tree it cannot read, and the class
     comment gives 0 and 2 only. `MainTest` has one case per command and exit code, each against text written out in
     the test: `demo` and no arguments (the skeleton line, exit 0), `counts` (seven lines, the stop-line line and the
     start and end of the first line, exit 0), `counts` on `target/main-tests/no-sources` (exit 2) and an unknown
     command (the usage line, exit 2).
   - Not done: the printers, the case reader and the commands `check [csv]`, `example II.D` and `sample`. They do not
     fit inside the stop line together with the rest of the work that is never cut (finding 2).
2. Blocker. Size: the work left on the stop-line and never-cut lists of the build spec, kept outside this repo, does
   not fit under the stop line.
   - Confirmed with this step's figures. 197 counted lines remain under the stop line (2650 less 2453). The work left,
     sized by its measured analogues in route-reconcile at `57cb35e` (an awk copy of the `LineCounter` rule run on
     `git show` output):
     - `TracePrinter`, `SampleOutput`, `Numbers` and the case reader: about 199, route-reconcile's `CaseRun`,
       `GridPrinter`, `Numbers`, `PlanPrinter` and `SampleOutput` (54, 56, 34, 38 and 17); the build spec's own figure
       is about 200;
     - `Main` with its five commands: about 20 more than its 40 now (route-reconcile's measures 60);
     - `MainTest` with a case for each command and exit code: at least 6 more than its 46 now (52);
     - `AsciiOutputTest`, `ReadmeBlocksTest` and `ReadmeFirstScreenTest`: 117 to copy (26, 24 and 67);
     - `TraceGoldenTest`, the four fixed cases of `TracePrinterTest` and the totals check of `WholeSliceTest`: at least
       about 40.
   - That is about 380 against 197, so about 185 short. Under the build limit of 2800 it would still be about 35
     short. The cut order has no item left that frees a line: items 1, 2, 3 and 5 are taken (C1, C2), and item 4 frees
     no counted line (C1). The printers, the commands, the two README tests and `docs/NUMBERS.md` are on the stop-line
     or never-cut lists.
   - So the build stops here, before the printer step, as section 17 of the build spec says, and this step reports
     that to the build's orchestrator. No agent of this build lowers the size slack. Code finding 1, and the parts of
     other findings that need the command line, wait on that.
   - This step's own share: 63 counted lines, of which 23 are the drill test (finding 4); the rest are the fixes and
     their tests below, less the lines the simplifications freed.
3. Major. No test pinned the 2,650 stop line: `DRILL_HEADROOM` set to 0 left every test green.
   - Fixed in `CountsTest` and `MainTest`. `CountsTest` asserts the four lines of the size limits written out in full
     ("Drill headroom: 200 lines held back for practice drills", "Size slack: 150 lines kept unused for later fixes",
     "Build limit: 2800 lines (cap less drill headroom)" and "Stop line: 2650 lines (build limit less size slack)"),
     and `MainTest` asserts the stop-line line of `counts`. With `DRILL_HEADROOM` set to 0, both failed.
   - Declined in `StructureTest`: the build spec has it pin the other three limits and the size slack but not the
     drill headroom, so that a drill can set the headroom to 0. A drill that does so now changes the lines of the two
     tests above as well, and `docs/NUMBERS.md` once it exists.
4. Major. The bisection drill test of the test plan was missing, so verify showed 0 skipped.
   - Fixed. `YieldFromPriceTest`, with `@Disabled("A practice exercise left unimplemented on purpose.")`, pins the
     record `2026-10-08 29-Year 10-Month 2026-10-15` (line 1693 of the data file) and its published high yield
     `5.6180`, and compares the drill's result with it at four places. Its solver throws until the drill is written.
     23 counted lines.
5. Minor. To round and then go on exactly, `PriceTrace.sixPlaces` and `HalfYearPart.ninePlaceDecimal` went through
   `BigDecimal` and `longValueExact()`, with a `long` limit, two unit constants and `Classifier.matches`, which caught
   any `ArithmeticException` as "does not match".
   - Fixed. `Fraction.roundedHalfUp(places)` returns the half-up value as a fraction, its unscaled `BigInteger` over
     10^places, from one private method that `roundHalfUp` uses too. `PriceTrace`, `HalfYearPart` and `HalfEvenOrders`
     use it. `SIX_PLACES`, `NINE_PLACES` and `Classifier.matches` are removed, and `Classifier` compares with
     `compareTo`. B9's reading 2, a figure too large for a `long`, no longer applies: no order goes through a `long`,
     so every order can be worked out for a record the reader made. The seeded runs of `FractionTest` also check
     `roundedHalfUp` against `BigDecimal`, at 0 to 12 places.
6. Minor. `Classifier` turned any `IllegalArgumentException` of the published-interest block into `NEITHER`.
   - Fixed. Only `AccruedInterest.exactPer1000` is inside the `try`. The daily decimal order works on the same period,
     which has then been split. No test: no other `IllegalArgumentException` can come from a record the reader made.
7. Minor. The reopening fallback of `Headline` accepted a record outside the model, which has no trace to print.
   - Fixed. `Headline.qualifies` needs a trace, which means the high yield and price are published and the record
     fits the model. `docs/ASSUMPTIONS.md` A11 says so (below). The headline of the data file is unchanged.
8. Minor. In `ContrastTest`, the equality of the records that are not `ONCE` with the records whose rounded-once
   price differs could not fail, as the classifier gives `ONCE` exactly where the two match. The tools of the golden
   tests echo input keys back.
   - Fixed. The set equality is gone. The test pins the count of each class among the records whose rounded-once
     price differs, `WORKED_ORDER` 174 and `PUBLISHED_INTEREST` 1, the totals of B9's first run, and the two
     rounded-once values it pinned before; its comment says these are the pins. `GoldenCases.assertLine` says in a
     comment that input keys are echoed so that the key sets match, and that only the computed keys can fail.
9. Minor. Two choices were untested: the published interest stand-in left exact, and the last tie-break of A11.
   - Fixed. `ClassifierTest` has a made-up record whose stand-in is 99.99999895 and whose price string is `99.999999`:
     it is `DIFFERS`, and with the stand-in rounded to six places it was `PUBLISHED_INTEREST`. Its headline test holds
     one record under two terms with the same auction and issue dates, and the headline is the term first in text
     order; with the term order not reversed it was the other.
10. Minor. `HalfEvenOrders` rounded half to even with `BigDecimal` arithmetic and read the nine-place value back
    through `parseDecimal`.
    - Fixed. `halfEven` returns a fraction: a tie whose half-up value ends in an odd digit goes one unit of the last
      place lower, to its lower neighbour, and the nine-place value stays a fraction. The contrast's pins are
      unchanged and pass.
11. Minor. Plainness: the class choices are chains of conditional expressions, and the reversed term order in
    `Headline` had no comment.
    - The comment is added: `max()` takes the last record in the order, so the term order is reversed to make that
      the term first in text order. The chains stay, for lines: one line for each class, in the order of the classes,
      with a comment in `priceClass`. Written as `if` statements they would cost about 12 counted lines more.
12. Minor. Misleading comments and names.
    - (a) The comment of `NoMonthEndSchedule` now says that where `CouponSchedule` refuses a date it cannot reach,
      this contrast returns the date 63 half-years back, and that every issue date of the data file is within reach.
      (b) The comments of `PriceTrace` say the value is exact and the last call only writes it out. (c)
      `CouponSchedule.couponBefore(int)` is renamed `couponDate(int halfYearsBack)`. (d) The components of
      `HalfYearPart` are renamed `halfYearStart`, `halfYearEnd`, `accruedFrom` and `accruedTo`. (e) The comment of
      `Auction` says the typed accessors cannot fail for a record the reader made. (f) The variable went with
      finding 8.
13. Minor. Dead and duplicate code.
    - (a) `Counts.block()` is removed; `CountsTest` calls `block(Path.of(""))`. (b) The `throws IOException` of
      `WholeSliceTest` and its import are removed. (c) `CouponSchedule.endOfMonth()` stays untested: it is in the
      public interface of the build spec, nothing in main code calls it yet, and a check against the last-day columns
      of Table 1 would cost about 3 counted lines that the stop line does not have. (d) `RefusalCaseTest` uses
      `refusalLine()`.
14. Minor. `FractionTest` read the numerator and denominator by parsing `toString()`.
    - Fixed. `Fraction` has package-private `numerator()` and `denominator()`, which `FractionTest` uses. The public
      interface is unchanged.

#### Honesty review

1. Major. O3 says that commits from 2026-11-29 on carry the co-author line of that day's model, which `git log` does
   not bear out for the commits of 2026-11-30, and O8 leaves out `77c11b5`.
   - Fixed by B12, a new dated entry that gives each date's co-author line as `git log` shows it. O3 and O8 stay as
     written. The README history, when it is written, is to say the same and nothing more.
2. Major. `README.md`, `docs/NUMBERS.md` and the two evidence files do not exist yet, so none of their figures or
   fixed words could be checked, and `docs/ASSUMPTIONS.md` and `docs/MODEL.md` section 9 point to `docs/NUMBERS.md`.
   - Not done in this step: those files come after the command line, which waits on the stop line (code finding 2).
     The honesty review is to be run again on them before acceptance, with their figures checked against the
     first-run totals of B9, which the review's own run on `d3ab218` matched, and their commit-order sentence against
     `git log`. The two pointers to `docs/NUMBERS.md` stay, as that file is on the stop-line list; if the build ends
     without it, they change.
3. Minor. `docs/FORMAT.md` section 4 named a `trace` command, which cut item 1 removed.
   - Fixed in this step's docs commit: `docs/FORMAT.md` section 4 now follows cut item 1, and says the trace layout is
     printed by `demo` and `sample`, and in its `example` form by `example II.D`.
4. Minor. One sentence of O3 records more than the fixed sentences of O4 and O7 allow, and its wording must not
   spread.
   - No change to O3, which is dated history. The entries and commit messages of this step repeat none of it.
5. Minor. B11 says each `auctions.csv` of the refusal folders is the header and one to three rows copied from the data
   file, with one thing changed.
   - B11 stays. Its description covers 24 of its 26 folders: `empty-file` is an empty file, and `header-renamed`
     changes line 1, the header. The folder `term-leading-zero`, added in this step, holds the header, line 2 of the
     data file, and the same line with `02-Year` in place of `2-Year`.

#### Adversarial review

1. Minor. A record whose published accrued interest is the lower neighbour of a tie could be the headline when it
   also matches the nine-place daily decimal order, as it is then `DAILY_DECIMAL_ONLY` and not `TIE_LOWER_NEIGHBOUR`.
   The review's input: line 1694 of the data file with a high yield of 5.0001 and a price of 101.544283 filled in.
   - Fixed. `Headline.qualifies` leaves out any record whose exact sum is a tie at five places and whose published
     figure is the lower neighbour, whatever its interest class (`Classifier.lowerNeighbourOfTie`, which the interest
     class uses too). The A11 bullet says this in the build spec's words again (below). The headline check of
     `WholeSliceTest` uses the same rule and checks that the headline meets it. `ClassifierTest` reads the review's
     record with line 1693: it is `WORKED_ORDER` and `DAILY_DECIMAL_ONLY`, and the headline is the record of
     2026-10-08; with the old filter it was `2026-10-21 19-Year 10-Month 2026-10-23`.
2. Minor. Before the boundary, a price string of more than three places is compared by value with a three-place
   figure, so it differs, while the class words speak of three places.
   - Fixed as asked, with A8 unchanged. `WholeSliceTest` checks that no price string before the boundary has more
     than three places, and `docs/MODEL.md` section 7 says that a longer one is compared by value and so differs. It
     holds on the data file.
3. Minor. `first_int_payment_date` was never compared with the coupon schedule, so a copy that broke the reading of
   A4 would pass unnoticed.
   - Fixed as asked. `WholeSliceTest` checks that every record's first interest payment date is a coupon date of its
     schedule (`halfYearsAfter` refuses any other date), and that for a record that is not a reopening it is the
     coupon date after the dated date. It holds for all 1693 records.
4. Minor. The term pattern took a leading zero, so `2-Year` and `02-Year` gave the same auction two keys.
   - Fixed. The pattern is `[1-9][0-9]?-Year( [1-9][0-9]?-Month)?`. The refusal folder `term-leading-zero` holds the
     review's two lines and is refused at line 3. `docs/FORMAT.md` section 1 records it as a clarification. No record
     of the data file is affected: every term there starts with a digit from 1 to 9 (`cut -d, -f2` of the file), and
     `WholeSliceTest` reads all 1693 records with the new pattern.
5. Minor. For a file in which no record qualifies, `Headline.pick` throws, so `check [csv]` would end on a stack
   trace.
   - Not done here: the `check` command is not built (code finding 2). For that step: print the class totals and
     leave out the result sentence, or refuse with one line and exit 2, with a `MainTest` case for a header-only file.
     `docs/FORMAT.md` asks for no data row, and the reader accepts a header-only file (`AuctionCsvReaderTest`).

#### Model documents changed in this step

- `docs/ASSUMPTIONS.md` A11, two clarifications. The bullet on the lower neighbour of a tie says again, in the build
  spec's words, that such a record is never the headline, whatever its interest class (adversarial finding 1). A new
  bullet says the headline record fits the model and so has a trace (code finding 7). A1, A2, A3 and A8 are unchanged.
- `docs/FORMAT.md` section 1: the term pattern, clarified (adversarial finding 4). Section 2: only the last name of
  the path is checked, and a file name in a refusal is shown in printable ASCII (S2). Section 4: the commands that
  print the trace layout (honesty finding 3).
- `docs/MODEL.md` section 7: a sentence on price strings longer than three places before the boundary (adversarial
  finding 2).

## Security review

### S1. Security review of the tree at b3fcd76 (2026-11-30)

- Written with Claude Opus 5.5, in a separate review step that wrote none of the code it reviews. This step changed
  no file but this one. It did not open the oracle step's scratch folder or the copy made for its checks. It read
  `cases/oracle/oracle.py` as text, from this repo, and did not run it.
- Scope, the security focus of the build spec, kept outside this repo: input size, row and field limits; symbolic
  links and non-regular files (`LinkOption.NOFOLLOW_LINKS`); bounded `pow` exponents and decimal lengths, so that a
  crafted file cannot make `BigInteger` values grow without limit; no recursion on input; no network; no secrets; no
  writes outside `target/`; no wall clock, default time zone or default locale in main code; and
  `cases/oracle/oracle.py`, read as text.
- How. Every class under `src/main`, `tools/JavaCheck.java`, `demo.cmd`, `demo.sh`, the tests that write files and
  `cases/oracle/oracle.py` were read. In a fresh clone in the scratch folder
  `C:\scratch\bond-auction-recompute-review-security`, on JDK 26.0.2.1, `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify`
  printed BUILD SUCCESS, 224 tests, 0 failures, 0 errors, 0 skipped. A probe program kept outside this repo was then
  run with `java -Xmx64m` against the clone's `target/classes`: it wrote crafted files into the scratch folder, read
  them with `AuctionCsvReader` and classified them with `Classifier`. The figures below are from those runs. Free
  memory was read before every Maven and Java run and was above the floor each time. The scratch folder was deleted
  afterwards.
- Findings: 1 major and 9 minor, each with its file, the issue and the fix wanted. None is fixed in this step.

#### Findings

1. Major. `src/main/java/auctions/Main.java` and the command line step, not committed yet.
   - Issue: this review covers commit `b3fcd76`, where `Main` is still the skeleton, with `demo` and `counts` only.
     The commands `check [csv]` and `example II.D`, the main-side reader of `cases/II.D/inputs.txt`, `TracePrinter`,
     `SampleOutput` and `Numbers` are not built (B10). `check [csv]` is the one place where a path typed on the
     command line reaches `AuctionCsvReader`, and `example <id>` is the one place where main code reads a case file,
     so neither has been reviewed. Criterion 30 checks only that the first commit holding this heading comes before
     acceptance, so it would pass with that code unreviewed.
   - Fix wanted: once the command line step is committed, rerun this review on `Main` and on every new or changed
     class under `src/main` (and on the demo scripts, if they change), add the result to this section and commit it
     before acceptance starts. For that step: `example` maps the one allowed id, `II.D`, to the fixed path
     `cases/II.D/inputs.txt` and refuses any other argument with exit 2 before any file is opened, so no path is built
     from the argument and `example oracle`, `example ../data` or an absolute path cannot reach another file; the case
     file is read under the reader's whole-file rules (a regular file, opened with `LinkOption.NOFOLLOW_LINKS`, its
     size checked before it is read, UTF-8 stated); and `check [csv]` turns every `InputException` into its one
     `refusalLine()` and exit 2, with no stack trace.
2. Minor. `src/main/java/auctions/data/AuctionCsvReader.java`, line 32.
   - Issue: the file name in a refusal line is printed as it is. Every quoted field value goes through
     `RowRules.shown`, which shows any character outside printable ASCII as `?`, but the name does not. The probe read
     a file whose name held two non-ASCII letters and whose line 1 was not the header: `refusalLine()` held both
     letters, so `check` would print them to the console, against the ASCII rule for console output. On Linux a file
     name may hold a line feed or an escape character, which would split the one-line refusal or reach the terminal
     as a control sequence.
   - Fix wanted: pass the name through the same rule (`RowRules.shown`, made visible to the reader). About one
     counted line.
3. Minor. `src/main/java/auctions/data/AuctionCsvReader.java`, lines 73 to 96.
   - Issue: the link and regular-file checks look at the last name of the path only, and run before the file is
     opened. A file reached through a linked folder is read: the probe made a junction to a folder holding a good
     file, and the path through the junction was accepted (1 record). A hard link is a regular file and is accepted
     (1 record). A link put in place of the file after the checks is still refused, because the open uses
     `LinkOption.NOFOLLOW_LINKS`, and a file that grows after the size check is refused by the bounded read. A FIFO
     put in place of the file between the checks and the open would be opened, and on Linux that waits for a writer.
     Each of these needs someone who can change the folder while the command runs. `docs/FORMAT.md` names the file
     itself, and the code keeps that rule.
   - Fix wanted: no code change. The limit is recorded here; at the fixer's choice, one sentence in `docs/FORMAT.md`
     section 2 says that only the last name of the path is checked and that folders on the path are followed.
     Comparing `toRealPath()` with the absolute, normalised path would refuse linked folders, but it costs lines
     under the stop line and is not wanted.
4. Minor. `src/test/java/auctions/data/AuctionCsvReaderTest.java`, lines 119 to 133.
   - Issue: on this PC no symbolic link can be made by these runs: the probe's `Files.createSymbolicLink` failed with
     `AccessDeniedException`, for a file and for a folder. So this test's link case takes its folder check here, and
     the link refusal (`Files.isSymbolicLink`) is not run by a build on this PC. B6 says the link case itself ran;
     that was on the machine the build used on 2026-11-26. Criterion 13 allows the fallback, and the test never
     skips.
   - Fix wanted: no code change, and no change to system settings to allow links. The acceptance checker reads
     criterion 13 with this record.
5. Minor. `src/main/java/auctions/data/RowRules.java`, line 37.
   - Issue: a data line is split at its commas before anything bounds its length. The probe's file of 2,097,152
     bytes, whose one data line was 2,096,860 commas, was refused as "19 fields expected, found 2096861" after 38 ms,
     with a peak heap of 54 MB under `-Xmx64m`. The 2 MB limit bounds it, so nothing grows without limit, but one
     line costs about the heap a whole test is meant to stay within.
   - Fix wanted (optional): count the commas before splitting, and refuse the line with the same message when there
     are not 18. About one counted line.
6. Minor. `src/main/java/auctions/formula/PriceTrace.java`, line 50.
   - Issue: `withPublishedInterest(BigDecimal)` calls `toPlainString()` before `Fraction.parseDecimal` applies its
     20-character limit. Given `new BigDecimal("1E+50000000")`, the probe got `OutOfMemoryError` under `-Xmx64m`
     after 39 ms, and `Classifier` catches only `ArithmeticException` around that call. The reader cannot make such a
     figure, since its `BigDecimal` values come from strings of at most 20 characters with 0 to 12 places, so this is
     reachable only through the public method.
   - Fix wanted: before `toPlainString()`, refuse a figure whose scale is outside 0 to 12 or whose precision is above
     20 with an `ArithmeticException`, so that `Classifier` treats it as an order that cannot be worked out. About
     one counted line.
7. Minor. `src/main/java/auctions/report/LineCounter.java`, line 132.
   - Issue: `Files.isRegularFile(p)` follows links, so `counts` would read a linked file named `*.java` under `src/`
     or `tools/`, wherever its target is, and count it as one of this repo's files. `Files.walk` itself does not
     follow linked folders.
   - Fix wanted: `Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)`, with one import line more.
8. Minor. `src/test/java/auctions/GoldenCasesTest.java`, line 18, and
   `src/test/java/auctions/report/LineCounterTest.java`, lines 48, 63 and 75.
   - Issue: these tests use JUnit's `@TempDir`, which makes its folders in the system temporary folder
     (`java.io.tmpdir`), outside `target/`; JUnit deletes them after each test. Every other test that writes does so
     under `target/`, and main code writes nothing.
   - Fix wanted: make these folders under `target/`, cleared at the start of each test, as `AuctionCsvReaderTest` and
     `ClassifierTest` write under `target/`; or record that folders made and deleted by JUnit are the one exception.
     The fixer chooses; the second costs no line.
9. Minor. `src/test/java/auctions/DeterminismRulesTest.java`, lines 24 to 31.
   - Issue: the banned list has no entry for `GregorianCalendar`, whose constructor with no arguments reads the
     clock, the default time zone and the default locale, or for `ofLocalized`, as in
     `DateTimeFormatter.ofLocalizedDate`, which formats in the default locale. `.format(` is caught only on streams
     named `out` or `err`, so a `PrintStream` under another name would pass. Main code uses none of these today (a
     search of `src/main`).
   - Fix wanted: add `GregorianCalendar` and `ofLocalized` to the list, each with a made-up line in the self-test,
     and keep any `PrintStream` in the printers to come named `out` or `err`. About two counted lines.
10. Minor. `DECISIONS.md`, entry O5, line 929.
    - Issue: the interpreter path recorded there names the local account folder of this PC. It is not a secret. A
      search of every tracked file for key, token, password, private-key and e-mail shapes found none; its only hits
      are the Maven Wrapper's `MVNW_USERNAME` and `MVNW_PASSWORD` variable names and the workflow file's
      `persist-credentials: false`.
    - Fix wanted: none here, because earlier entries are not rewritten. Noted for whoever publishes this repo.

#### Checked, with no finding

- Size and limits. The size is read with `Files.size` before any byte is read, and the read stops one byte past
  2,097,152. Line 5002 is refused before it is parsed. 19 fields, at most 32 characters a field, and decimals of at
  most 20 characters and 12 places; each field's length is checked before any pattern runs on it. A 2 MB file of one
  long field was refused in 12 ms with a peak heap of 12 MB.
- Non-regular files. A folder is refused as not a regular file. On this PC the device names `NUL` and `CON`, the path
  `\\.\NUL` and the path of a named pipe with a listening server were each refused at line 0 as "no such file", with
  nothing read and no wait.
- `BigInteger` growth. `Fraction.pow` takes exponents 0 to 200, `roundHalfUp` and `isTieAt` 0 to 200 places, and
  `parseDecimal` at most 20 characters; the reader allows 12 places. n is at most 62 by the 31-year rule, and the
  schedule searches at most 63 half-years, so an accrual period has at most 64 parts. Each record takes a fixed number
  of operations. The probe's 5,000 crafted rows, with coupons and yields of 20 characters and 12 places and maturities
  31 years after issue, were read and classified in 5,415 ms; the longest fraction, written out, was 2,529
  characters; the peak heap was 55 MB under `-Xmx64m`. 5,000 rows with accrual periods of 63 half-years, or with dated
  dates in year 0000, took 511 ms and 40 MB.
- No exception escapes on an accepted file. 120 files of 500 random rows that keep the format rules, from 3 seeds,
  were read and classified: 58,500 records, with nothing thrown. `Headline.pick`, called on each list, raised nothing
  but its refusal of a list with no qualifying record (B9). 3 generated files were refused for a date before year 0.
- No recursion on input. No method in `src/main` calls itself. Patterns run only on fields of at most 32 characters,
  the line is split on a single character, which runs no pattern, and the keys are held in a `TreeMap`.
- No network. No `java.net`, socket, URL or process call in `src/main`, `tools/JavaCheck.java` or the demo scripts,
  and `DeterminismRulesTest` bans them in main code. The Maven Wrapper downloads Maven 3.9.16 from Maven Central with
  `distributionSha256Sum` set. The workflow file is not run.
- No wall clock, default time zone or default locale in main code. None was found. `String.format` is used only with
  `Locale.ROOT`, and dates are read with `LocalDate.parse`, whose ISO form is fixed digits and hyphens.
  `DeterminismRulesTest` passed in the run above.
- Writes. Main code writes no file. `demo.cmd` writes only `target\demo-classes`, `target\demo-sources` and
  `target\demo-sources-next`, and `demo.sh` only `target/demo-classes` and `target/demo-compiling`. Maven's own
  downloads go to its local repository, outside this repo.
- `cases/oracle/oracle.py`, read as text and not run. Its only imports are `fractions` and `datetime`. It has one
  `open(` call, which writes `oracle-output.txt` in the folder it is run from (mode `w`, so a second run replaces
  it). It reads no file and uses no network, `os`, `subprocess`, `eval` or `exec`. Its loops run on its own
  constants only.

### S2. What was done with the findings of S1 (2026-11-30)

- Written with Claude Opus 5.5, in the step that fixes the review findings (F1). Each item has the number of its
  finding in S1.

1. Major, the command line not yet reviewed: not done in this step. The command line is not built (F1, code finding
   2), so there is nothing new to review. The review is still to be run again on `Main` and on every new or changed
   class under `src/main` once the command line is committed, and before acceptance. The points S1 gives for that
   step stand, and so does keeping every `PrintStream` of the printers named `out` or `err` (finding 9).
2. Minor, the file name in a refusal: fixed. `AuctionCsvReader` passes the name through `RowRules.shown`, now visible
   in its package, with no counted line more. `AuctionCsvReaderTest` refuses a missing file whose name holds a
   non-ASCII letter with `n?te.csv line 0: no such file`; with the name not passed through `shown`, the test failed
   and the refusal held the letter itself. `docs/FORMAT.md` section 2 says so.
3. Minor, the checks look at the last name of the path only: no code change. `docs/FORMAT.md` section 2 says that
   only the last name of the path is checked and that folders on the path are followed, linked folders included.
4. Minor, no symbolic link can be made on this PC: no change, as the finding says. Criterion 13 is read with S1,
   finding 4.
5. Minor, a line split before its length is bounded: fixed. `RowRules` counts the commas first and refuses a line
   without exactly 18 with the same message as before; the line is split only after that. One counted line more. No
   test can show the heap within the test rules; the folders `eighteen-fields` and `twenty-fields` give the same
   refusal lines as before.
6. Minor, `withPublishedInterest` writing out any `BigDecimal`: fixed. It throws `ArithmeticException` for a figure
   with a scale outside 0 to 12 or more than 20 digits, before `toPlainString()`. `Classifier` no longer catches
   `ArithmeticException` (F1, code finding 5), so such a figure, which the reader cannot make, ends the run with that
   exception. `ClassifierTest` checks the exception for `1E+50000000`. Without the check, under `-Xmx512m`, the figure
   was written out in full and `parseDecimal` refused it with an `IllegalArgumentException`, and the test failed.
7. Minor, `LineCounter` following a linked file: fixed with `LinkOption.NOFOLLOW_LINKS`, one import line more. No
   test, as no link can be made on this PC (finding 4).
8. Minor, `@TempDir` outside `target/`: recorded as the one exception. The folders that JUnit makes in the system
   temporary folder for `GoldenCasesTest` and `LineCounterTest`, and deletes after each test, are the only test
   writes outside `target/`. No change and no line.
9. Minor, the determinism scan: fixed. `GregorianCalendar` and `ofLocalized` are on the banned list, each with a
   made-up line in the self-test (`new GregorianCalendar()` and `ofLocalizedDate(style)`). Three counted lines more.
   Main code holds neither.
10. Minor, the local account folder in O5: no change, as the finding says.

### S3. Security review of the main code changed after S1, at fffd602 (2026-11-30)

- Written with Claude Opus 5.5, in a separate review step that wrote none of the code it reviews. This step changed
  no file but this one. It did not open the oracle step's scratch folder or the copy made for its checks. Nothing
  under `cases/` changed after S1.
- Scope: the files under `src/main` changed since `d3ab218`, the commit that added S1, in `94bedb3` (the review fixes
  of F1 and S2) and `2916f4a` (the fix round after the final review, FR1): `Main`, `Classifier`, `Headline`,
  `Auction`, `AuctionCsvReader`, `RowRules`, `CouponSchedule`, `Fraction`, `HalfYearPart`, `PriceTrace`, `Counts`
  and `LineCounter`, and the new `Numbers` and `SampleOutput`. Nothing under `tools/`, the demo scripts, `pom.xml`,
  the Maven Wrapper or the workflow file changed in that range. The focus is the one S1 names. The draft of the
  output layer kept outside this repo (FR1) was not read.
- How. In a fresh clone of `fffd602` in the scratch folder `C:\scratch\bond-auction-recompute-review-security2`, on
  JDK 26.0.2.1, `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify` printed BUILD SUCCESS, 230 tests, 0 failures, 0 errors,
  1 skipped. A probe program kept outside this repo, compiled against the clone's `target/classes`, called
  `Main.run` with crafted arguments and with files it wrote into the scratch folder; the `check` command was also run
  as its own JVM. The figures below are from those runs. Free memory was read before every Maven, javac and java run
  and was above the floor each time. The scratch folder was deleted afterwards.
- Findings: 0 major and 4 minor, each with its file, the issue and the fix wanted. None is fixed in this step.

#### Findings

1. Minor. `src/main/java/auctions/Main.java`, line 66, with `src/main/java/auctions/report/LineCounter.java`, line 60.
   - Issue: when there is no source tree to count, `counts` prints the exception message with only its backslashes
     changed. `LineCounter` builds that message from the absolute paths of `src` and `tools`, so the line holds the
     whole path of the folder the command ran on, and no printable-ASCII rule is used on it. The probe ran
     `counts` on an empty folder whose name held a non-ASCII letter: exit 2, and the line held that letter. A fresh
     clone of this repo under such a folder failed `MainTest`, 1 of its 5 tests
     (`countsOnAFolderWithNoSourceTreeAndAnUnknownCommandExitTwo`, at its ASCII check), so the build cannot pass
     there. On Linux a folder name may hold a line feed or an escape character, which would split the line or reach
     the terminal as a control sequence: the case S1 finding 2 closed for file names.
   - Fix wanted: print a fixed line with no path, such as "counts: no Java source tree to count here (run it from
     the repo root)", with exit 2, as the `InvalidPathException` branch does, and have `MainTest` assert that whole
     line. No counted line more.
2. Minor. `src/main/java/auctions/Main.java`, line 48.
   - Issue: `check` opens the path as typed. On Windows a network path such as `\\host\share\auctions.csv` makes the
     operating system contact that host over its file-sharing protocol at the first file call
     (`Files.isSymbolicLink`), before any rule of the reader applies, and Windows may offer the user's sign-in to
     that host. So the one input that comes from the command line can make a run reach the network, though the code
     opens no connection of its own. Read from the code, not run: this step made no network call.
   - Fix wanted: no code change under the stop line. One sentence in `docs/FORMAT.md` section 2 and in the README's
     line for `check`: a path given to `check` is opened as given, so a network path is read over the network. If
     lines allow later: refuse a path whose root starts with two separators, with a fixed line and exit 2, before any
     file call.
3. Minor. `src/main/java/auctions/data/AuctionCsvReader.java`, line 33.
   - Issue: a path with no last name gives the name `null` in the refusal line. In the probe, `check C:\` printed
     `null line 0: not a regular file` and `check \\.\NUL` printed `null line 0: no such file`, and `check ""`
     printed a refusal line that starts with a space. Each is still one line of printable ASCII with exit 2, so this
     is a matter of wording, not of exposure.
   - Fix wanted (optional): where `getFileName()` is null or empty, show the whole path through `RowRules.shown`.
4. Minor, open from S1 finding 1. `src/main/java/auctions/Main.java` and the parts of the command line not built.
   - Issue: S1 finding 1 is met for `check [csv]` (below). `example II.D`, `sample`, `TracePrinter` and the
     main-side reader of the case files are still not built (FR1), so they have not been reviewed. `Headline` is not
     called from main code yet, and `Headline.pick` throws `IllegalArgumentException` when no record qualifies, which
     no command catches.
   - Fix wanted: once any of them is committed, rerun this review on the new and changed classes before acceptance is
     run again. The points of S1 finding 1 for `example` stand, and a command that calls `Headline.pick` turns its
     refusal into one line and exit 2.

#### Checked, with no finding

- `check [csv]`, the one place where a typed path reaches the reader. An `InputException` gives its one refusal line
  and exit 2; an `InvalidPathException` gives the fixed line "check: the file name is not a valid path here" and
  exit 2, with the name not echoed. In the probe: a missing file whose name held a non-ASCII letter gave
  `n?te.csv line 0: no such file`; a folder, `NUL`, `CON` and `\\.\NUL` were refused at line 0 before any byte was
  read; a name holding a NUL character, and the data file's name with an alternate data stream suffix, gave the fixed
  line; a file one byte over 2,097,152 bytes was refused by its size. Run as its own JVM, `check` with an invalid
  name, a refused file and a good file exited 2, 2 and 0, with nothing on the error stream. No other argument builds
  a path, and an unknown command or an extra argument prints the usage line with exit 2.
- No exception escapes on an accepted file. Three seeds, 40 files of 500 random rows each that keep the format rules
  (four-digit years from 0000 on, maturities from 6 months to 31 years after issue, month-end maturities, dated dates
  at prev, on the issue date, up to 400 days back or as far back as year 0000, decimals of up to 20 characters and 12
  places, and prices set to an order's value for some records): 120 files and 60,000 records, each file through
  `Main.run` with `check`. Every run exited 0 and printed printable ASCII only, and nothing was thrown.
  `Headline.pick`, called on each list, raised nothing. The classes reached were the price classes `ONCE`,
  `WORKED_ORDER`, `DIFFERS`, `THREE_PLACE_DIFFERS`, `NOT_PUBLISHED` and `OUTSIDE_MODEL`, and the interest classes
  `BOTH_ORDERS`, `EXACT_ONLY`, `NEITHER`, `NOT_PUBLISHED_BUT_ACCRUED` and `NOT_PUBLISHED_NONE_ACCRUED`.
  `Classifier` now catches only the schedule's refusal of a dated date it cannot reach, around
  `AccruedInterest.exactPer1000`; the daily decimal order then works on the same period, already split.
- `BigInteger` growth. `Fraction.roundedHalfUp` goes through the same private method as `roundHalfUp`, which keeps
  the limit of 0 to 200 places, and `pow` keeps its exponents of 0 to 200. `PriceTrace` and `HalfYearPart` no longer
  read a value back through a `long`, so every order is worked out exactly for every record the reader makes. A file
  of 5,000 crafted rows (915,291 bytes), each with a coupon, a high yield and accrued interest of 20 characters and
  12 places, a maturity 31 years after issue and the dated date at prev, so that every row has a trace over the
  longest schedule: `check` run with `java -Xmx64m` exited 0 in 9,089 ms, with nothing on the error stream.
  `withPublishedInterest` refuses a figure of more than 12 places or 20 digits before writing it out (S2, finding 6);
  the reader cannot make such a figure.
- Row and field limits. A file of 2,097,152 bytes whose data line is all commas: `check` run with `java -Xmx64m`
  refused it as "19 fields expected, found 2096861", exit 2 in 1,012 ms, with nothing on the error stream; the commas
  are counted before the line is split (S2, finding 5). A file whose data line holds 18 commas and a first field of
  about 2 MB was refused as "security_type is longer than 32 characters": the message does not quote the field, so
  the refusal line stays short.
- Links and non-regular files. The reader's rules are unchanged. A good file reached through a junction was accepted,
  and so was a hard link to it, as `docs/FORMAT.md` section 2 and S1 finding 3 say. A symbolic link still cannot be
  made on this PC (`AccessDeniedException`), so the link refusal, and `LinkOption.NOFOLLOW_LINKS` in `LineCounter`
  (S2, finding 7), were read and not run.
- No recursion on input. No method of the changed or new classes calls itself; `SampleOutput.result()` calls its
  overload that takes a list.
- No network. No `java.net`, socket, URL, process or environment call in `src/main`, and `tools/JavaCheck.java` reads
  only `Runtime.version()`. The one property read is `auctions.root`, in `SampleOutput.ROOT`.
- Writes. No call in `src/main` writes a file. Every file of the clone outside the probe's folder, 321 files with
  `target/` among them, had the same size and time stamp after all the `check`, `demo` and `counts` runs as before
  them. The new test writes are under `target/main-tests`. S2 finding 8 is unchanged.
- No wall clock, default time zone or default locale. `String.format` is called only with `Locale.ROOT`, in `Counts`
  and `Numbers`; dates are printed in their ISO form; the keys in `Numbers.page` are sorted in string order. The one
  `PrintStream` that main code prints to is named `out`. `DeterminismRulesTest` passed in the verify run above.
- Console output. `demo`, `check` and `counts` print fixed words, class names and their words, counts, dates and keys
  made of checked fields; a refusal line passes its file name and any quoted value through the printable-ASCII rule;
  the `counts` block names files relative to the repo root. Finding 1 is the one exception found.
- Secrets. A search of the lines added since `d3ab218` for key, token, password, private-key and e-mail shapes, and
  for the local account folder, found nothing.

### S4. Security review of the output layer, at fee6260 (2026-11-30)

- Written with Claude Opus 5.5, in a separate review step that wrote none of the code it reviews. This step changed
  no file but this one. It did not open the oracle step's scratch folder or the copy made for its checks. Nothing
  under `cases/`, `data/` or `tools/`, and neither the demo scripts, `pom.xml`, the Maven Wrapper nor the workflow
  file, changed after `7f3c5ed`, so S1's reading of `cases/oracle/oracle.py` stands and the file was not read again.
- Scope: the changes since `7f3c5ed`, the commit that recorded the final review: `Main` (the `example II.D` and
  `sample` commands, and the trace in `demo`), the new `TracePrinter`, `AuctionCsvReader.text`,
  `SampleOutput.block`, the cap in `LineCounter`, the tests added or changed with them, and the text of the model
  documents and the README on the commands; and what the new code calls: `Headline`, `Classifier`, `PriceFormula`,
  `PriceTrace`, `AccruedInterest`, `CouponSchedule`, `Fraction` and `RowRules`. The focus is the one S1 names. This
  is the review that S3 finding 4, FR1 item 8 and L1 ask for.
- How. In a fresh clone of `fee6260` in the scratch folder `C:\scratch\bond-auction-recompute-review-security`, on
  JDK 26.0.2.1, `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify` printed BUILD SUCCESS, 236 tests, 0 failures, 0 errors,
  1 skipped. A probe program kept outside this repo, run with `java -Xmx64m` against the clone's `target/classes`,
  wrote crafted data and case files into folders of its own under the scratch folder and called `Main.run` with each
  folder as the repo root. `demo`, `sample`, `example II.D` and `counts` were also run as their own JVM, with
  `-Dauctions.root` naming those folders. The figures below are from those runs. Free memory was read before every
  Maven and java run and was above the floor each time. The scratch folder was deleted afterwards.
- Findings: 0 major and 4 minor, each with its file, the issue and the fix wanted. None is fixed in this step.

#### Findings

1. Minor. `src/main/java/auctions/Main.java`, lines 44 to 50, with `src/main/java/auctions/check/Headline.java`,
   line 32.
   - Issue: `demo` and `sample` now call `Headline.pick`, which throws `IllegalArgumentException` when no record
     qualifies, and `Main` catches only `InputException`, `InvalidPathException` and `UncheckedIOException`. S3
     finding 4 asked that a command that calls `Headline.pick` turn its refusal into one line and exit 2. With a root
     whose data file holds only the header, `demo` and `sample`, each run as its own JVM, printed nothing on the
     output stream and a stack trace on the error stream, and exited 1; `check` on the same file exited 0. The
     README gives the exit codes 0, 2 and 3 only. The committed data file has a record that qualifies, so this is
     reached only with another data file at the root: the folder named in `auctions.root`, or the folder the class
     is run from.
   - Fix wanted: catch the refusal in `Main` and print one fixed line, such as "demo: no record in this file
     qualifies for the headline", with exit 2, and add that case to `MainTest`. The catch of finding 2 can cover it.
     About two counted lines.
2. Minor. `src/main/java/auctions/report/TracePrinter.java`, lines 61 to 76, with `Main.java`, lines 58 to 61.
   - Issue: `example II.D` reads its two case files under the reader's whole-file rules, but the values it takes
     from them are not checked before use, and nothing turns a problem with them into a refusal line. In the probe, a
     missing `coupon` line, a maturity in year 999999999, a dated date after the issue date and a dated date followed
     by an escape character each ended the run with an uncaught exception: a stack trace on the error stream and
     exit 1. The last one's message, from `LocalDate.parse`, quotes the case-file text as it is, so the escape
     character reached the terminal. The whole-file rules refuse a carriage return, a byte above 127 and a byte order
     mark, so the other control characters pass them. The case files are committed, so this needs someone who can
     change them or point the root at other files.
   - Fix wanted: in the `example` branch of `Main`, turn `IllegalArgumentException` and `DateTimeException` into one
     fixed line that echoes nothing from the files, such as "example: cases/II.D does not hold the figures the
     example needs", with exit 2. About two counted lines.
3. Minor. `src/main/java/auctions/report/TracePrinter.java`, lines 97 to 103.
   - Issue: the printed price from `cases/II.D/expected.txt` is read with `new BigDecimal(String)`, twice, so the
     decimal rule that every other figure keeps (digits with one optional point, at most 20 characters, through
     `Fraction.parseDecimal`) does not hold for it. It takes a sign and an exponent: `1E+999999999` and `-0.5e-3`
     were printed as given, with `differs`, and exit 0. Its length is bounded only by the file limit of 2,097,152
     bytes: a price of 2,000,000 characters, in an `expected.txt` of 2,000,257 bytes, took 70,251 ms under
     `-Xmx64m`, printed 4,001,103 characters and exited 0. So no value grows without limit, but one figure costs
     more than a minute.
   - Fix wanted: read the printed price with `Fraction.parseDecimal` first, so that it keeps the same rule, and make
     the `BigDecimal` only after that check; with the catch of finding 2, a refused price gives the fixed line and
     exit 2. About one counted line.
4. Minor, open from S3. `src/main/java/auctions/Main.java`, lines 73 to 76, `docs/FORMAT.md` section 2 and the
   README's line for `check`.
   - Issue: S3 finding 1 (`counts` with no source tree prints the absolute paths of `src` and `tools`, with no
     printable-ASCII rule on them) and S3 finding 2 (a path given to `check` is opened as given, so a network path is
     read over the network, and no doc says so) are as S3 found them. The probe's `counts` on a folder with no
     source tree printed both whole paths, `MainTest` still asserts that form of the line, and neither
     `docs/FORMAT.md` nor the README mentions a network path. No entry records what was done with the findings of
     S3.
   - Fix wanted: the fixes S3 gives for both, or an entry after this one that says, for each finding of S3 and of
     this entry, what was done and why.

#### Checked, with no finding

- `example` takes only the name `II.D`, compared with `equals`, and reads the fixed folder `cases/II.D` under the
  root, so no path is made from the argument. In the probe, `ii.d`, `./II.D`, `II.D/../II.D`, an empty name, `II.D`
  with one more argument, and `sample x` each printed the usage line with exit 2 and opened no file. `MainTest` covers
  `II.Z`, `oracle` and `../data`.
- Case files under the whole-file rules. `AuctionCsvReader.text` is the reader's own check, so `inputs.txt` and
  `expected.txt` are opened only as regular files with `LinkOption.NOFOLLOW_LINKS`, the size is checked before any
  byte is read, at most 2,097,152 bytes are read, and a byte order mark, a carriage return or a byte above 127 is
  refused. In the probe, a missing case folder gave `inputs.txt line 0: no such file`, an `inputs.txt` that is a
  folder gave `inputs.txt line 0: not a regular file`, and an `inputs.txt` with CRLF line ends gave
  `inputs.txt line 0: the file holds a carriage return at byte 36`, each with exit 2. A case folder reached through a
  junction was read, as `docs/FORMAT.md` section 2 says: only the last name of the path is checked (S1 finding 3).
- `BigInteger` growth on the new paths. The coupon and the yield of `example` go through `Fraction.parseDecimal` (20
  characters), and the dates through `LocalDate.parse`. `CouponSchedule` still searches at most 63 half-years, so n
  stays at most 63, within the `pow` limit of 200, even when a case file gives a maturity in year 999999999: the
  schedule refused it after 7 ms (finding 2). `TracePrinter.auction` rounds the yield at its published places plus
  two, at most 14, within the limit of 200 places. Finding 3 is the one figure read without the decimal rule.
- Console output. The trace prints fixed labels, the record's checked fields, dates in ISO form and figures written
  out with `toPlainString`. `example` prints the coupon, the yield and the maturity only after they have been
  parsed, and the price only after `new BigDecimal` has parsed it. `AsciiOutputTest` checks every command on the
  committed files. The exception messages of finding 2 are the exception found.
- No recursion on input. No method of `Main`, `TracePrinter`, `SampleOutput` or `AuctionCsvReader` calls itself. The
  case files are split into lines and then at single spaces, and the pairs are held in a `TreeMap`.
- No network. No `java.net`, socket, URL, process or environment call in `src/main`. The one property read is still
  `auctions.root`.
- Writes. No call in `src/main` writes a file. Every file of the clone outside `.git`, 335 files with `target/` among
  them, had the same size and time stamp after all the probe's runs as before them, and the probe's folders held only
  the files the probe wrote. Of the tests added or changed since `7f3c5ed`, only `MainTest` writes, under
  `target/main-tests`, as before.
- No wall clock, default time zone or default locale. Every `String.format` in `TracePrinter` names `Locale.ROOT`,
  and so does its one `toLowerCase`. The one `PrintStream` that main code prints to is still named `out`.
  `DeterminismRulesTest` passed in the verify run above.
- Secrets. A search of the lines added since `7f3c5ed` for key, token, password, private-key and e-mail shapes, and
  for the local account folder, found nothing.

### S5. What was done with the findings of S3 and S4 (2026-12-01)

- Written with Claude Fable 5.2, in the step that fixes the review findings of the output layer (F2), which wrote
  none of the reviews. Each item has the number of its finding. Every code change named here is in commit `0252e8d`.
- Each fix has a case in `MainTest`. Each case was seen to fail for the right reason in a temporary run with the fix
  taken out of main code, which was then put back and compared with `cmp` (F2).

The findings of S4:

1. Minor, `demo` and `sample` on a data file with no headline record: fixed. `Headline.pick` ends in
   `orElseThrow()`, so a list in which no record qualifies raises a `NoSuchElementException`, where it raised an
   `IllegalArgumentException` before. `Main` catches it and prints
   `<command>: no record in this file qualifies for the headline`, with exit 2. `MainTest` runs `demo` and `sample`
   on a root whose data file holds only the header and expects that one line and exit 2 for each. With the catch
   taken out, the test ended on the `NoSuchElementException`.
2. Minor, the values `example II.D` takes from its case files: fixed. The `example` branch of `Main` catches
   `IllegalArgumentException` and `DateTimeException` around the call and prints the fixed line
   `example: cases/II.D does not hold the figures the example needs`, with exit 2. Nothing from the files is echoed.
   The catch sits in that branch only, so a refusal of that kind raised by another command is not given this line.
   A case file with no line for a key the example needs is refused before that, at line 0, with the file and the key
   (F2, code finding 4). `MainTest` writes six pairs of case files under `target/main-tests/bad-case` and expects
   one line and exit 2 for each: no `coupon` line, an escape character after the dated date, the dated date after
   the issue date, a maturity in year 999999999, a price with an exponent and a price of 21 characters. With the
   catch taken out, the test ended on the `DateTimeParseException` of the second pair, whose message quotes the date
   with the escape character after it.
3. Minor, the printed price read with `new BigDecimal(String)`: fixed. `TracePrinter.prices` reads the price with
   `Fraction.parseDecimal`, the rule every other figure keeps, and writes that fraction out at 20 places, which hold
   any decimal of at most 20 characters. No `BigDecimal` is made from the string. A sign, an exponent or a 21st
   character is refused and gives the fixed line of finding 2. With `new BigDecimal(price)` put back, the pair with
   `price 1E+5` printed the 15 lines with exit 0 and the test failed there.
4. Minor, open from S3: the items below.

The findings of S3:

1. Minor, `counts` with no source tree printing the whole path of the folder: fixed. `Main` prints the fixed line
   `counts: cannot read Java sources under src and tools (run it from the repo root)`, with exit 2, and `MainTest`
   asserts the whole line. With the fixed text swapped for one made from the exception, the test failed on that
   line.
2. Minor, a network path given to `check`: no code change, as the finding asks for a tree at the stop line.
   `docs/FORMAT.md` section 2 and the README's line for `check` now say that a path given to `check` is opened as
   given, so a network path is read over the network. A refusal of such a path before any file call is not built:
   one counted line is left under the stop line (F2).
3. Minor and optional, the name `null` in the refusal for a path with no last name: not done. It is a matter of
   wording, as the finding says: each such refusal is still one line of printable ASCII with exit 2, and the change
   would cost counted lines that the stop line does not have.
4. Minor, the parts of the command line not yet reviewed: met by S4, which reviewed them, and by the items above.

- Main code changed in this step: `Main`, `Headline`, `Classifier`, `RowRules`, `SampleOutput` and `TracePrinter`
  (F2 has every change). Nothing under `tools/` changed, and neither did the demo scripts, `pom.xml`, the Maven
  Wrapper or the workflow file. These changes have not been read by a separate security review; this step cannot
  start one.

## Final review fix round

### FR1. The final review's reasons and what was done (2026-11-30)

- Written with Claude Opus 5.5, in the fix round after the final review, in a step that wrote none of the reviews.
  This step did not open the oracle step's scratch folder or the copy made for its checks, and changed nothing under
  `cases/`. JDK 26.0.2.1. Free memory was read before every Maven, demo and java run of this step and was above the
  floor each time.
- Final review: five reviewers, average 4, 0 of 5 approve; not approved.
- The five reviews read the tree at `95d694d`. By focus: 1, the code and the model; 2, the first screen; 3, the tests
  and the data; 4, the wording and the account of the oracle step; 5, delivery. Each held the repo back. Their reasons,
  grouped, each with what was done:

1. The output layer is missing (all five). `demo` printed the skeleton line, `README.md` was the title and the first
   line, `docs/NUMBERS.md` did not exist, `check`, `example II.D` and `sample` did not exist, and acceptance recorded
   7 FAILs (criteria 2, 5, 8, 15, 16, 17 and 29). Each review said the work does not fit inside the stop line of 2650,
   as F1 found, and that only the person who commissioned this repo may change the size limits.
   - Measured again in this step. The whole output layer was written as compactly as this step could, and run but not
     committed: `TracePrinter`, `SampleOutput`, `Numbers`, a read of the case files under the reader's whole-file
     rules, the commands `demo`, `check [csv]`, `example II.D`, `sample` and `counts`, `MainTest` with a case for each
     command and exit code, `TracePrinterTest` on the fixed cases of cut item 5, `TraceGoldenTest` comparing the
     output of `example II.D` with `cases/II.D/trace.txt`, `ReadmeBlocksTest`, `ReadmeFirstScreenTest` and the totals
     check of `WholeSliceTest`. `.\mvnw.cmd -B test` on it ran 232 tests. `TraceGoldenTest` (the output equal to
     `trace.txt`), `TracePrinterTest` and `MainTest` passed. The failures were `StructureTest`, "2841 Java lines in
     all, stop line 2650", and the two README tests and `WholeSliceTest`, because the README and `docs/NUMBERS.md`
     were not written for that run. So the whole layer comes to 2841 counted lines: 191 over the stop line, and 41
     over the build limit of 2800 that a size slack of 0 would give. The draft is kept outside this repo, in
     `C:\scratch\bond-auction-recompute-output-layer-draft`, for the decision on size.
   - Built inside the stop line, the part that fits with its tests: `Numbers` (the text of `docs/NUMBERS.md`, which
     `counts` prints), `SampleOutput.result` (the result sentence), `check [csv]`, and a `demo` that prints the result
     sentence, the disclaimer and the hint `more: check, counts` in place of the skeleton line. `Counts.block` prints
     the same seven lines from one text block, 11 counted lines fewer; `CountsTest` is unchanged and passes.
   - `MainTest` has a case for each command and exit code, each against text written out in the test, and checks
     that every command prints ASCII only: `demo` with and without its name, `check` and `check` with the data file
     named (exit 0), a refused file (`header-renamed`, exit 2), a name that is not a valid path (exit 2), a file with
     no data row (exit 0, zero totals and "No price in this file is compared at six places.", adversarial finding 5
     of F1), `counts` (exit 0), `counts` with no source tree (exit 2), and an unknown command, `example II.D` and
     `demo x` (exit 2, the usage line).
   - Not built, and waiting on that decision: `TracePrinter`, with the trace block of the demo and of the README,
     `example II.D`, `sample`, `ReadmeFirstScreenTest`, `TracePrinterTest`, the comparison of the printed example
     with `trace.txt` in `TraceGoldenTest`, and `AsciiOutputTest`, whose check `MainTest` makes for the commands that
     exist. Each depends on `TracePrinter`. The README says in its top lines that the repo is not finished and why.
2. Reviews 1, 3 and 4: C2 says that no committed test covers a February 28 maturity in a leap year or a maturity on
   the 30th. That is not so; FR2 corrects it, and C2 stays as written.
3. Review 3: no file said that the computed expected figures show only that two AI-written programs agree, no file
   stated the limit of a misreading shared by both, and the README bullet on the check that did not pass was missing.
   - Done in `README.md`. "How the results were checked" has the four bullets on the golden cases and the oracle
     step's program and the fifth bullet on the check that did not pass, in the words of the build spec, kept outside
     this repo. "Limits" has its two paragraphs on the second program, and one sentence more: the bound behind each
     `agree` line carries half a unit of each rounded figure through one step only, and where the regulation worked
     that figure from another rounded figure, as a_n comes from the rounded v^n, a bound carried through both steps
     would be wider (review 3's note on the bound of the two `rhs` lines). No change to the program: it followed the
     one-step rule it was given.
4. Review 3: the six-place boundary and the totals of the five common classes were pinned by no test, so a moved
   boundary, moving records between `ONCE` and `THREE_PLACE`, would leave every test green.
   - Done. `WholeSliceTest` checks that `docs/NUMBERS.md` holds the boundary line and the class totals as the run
     gives them. Seen to fail for the right reason: with `1346` changed to `1345` on the `ONCE` line of
     `docs/NUMBERS.md` and nothing else changed, `WholeSliceTest` and `ReadmeBlocksTest` failed. The file was put back
     and compared with `cmp`.
5. Review 3: no test read `cases/II.D/trace.txt`, so its two figures that the regulation does not print were compared
   with no Java value.
   - Done in part. `TraceGoldenTest`, in `auctions.formula`, takes the figure on each of the 14 lines under the title
     of `trace.txt` and compares the list with the figures the code gives: C and i as in `inputs.txt`, r, s and n, v^n
     and a_n at ten places, A and (P + A) at six places, twice each, the price rounded once, the price in the
     worked-example order and the exact-order interest per $1,000. Seen to fail for the right reason in a temporary
     run with `PriceTrace.roundedOnce` rounding at five places and `AccruedInterest.exactOrder` at four: it reported
     `99.73092` and `3.6740` where the file has `99.730918` and `3.67403`. Both classes were then put back with
     `git checkout`. For the two unprinted figures this shows that two programs agree, and no more. The comparison of
     the printed example with the whole file waits for the printer.
6. Review 4: the README had no role line, no disclaimer saying "not a live feed" and no "How the results were
   checked"; `docs/ASSUMPTIONS.md` (lines 58, 93 and 121) and `docs/MODEL.md` (sections 8 and 9) described
   `docs/NUMBERS.md` and a demo trace as existing.
   - Done. The README's top lines hold the first line, a plain statement that the repo is not finished and why, the
     result sentence as the demo prints it, the disclaimer, the role line "Commissioned by Alex. Researched, chosen,
     designed, written and tested by AI agents." and the run line. The sections below follow the outline of the
     build spec, kept outside this repo, with the commands that exist and those not built. `ReadmeBlocksTest` checks
     that the README holds the result sentence the demo prints, on a line of its own, that the disclaimer and the
     role line are above the first heading, and that `docs/NUMBERS.md` is what `counts` prints.
   - `docs/NUMBERS.md` now exists, written from the output of `counts`, so ASSUMPTIONS lines 58 and 93 and MODEL
     section 9 hold. The A11 bullet of ASSUMPTIONS on the trace, MODEL section 8 and FORMAT section 4 now say that
     the trace printer is not built and that the demo prints the result sentence without the calculation above it.
     FORMAT section 4 also says that `example II.D` is to read the printed price from `cases/II.D/expected.txt`, and
     that `TraceGoldenTest` checks each figure of `trace.txt` meanwhile. A1, A2, A3 and A8 are unchanged.
7. Review 5: the demo timing in `docs/evidence/timings.txt` timed the skeleton line. Taken again on the new demo, in a
   fresh clone of this step's code commit; FR3 has the figures.
8. Review 1, with S1 finding 1 and S2: the security review is to be run again on `Main` and the printers. Not done
   here: it needs a separate review step, which this step cannot start. What changed for it: `check [csv]` is the one
   place where a path typed on the command line reaches `AuctionCsvReader`, which keeps its whole-file rules. An
   `InputException` becomes its one refusal line and exit 2; an `InvalidPathException` becomes the fixed line
   "check: the file name is not a valid path here" and exit 2, so the name is not echoed. No command builds a path
   from any other argument, and none writes a file. `Numbers.page` reads only the data file and the source tree under
   the repo root.
9. Reviews 2 to 5 also asked for corrections to material kept outside this repo and for records kept there. Not made
   in this step, which works in this repo and its own scratch folders only.
10. Acceptance was not run again in this step. Criteria 22 to 25 were run again on the committed tree after each
    commit of this step.

- Counted lines after this step: 2635 in 49 files, stop line 2650 (`.\demo.cmd counts` and `docs/NUMBERS.md`). That
  is 182 more than after F1 (2453), and 15 under the stop line. `.\mvnw.cmd -B verify`: BUILD SUCCESS, 230 tests,
  0 failures, 0 errors, 1 skipped (the drill).

### FR2. What the month-end cases cover, a correction to C2 (2026-11-30)

- Written with Claude Opus 5.5, in the fix round after the final review. C2 stays as written.
- C2 says that, with `CouponScheduleTest` removed, no committed test covers a February 28 maturity in a leap year,
  which is not month-end, or a maturity on the 30th whose February coupon moves without carrying into later months.
  That is not so. `cases/month-end/expected.txt` holds three lines for the maturity 2032-02-28 (lines 41 to 43, with
  coupon dates on the 28th) and three for the maturity 2030-08-30 (lines 37 to 39, with prev 2028-02-29 and next
  2028-08-30), and `ScheduleGoldenTest` reads every line of that file.
- What went with `CouponScheduleTest` and has no committed test is the schedule's refusals: a date on or after
  maturity, a date off the schedule, an end before its start, and the limit of 63 half-years on the search.

### FR3. The demo timed again (2026-11-30)

- Written with Claude Opus 5.5, in the fix round after the final review, after the commit `2916f4a` of FR1.
- In a fresh `git clone` of `2916f4a` in a scratch folder, with JDK 26.0.2.1, by the timing rule of section 4 of
  `docs/evidence/timings.txt`: the first run of `.\demo.cmd`, which compiles, took 1.106 s; the median of the next
  three was 0.328 s, against a median of 0.242 s for `java Hello.java`. PASS. `Main.class` kept its time stamp over
  the three runs, `bash ./demo.sh` gave the same 403 bytes as `.\demo.cmd`, and `git status --porcelain` printed
  nothing. The figures are in section 8 of that file, and the README quotes them.
- The demo timed prints the result sentence, the disclaimer and the hint, without the worked calculation (FR1). The
  rest of the clean-clone pass (B13) was not run again.

### FR4. The clean-clone pass run again after the fix round (2026-11-30)

- Written with Claude Opus 5.5, in a DevOps step after the fix round and after the security review S3. This step did
  not open the oracle step's scratch folder or the copy made for its checks, and changed no file under `src`,
  `cases`, `data` or `tools`.
- `Main` and the classes under `auctions/report` changed after `f62e669`, the commit B13 timed, so the whole pass of
  B13 was run again, in a fresh `git clone` of `d11967a` in a scratch folder, with JDK 26.0.2.1: `bash ./mvnw -B
  verify` in Git Bash, a cold-cache build with an empty local repository folder, five runs of `.\mvnw.cmd -B verify`
  in a row, the demo timing against a `java Hello.java` baseline, `bash ./demo.sh` against `.\demo.cmd`, `git status
  --porcelain` and the `git ls-files -s` and `--eol` checks. The code at `d11967a` is the code FR3 timed at
  `2916f4a`.
- Every build was green with 230 tests, 0 failures, 0 errors and 1 skipped (the drill). The first run of
  `.\demo.cmd`, which compiles, took 2.205 s; the median of the next three was 0.629 s, against a median of 0.405 s
  for `java Hello.java`. PASS. Both figures are higher than in FR3, on the same code; this step did not look into
  why. `bash ./demo.sh` and `.\demo.cmd` gave the same 403 bytes, `git status --porcelain` printed nothing after the
  runs, `mvnw` and `demo.sh` have mode 100755, and the `--eol` listings are as criterion 20 asks. The figures and
  commands are in section 9 of `docs/evidence/timings.txt`. The README still quotes the figures of section 8 (FR3).
- Nothing broke on the clean clone, so no file was changed to make it pass. No code was changed for a timing figure.
- The workflow file has not been run. Its committed blob is still the same as route-reconcile's at `57cb35e`.
- Free memory was read before every Maven, demo and java run of this step and was above the floor each time. Other
  programs were open during the runs, as `timings.txt` says, and none was closed. The scratch folders were deleted
  after the pass.
- 2026-11-30: Final review: five reviewers, average 5.4, 0 of 5 approve; not approved.

## Size limit raised

On 2026-11-30 the person who commissioned this repo raised the line cap from 3,000 to 3,350, so that the output layer fits. The drill headroom (200) and the size slack (150) are unchanged, so the stop line moves from 2,650 to 3,000.

## Output layer

### L1. The output layer, taken from the draft of the fix round (2026-11-30)

- Written with Claude Opus 5.5, in the step after the size limit was raised. This step did not open the oracle step's
  scratch folder or the copy made for its checks, and changed nothing under `cases/` or `data/` and no expected
  figure. JDK 26.0.2.1. Free memory was read before every Maven, demo and java run of this step and was above the
  floor each time.
- The commit `1f79921` sets `MAX_TOTAL_LINES` to 3350 and names the new figures in `StructureTest`, `CountsTest` and
  `MainTest`; `docs/NUMBERS.md` was written again from `counts`.
- The draft of FR1, kept outside this repo in `C:\scratch\bond-auction-recompute-output-layer-draft`, was compared
  file by file with this repo's tree with `git diff --no-index`. It was made from the tree before the last commits of
  the fix round, so every change committed since was kept and only the output layer was taken from it, one class
  with its test to a commit, each after a green `.\mvnw.cmd -B verify`:
  - `TracePrinter` with `TracePrinterTest`, and `AuctionCsvReader.text`, which reads a case file under the reader's
    whole-file rules (`bcf3621`).
  - `TraceGoldenTest` now also compares example II.D, printed in the example form, with `cases/II.D/trace.txt` once
    carriage returns are removed: every line, the line count and the final line feed. Its check of each figure stays.
    The draft held that comparison in a second class of the same name in `auctions.report`; here it is a second test
    of the one class in `auctions.formula` (`2dd3082`).
  - `SampleOutput.block`, the `sample` and `example II.D` commands of `Main`, and the trace above the result sentence
    in `demo`, whose hint is now `more: example II.D, check`. `example` takes only the name `II.D`, so no path is made
    from the argument. `MainTest` adds a case for `sample` and for `example` (`II.D` exits 0; `II.Z`, `oracle` and
    `../data` exit 2) and keeps every earlier case: the draft had dropped the case of a name that is not a valid path
    and the case of a file with no data row, and both stay. `ReadmeBlocksTest` compares the README block between the
    sample markers, with the result sentence under it, against the output of `sample`, and keeps its check of the
    disclaimer and the role line. The README carries the block (`3f1e91a`).
  - `ReadmeFirstScreenTest`, as in the draft; its made-up counts line names the new cap (`c8f1d23`).
  - `AsciiOutputTest` was not in the draft. It was written in this step after route-reconcile's at `57cb35e`: every
    command, on good and refused input, prints only bytes below 128 with no carriage return, and exits with its own
    code; the sample and counts texts equal `SampleOutput` and `Numbers.page()` (`29b5b28`).
- Cut item 5 of C1 no longer holds. `TracePrinterTest` checks the trace of every record of the data file that has one
  (15 lines, none over 100 characters, none ending in a space), and checks first that the records with a trace are as
  many as those whose price class is not `NOT_PUBLISHED`, so the loop cannot pass by skipping. Its fixed cases stay. Cut item 1 still
  holds: there is no `trace` command.
- README: the sample block now heads the page, between its markers, as `.\demo.cmd sample` prints it, and the
  paragraph that said the repo was not finished is removed, since every part of the stop line of the build spec,
  kept outside this repo, is built and green. Its list of commands names `example II.D` and `sample` as built, and
  "Next step" no longer lists them. The role line, the disclaimer and the five checking bullets are unchanged.
- Model documents: the A11 bullet of `docs/ASSUMPTIONS.md` on the trace, section 4 of `docs/FORMAT.md` and section 8
  of `docs/MODEL.md` again say that the demo and the commands print the trace, as before FR1. A1, A2, A3 and A8 are
  unchanged.
- Counted lines after each commit of this step, from `.\demo.cmd counts`: 2635, 2792, 2800, 2827, 2890 and 2927, all
  in the stop line of 3000.
- Not done in this step: the security review of `Main` and the printers that FR1 item 8 asks for needs a separate
  review step, and acceptance and the demo timing were not run again. The timings in the README and in
  `docs/evidence/timings.txt` are those of the demo before it printed the trace.

### L2. The README written from the finished code (2026-11-30)

- Written with Claude Opus 5.5, in the step after L1. This step did not open the oracle step's scratch folder or the
  copy made for its checks, and changed nothing under `cases/`, `data/`, `src/` or `tools/`. JDK 26.0.2.1. Free memory
  was read before every Maven and demo run of this step and was above the floor each time.
- The block and the result sentence at the top of the README are as `.\demo.cmd sample` prints them, and
  `docs/NUMBERS.md` is as `.\demo.cmd counts` prints it, so neither needed a change.
- "How it works" now says what the block at the top is (the headline record of A11), what `(10 places)` marks, what
  the last three lines compare, and that in the block the price rounded once differs while the worked-example order
  gives the same figure. "How the results were checked" adds `TraceGoldenTest`, `TracePrinterTest`,
  `ReadmeBlocksTest`, `ReadmeFirstScreenTest` and `AsciiOutputTest`. "Commands" says what `example II.D` reads and
  shows, and gives the usage line. The timing line says the timings were taken before the demo printed the trace, and
  quotes section 9.4 of `docs/evidence/timings.txt` beside section 8. "Limits" adds that the trace is printed for the
  headline record and example II.D only, and "Next step" a command that prints it for any one auction. The first
  screen, the role line, the disclaimer and the five checking bullets are unchanged.
- Every part of the stop line that lives in this repo is built and green, so the README has no paragraph saying the
  repo is not finished.
- Not done in this step: the demo timing and the security review of `Main` and the printers (L1).
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 236 tests, 0 failures, 0 errors, 1 skipped (the drill). Counted lines: 2927
  in 53 files, stop line 3000 (`.\demo.cmd counts`).

### L3. The clean-clone pass run again after the output layer (2026-12-01)

- Written with Claude Fable 5.2, in a DevOps step after F2, F3 and S5. This step did not open the oracle step's
  scratch folder or the copy made for its checks, and changed no file under `src`, `cases`, `data` or `tools`.
- `Main` and the classes under `auctions/report` changed after `d11967a`, the commit FR4 timed, and the demo now
  prints the worked calculation above the result sentence. So the whole pass of B13 was run again, in a fresh
  `git clone` of `eae4538` in a scratch folder, with JDK 26.0.2.1: `bash ./mvnw -B verify` in Git Bash, a cold-cache
  build with an empty local repository folder, five runs of `.\mvnw.cmd -B verify` in a row, the demo timing against
  a `java Hello.java` baseline, `bash ./demo.sh` against `.\demo.cmd`, `git status --porcelain` and the
  `git ls-files -s` and `--eol` checks.
- Every build was green with 240 tests, 0 failures, 0 errors and 1 skipped (the drill). The first run of
  `.\demo.cmd`, which compiles, took 1.177 s; the median of the next three was 0.346 s, against a median of 0.250 s
  for `java Hello.java`. PASS by the rule of section 4 of `docs/evidence/timings.txt`. `bash ./demo.sh` and
  `.\demo.cmd` gave the same 1566 bytes in 20 lines, `git status --porcelain` printed nothing after the runs, `mvnw`
  and `demo.sh` have mode 100755, and the `--eol` listings are as criterion 20 asks. The figures and commands are in
  section 10 of `docs/evidence/timings.txt`.
- The README's timing line now quotes section 10.4 and no longer says that the timings were not taken again
  (adversarial finding 5 of F2). Lines 13 to 15 of `docs/evidence/timings.txt` still describe the commit of its
  sections 1 to 7 (honesty finding 4 of F2): the earlier sections of that file stay as written, and section 10.4
  says what the demo prints now.
- Nothing broke on the clean clone, so no file was changed to make it pass. No code was changed for a timing figure.
- An earlier start of this pass, at 14:13 on the same day, did not finish and wrote nothing into this repo. This step
  does not know why it stopped. The scratch folders it left were deleted before this pass began, and none of its
  figures is used.
- The workflow file has not been run. Its committed blob is still the same as route-reconcile's at `57cb35e`.
- Free memory was read before every Maven, demo and java run of this step and was above the floor each time. Other
  programs were open during the runs, as `timings.txt` says, and none was closed. The scratch folders were deleted
  after the pass.
- After the edits to the README, to this file and to `docs/evidence/timings.txt`, `.\mvnw.cmd -B verify` in the
  working tree: BUILD SUCCESS, 240 tests, 0 failures, 0 errors, 1 skipped (the drill).
- Not done in this step: the acceptance run, which is a separate step.

## Review findings (output layer)

### F2. The four reviews of the output layer, and what was done (2026-12-01)

- Written with Claude Fable 5.2, in a step that fixes the findings of the four reviews and wrote none of them. This
  step did not open the oracle step's scratch folder or the copy made for its checks. Under `cases/` it read only
  `cases/II.D`, and it changed nothing under `cases/` or `data/` and no expected figure. JDK 26.0.2.1. Free memory
  was read before every Maven and java run of this step and was above the floor each time.
- The code, honesty and adversarial reviews read the tree at `41c11e8`. Their findings are recorded here for the
  first time, each with what was done. The findings of the security review are in S4, and what was done with each is
  in S5.
- The commits of this step, each made after a green `.\mvnw.cmd -B verify`, with the counted lines after it
  (`docs/NUMBERS.md`, which `ReadmeBlocksTest` holds equal to what `counts` prints) and the tests run:
  - `7b85a25`, the trace printer and its test: 2943 lines, 236 tests;
  - `66da432`, the first-screen test: 2948 lines, 236 tests;
  - `0252e8d`, the refusals of the command line: 2993 lines, 238 tests;
  - `269dd3e`, the two new refusals of the reader: 2994 lines, 240 tests;
  - `1b52bf7`, the result sentence and A11: 2999 lines, 240 tests;
  - `d0bc95d`, the README wording and one sentence in `docs/evidence/timings.txt`: 2999 lines, 240 tests;
  - `c5402a1`, the wording of the dated date check: 2999 lines, 240 tests.
- Each behaviour fix has a test where a test can show it. Each such test was seen to fail for the right reason in one
  of three temporary runs with the fix taken out, after which every file was put back and compared with `cmp`. What
  each run showed is given with its finding.
- Size: 2999 counted lines in 53 files, 1 under the stop line of 3000. No item of the cut order was needed. To stay
  inside the line: the two `MainTest` cases on made-up data files share one test method; the trace of the made-up
  daily decimal record is checked on its interest line and not on the 15-line rule, which every other fixed case and
  every record of the data file still goes through; `Headline.pick` ends in `orElseThrow()` with no message of its
  own; the reader's dated date check is one date comparison (adversarial finding 1); and two short names stay in
  `TracePrinter` (code finding 9).
- After this step: `.\mvnw.cmd -B verify`: BUILD SUCCESS, 240 tests, 0 failures, 0 errors, 1 skipped (the drill).
- A quick check of the demo script, which is not the clean-clone pass: in a fresh `git clone` of `7cf22d0` in a
  scratch folder, `.\demo.cmd`, `.\demo.cmd sample`, `.\demo.cmd example II.D`, `.\demo.cmd check` and
  `.\demo.cmd counts` each exited 0, and `.\demo.cmd example II.Z` and `.\demo.cmd check` on the file of the folder
  `price-seven-places` each exited 2 with one line. With carriage returns removed, the output of `example II.D`
  was `cases/II.D/trace.txt`, the output of `counts` was `docs/NUMBERS.md`, and the output of `sample` was lines 7 to
  21 and line 25 of the README (`cmp`). `git status --porcelain` in the clone printed nothing afterwards. Free memory
  was read before each of the seven runs and was above the floor. The clone was deleted. This bullet was added in
  the commit after `7cf22d0`.
- Not done in this step, and waiting on steps this one cannot start: the clean-clone pass with the demo timing, the
  acceptance run (honesty finding 4, adversarial finding 5), and a security review of the main code changed here
  (S5).

#### Code review

1. Major. Nothing tested the order word of the interest line, and nothing held the 44-column label rule.
   - Fixed. `TracePrinterTest` has a fixed case for the `DAILY_DECIMAL_ONLY` class: line 1694 of the data file,
     `2026-10-21 19-Year 10-Month 2026-10-23`, which publishes no high yield and no price, with `5.0000` and
     `101.000000` made up for it. Its interest line must be
     `accrued interest per $1,000, daily decimal  9.60937      published 9.60937      same`, after eight spaces.
     With the printer made to treat every record as not `DAILY_DECIMAL_ONLY`, the line read
     `exact          9.60938      published 9.60937      differs` and the test failed.
   - `TracePrinter.line` throws `IllegalArgumentException` for a label longer than 44 characters, so every trace a
     test builds, the one for each record of the data file included, holds the rule. With the order word made six
     characters longer, the fixed case above ended on "a label longer than 44 characters". No test calls `line`
     with a long label directly: it is private, and the tests use no reflection.
2. Major. `ReadmeFirstScreenTest` read two code blocks on the first screen as one.
   - Fixed. The fence logic of route-reconcile's test at `57cb35e` is back: every line starting with three backticks
     is collected, any count other than 2 is flagged as "N fence lines, not one code block", and the block and the
     lines after it are measured from those two fences. The acronym list and "not a live feed" stay. The new case
     puts a second code block above the first heading of the real README and expects exactly
     "4 fence lines, not one code block". It is not put into the made-up README: with a count other than 2 the
     checks of the block are skipped, so that README would no longer show the messages for a block of 21 lines and
     a code line of 101 characters. With `!= 2` changed to `< 2`, the new case got an empty list and failed.
3. Minor. Nothing tested the zero-padding of a published accrued interest to five places.
   - Fixed. `TracePrinterTest` asserts the whole interest line of `1998-03-24 2-Year 1998-03-31`, which ends
     `exact          0.00000      published 0.00000      same`. With the padding taken out, the line ended
     `published 0            same` and the test failed.
4. Minor. `example II.D` ended in a stack trace and exit 1 when a case file lacked a key or held a bad value.
   - Fixed, with S4 finding 2. The reader of the case files takes the keys its caller needs and refuses a file with
     no line for one of them at line 0, as in `inputs.txt line 0: no coupon line`. A value that cannot be used is
     not wrapped in a refusal naming the file, as this finding asked: its message can quote the file, so `Main`
     prints the fixed line of S5 for it. Both exit 2, and `MainTest` has the cases (S5). With the check of the keys
     taken out, the case with no `coupon` line got the fixed line and failed.
5. Minor. The README block was put together in two places, and `SampleOutput.block()` was dead in main code.
   - Fixed. `SampleOutput.block(List<Outcome>)` is beside `result(List<Outcome>)`, `block()` calls it, and `Main`
     prints `SampleOutput.block(all)` and `SampleOutput.result(all)` from one read of the data file. The comment
     says so. `AsciiOutputTest` already compares the output of `sample` with `block()` and `result()`.
6. Minor. No test compared the output of the `example II.D` command with `cases/II.D/trace.txt`.
   - Fixed. `MainTest` compares the lines the command prints with the lines of that file, and the README's line for
     the command names `MainTest`.
7. Minor. A comment and a count in `TracePrinterTest` were true of this copy of the data, not of the code.
   - Fixed. The count of records with a trace is compared with the records whose price class is neither
     `NOT_PUBLISHED` nor `OUTSIDE_MODEL`, and the comment says that.
8. Minor. `docs/FORMAT.md` did not say that the first P line's label reads `3 places` before the boundary.
   - Fixed in section 4 of that file, which also says that the printer refuses a label longer than 44 characters.
9. Minor. Lines and names in `TracePrinter` and `Main` that are hard to explain line by line.
   - Done: `kind` holds the reopening or new-issue word; the interest line is built from the locals `order`,
     `published` and `verdict`; the loop over a case file takes one line at a time, with the comment lines filtered
     in its header; `Main` prints the disclaimer and the hint in an `if` block for `demo`, with no empty string for
     `sample`; `before` is `beforeBoundary`, the String `i` is `yieldDecimal`, `w` is `words`, and `shown` is
     `publishedInterest` in `auction` and `price` in `prices`. The name `publishedPrice` would have put the
     signature of `prices` over 120 characters, and that method also takes the printed price of the example.
   - Not done: `a` and `t` keep their names. Each is declared on the first two lines of its method, and longer names
     would wrap lines that the stop line has no room for. The `continue` form asked for in the loop was not used:
     with braces it costs three counted lines more than the filter.

#### Security review

- The four findings are findings 1 to 4 of S4. S5 says what was done with each, and with the findings of S3 that
  finding 4 lists as open: three fixed with tests, one of S3's fixed with a test, one met by a sentence in
  `docs/FORMAT.md` and one in the README, and one, optional, not done.

#### Honesty review

1. Major. The README said the price is rebuilt "for each auction", and that the first order that matches names the
   class, which does not hold for a record with no published figures.
   - Fixed. "How it works" now says: for each auction in the copy read on 2026-11-26 whose high yield and price are
     both published, the price is rebuilt from that yield, and the others are classed `NOT_PUBLISHED` with no price
     rebuilt for them. The classes paragraph says that where the figures are published, the first order that
     matches names the class. `docs/NUMBERS.md` has the count of `NOT_PUBLISHED`, 8, and of `OUTSIDE_MODEL`, 0.
2. Major. L1 and L2 say that every part of the stop line is built and green, which reads as if the workflow file
   had run.
   - L1 and L2 stay as written. F3 corrects them, and the commit that adds this entry says the same.
3. Minor. The README listed the exit codes 0, 2 and 3 while two commands could exit 1, and its exit-2 sentence left
   out two cases.
   - Fixed with S5: no command of the review's cases exits 1 now. The README sentence lists every exit-2 case: bad
     usage, a refused file, a file name that is not a valid path, a data file in which no record qualifies as the
     headline, case files the example cannot use, and `counts` run where there is no source tree. `MainTest` has a
     case for each, and `AsciiOutputTest` now also runs `check` with a name that is not a valid path.
4. Minor. `docs/evidence/acceptance.txt` and lines 13 to 15 of `docs/evidence/timings.txt` describe earlier commits.
   - Not done in this step. The clean-clone pass with the demo timing and the acceptance run are separate steps
     that follow this one, and each replaces or adds to its own evidence file. Until then no README or model
     document cites an acceptance result: `grep -n -i acceptance README.md docs/*.md` in Git Bash printed nothing.
     The README's timing line is unchanged and still says the timings were not taken again.
5. Minor. Every commit shows one person as author and committer, which a host would show as the writer of each.
   - No history is rewritten. B14 says what those fields are. This step reports the point to the step that started
     it, to be put to the person who commissioned this repo before anything is published.
6. Minor. L1 says `MainTest` "keeps every earlier case", though one earlier case changed.
   - L1 stays as written. F3 says what changed.
7. Minor. The README said `TraceGoldenTest` and `TracePrinterTest` "print" the calculation, though both build it in
   memory and print nothing.
   - Fixed. The two lines under "How the results were checked" say "builds", the second "in memory", and "Limits"
     says that `TracePrinterTest` lays the calculation out, in memory, for every record that has one. The second
     line also names the two fixed cases of code findings 1 and 3.

#### Adversarial review

1. Minor. A record the reader accepted got the interest class `NEITHER` though both orders matched it: its dated
   date lay further back than the coupon schedule is searched, and the classifier turned the schedule's refusal into
   that class (B5's known gap, B9's reading 1).
   - Fixed, with a plainer rule than the one proposed. The reader refuses a dated date more than 31 years before
     the maturity date, at its line: one date comparison in `RowRules.orderProblem`, with no call into the schedule
     and no exception caught. The schedule is searched back 31 years and one half-year, so it reaches every dated
     date that passes, and the catch in `Classifier.interestClass` is gone. The rule also refuses a dated date
     between 31 years and 31 years and a half-year back, which the schedule could reach.
   - The folder `src/test/resources/bad/dated-too-far-back` holds line 1693 of the data file with the dated date
     2025-08-14, one day past the limit for its maturity of 2056-08-15. With the check taken out, `RefusalCaseTest`
     reported that nothing was thrown for that folder. The review's own file (the header, line 1693 and its made-up
     30-Year line) was run through `check`: it printed
     `auctions.csv line 3: the dated date 1990-02-15 is more than 31 years before the maturity date 2050-02-15` and
     exited 2.
   - No record of the data file is refused: `WholeSliceTest` reads all of them, and an `awk` pass in Git Bash found
     366 months as the longest gap from a dated date to its maturity. B5 and B9 keep their words; their gap and
     reading 1 no longer describe a record the reader makes. `docs/FORMAT.md` section 1 and `docs/MODEL.md`
     section 7 state the rule.
2. Minor. The reader accepted a price written with seven to twelve places, so one value could get two classes by how
   it was written.
   - Fixed. `price_per100` has at most six decimal places, and a string with more is refused at its line, even when
     the extra places are zeros. The folder `src/test/resources/bad/price-seven-places` holds line 1693 with its
     price written `92.8891310`. With the check taken out, `RefusalCaseTest` reported that nothing was thrown for
     it. No record of the data file is refused: an `awk` pass found price strings of one to six places only.
     `docs/FORMAT.md` sections 1 and 2 and `docs/MODEL.md` section 7 state the rule. A8 is unchanged.
3. Minor. With a `WORKED_ORDER` record that cannot be the headline, the headline is a reopening and the result
   sentence still names the worked-example order, against the first bullet of A11 as it read.
   - The second fix offered was taken: A11 is clarified and the code stays. The sentence counts every price compared
     at six places, whichever record is the headline. Leaving one clause out when the headline is a reopening would
     give a sentence whose counts no longer add up to the total it names: on the review's file, "Of 2 auctions" with
     one match and nothing said of the other. So the sentence says nothing about the worked-example order when no
     record is `WORKED_ORDER`, which is the case the bullet was written for. `docs/ASSUMPTIONS.md` A11 and
     `docs/MODEL.md` section 8 say so.
   - `MainTest` pins the case on the review's file: lines 1692 and 1693 of the data file, the second with its
     accrued interest taken out. `sample` prints the trace of the reopening of 2026-10-07 and then "Of 2 auctions
     priced from 2026-10-07 on, 1 match the price rounded once, and 1 more match only when the price with interest
     and the interest are each rounded to six places first."
4. Minor. The memory readings in `docs/evidence/timings.txt` are printed through a PowerShell call that rounds a
   value exactly halfway to the even neighbour, and the file did not say so.
   - Done now, not left for a later pass: one sentence, marked as added on 2026-12-01, at the end of the paragraph
     on the memory guard in that file. Checked first on this machine: `[math]::Round(13085184 / 1024)` printed
     12778, for 12778.5. The same holds for the readings quoted in this file. They are machine readings, not figures
     of the model.
5. Minor. The demo timings in the README are those of the demo before it printed the trace.
   - Not done in this step: it needs the timing rule run again in a fresh clone, which is the DevOps step's work.
     The README line still says so.

#### Model documents changed in this step

- `docs/ASSUMPTIONS.md` A11: the first bullet is clarified (adversarial finding 3). A1, A2, A3 and A8 are unchanged.
- `docs/FORMAT.md` section 1: `price_per100` has at most six decimal places, and the dated date is at most 31 years
  before the maturity date (adversarial findings 2 and 1). Section 2: a path given to `check` is opened as given,
  and the list of line refusals names the price rule (S5). Section 4: the printer refuses a label longer than 44
  characters, the first P line's label ends in `3 places` before the boundary, and what the `example II.D` command
  needs from its case files and prints when it cannot use them (code findings 1, 8 and 4).
- `docs/MODEL.md` section 7: the two reader rules above, each in one sentence. Section 8: what the result sentence
  counts (adversarial finding 3).

### F3. What L1 and L2 mean by built and green, and what changed in MainTest (2026-12-01)

- Written with Claude Fable 5.2, in the step of F2. L1 and L2 stay as written.
- L1 and L2 say that every part of the stop line is built and green. That means every part in this repo is built and
  `.\mvnw.cmd -B verify` is green. The workflow file has not run.
- L1 says that `MainTest` keeps every earlier case. In `MainTest` the bad-usage case `example II.D` became `example`
  with no name, since `example II.D` now runs, and the demo case now expects the 20-line output with the hint
  `more: example II.D, check`.
- 2026-12-01: Final review after the output layer: five reviewers, average 7.9, 5 of 5 approve; approved.

## Published (2026-12-02)

- The person who commissioned this repo decided on 2026-11-30 to publish each finished repo. This one went to
  github.com/aleks-drozy as a private copy first, with `main` only: no tags and no other branch. History and the
  author fields are left as they are.
- The workflow's first run on GitHub Actions passed on both legs, Ubuntu and Windows, at e34a79e, and the repo was
  then made public. The README line that said the workflow had not run now says so.
