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
