# Bond Auction Recompute: file formats

The formats this repo reads and prints: the data file, the refusals, the case files under `cases/`, and the trace
layout. The model they serve is in `MODEL.md`, and the choices behind it in `ASSUMPTIONS.md`.

## 1. The data file, `data/auctions-fixed-rate.csv`

The file holds the fixed-rate note and bond records of a dated copy of public auction results, read on 2026-11-26 and
converted to CSV (`SOURCES.md`).

- ASCII, LF line endings and a final LF. No byte order mark, no carriage return and no byte above 127.
- At most 2 MB (2,097,152 bytes) and at most 5,000 data rows.
- Line 1 is exactly this header, 19 names:

  ```
  security_type,security_term,auction_date,issue_date,maturity_date,dated_date,first_int_payment_date,first_int_period,int_rate,high_yield,price_per100,accrued_int_per1000,accrued_int_per100,reopening,inflation_index_security,floating_rate,int_payment_frequency,back_dated,original_issue_date
  ```

- Every later line has exactly 19 comma-separated fields. There is no quoting, no empty field and no field longer than
  32 characters.
- Dates (`auction_date`, `issue_date`, `maturity_date`, `dated_date`, `first_int_payment_date`,
  `original_issue_date`) are ISO `yyyy-mm-dd` and must be real calendar dates.
- Decimals (`int_rate`, `high_yield`, `price_per100`, `accrued_int_per1000`, `accrued_int_per100`) match
  `[0-9]+(\.[0-9]+)?`: no sign, no exponent, at most 12 decimal places and at most 20 characters in all.
- `price_per100` has at most six decimal places. A price is compared at six places at most (`ASSUMPTIONS.md` A8), so
  a price string with a seventh place is refused, even when its extra places are zeros. (Added after the review of the
  output layer: a price written with seven to twelve places was accepted before, and the six-place boundary, which
  goes by the places a string shows, could then disagree with the comparison, which goes by value. No record of the
  data file is affected: its price strings have one to six places.)
- `null` is allowed only in `high_yield`, `price_per100`, `accrued_int_per1000`, `accrued_int_per100` and
  `original_issue_date`. It means the figure is not published (`ASSUMPTIONS.md` A10).
- Allowed values: `security_type` is `Note` or `Bond`; `reopening` and `back_dated` are `Yes` or `No`;
  `inflation_index_security` and `floating_rate` are `No` only; `int_payment_frequency` is `Semi-Annual` only;
  `first_int_period` is `Normal`, `Short` or `Long`. Only `Normal` is modelled; the other two go to the class
  `OUTSIDE_MODEL`.
- `security_term` matches `[1-9][0-9]?-Year( [1-9][0-9]?-Month)?`. A number of years or months has no leading zero,
  so one term has one spelling and one key. (Clarified after the first run: the earlier pattern,
  `[0-9]{1,2}-Year( [0-9]{1,2}-Month)?`, let `02-Year` and `2-Year` stand for the same term under two keys. No record
  of the data file is affected.)
- Order checks: the issue date is after the auction date; the maturity date is at least 6 months and at most 31 years
  after the issue date; the dated date is on or before the issue date, and at most 31 years before the maturity date.
  (The last check was added after the review of the output layer. The coupon schedule is searched back 31 years and
  one half-year from the maturity date. A record whose dated date lay further back than that was accepted before, and
  where it published accrued interest it was given the class `NEITHER` though neither order had been worked out. The
  check is set at 31 years, inside the schedule's reach, so the schedule reaches every dated date the reader accepts.
  No record of the data file is affected: its longest gap from a dated date to the maturity date is 366 months.)
- The key (auction date, security term, issue date) is unique.

### What the fields hold

The Fiscal Data API documentation (`SOURCES.md`) states that every field is returned as a string and that a missing
value is the string `null`; the CSV keeps every string as published. The meanings below are this repo's reading of the
field names, and the model relies only on the fields named in `MODEL.md` section 1.

| Field | Meaning, as read here |
|---|---|
| `security_type`, `security_term` | note or bond; the term as published, such as `10-Year` or `9-Year 10-Month` |
| `auction_date`, `issue_date`, `maturity_date` | the dates of the auction, the issue and the maturity |
| `dated_date` | the date interest accrues from |
| `first_int_payment_date`, `first_int_period` | the first interest payment date and the kind of first period |
| `int_rate` | the coupon rate, percent a year; read as C, the coupon per 100 a year |
| `high_yield` | the high yield of the auction, percent a year |
| `price_per100` | the published price per 100 |
| `accrued_int_per1000`, `accrued_int_per100` | published accrued interest per $1,000 and per $100 |
| `reopening`, `back_dated`, `original_issue_date` | whether the auction reopened an issue, whether it was back-dated, and the original issue date |
| `inflation_index_security`, `floating_rate`, `int_payment_frequency` | the kind of security and its interest frequency |

## 2. Refusals

A file that breaks a rule of section 1 is refused with one line and exit code 2. Nothing is written. The line
reads:

```
<file name> line <n>: <message>
```

`<file name>` is the file's name without its folder. Line 0 means a whole-file refusal:

- the file is larger than the size limit;
- the path is a symbolic link;
- the path is not a regular file;
- the file starts with a byte order mark;
- the file holds a carriage return;
- the file holds a byte above 127.

The reader opens only regular files that are not symbolic links (`LinkOption.NOFOLLOW_LINKS`). Only the last name
of the path is checked: folders on the path are followed, linked folders included. A path given to `check` is opened
as given, so a network path is read over the network. The file name in a refusal is shown as a field value is, with
any character outside printable ASCII written as `?`. Every other refusal names the line it found:

- an empty file, or a line 1 that is not exactly the header: line 1;
- a last line with no line feed after it: that line;
- more than 5,000 data rows: the first line past the limit;
- a line without exactly 19 fields, an empty field or a field longer than 32 characters;
- a date that is not ISO `yyyy-mm-dd` or not a real calendar date;
- a decimal that breaks the decimal rule, or a `price_per100` with more than six decimal places;
- `null` in a field that does not allow it;
- a value outside its allowed values, or a `security_term` that does not match its pattern;
- a broken order check;
- a key already used by an earlier line: the later line.

## 3. Case files, `cases/<name>/`

Each case folder holds `inputs.txt` and `expected.txt`; `cases/II.D/` also holds `trace.txt` (section 4). Their
figures are transcribed from the regulation's printed examples and tables or, where the regulation prints none,
computed by the oracle step's own program; every file cites its section in a `#` comment. `cases/NOTES.md` says where
each expected line comes from, `printed` or `computed`, and defines, for each case, which keys it uses.
`cases/oracle/` is not a case folder: it holds that program, `oracle.py`, and its output, `oracle-output.txt`, kept as
evidence. Nothing in the build, the tests or the demo runs the program, and every listing of case folders skips the
folder named `oracle`.

- ASCII, LF line endings, a final LF.
- A line holds one or more `key value` pairs, separated by single spaces. A value holds no space. A line starting with
  `#` is a comment, and a blank line is ignored.
- `inputs.txt` holds the figures a case starts from; `expected.txt` holds the figures to be reproduced. An expected
  line may also carry the inputs it is about, as in `start <date> end <date> days <d>`; the golden test then reads
  those inputs from the line itself. Where every expected line carries its own inputs, `inputs.txt` holds comments
  only.
- Dates are written ISO `yyyy-mm-dd`.
- Decimals are written exactly as the regulation prints them, with a leading `0` before a bare point (`.367403` is
  written `0.367403`). A rate printed as a fraction of a percent is written as its exact decimal (6 3/4 is `6.75`).
- An expected line may end with `agree <k>`: the regulation computed that figure from values it had already rounded,
  so it is asserted at k places, fewer than it prints. The golden test asserts that the exact value, rounded half up
  to k places, equals the printed value rounded half up to k places. A line without `agree` is asserted at the places
  printed. A final price or accrued interest figure never carries `agree`.

The keys:

| Key | Meaning |
|---|---|
| `coupon` | C, the coupon per 100 a year |
| `rate` | an interest rate in percent a year, as in a Table 2 row |
| `yield` | i, the yield as a decimal |
| `dated`, `issue`, `maturity` | the dated date, the issue date and the maturity date |
| `prev`, `next` | the coupon date on or before the issue date, and the first coupon date after it |
| `start`, `end` | the first and last date of a period |
| `days` | the days of a period, counted from, but not including, its start, to and including its end |
| `r`, `s`, `n` | as in `MODEL.md` section 3 |
| `v` | v = 1 / (1 + i/2) |
| `vn`, `an` | v^n and a_n |
| `accrued` | A, the interest accrued per 100 in the price formula |
| `factor` | 1 + (r/s)(i/2) |
| `rhs` | the right side of the price formula |
| `p_plus_a` | (P + A) |
| `price` | P, the price per 100 |
| `decimal` | a daily interest decimal on $1,000, nine places |
| `product` | a daily interest decimal multiplied by its days |
| `sum` | the sum of the products |
| `ai_exact` | accrued interest per $1,000 in the exact order, five places |
| `ai_daily` | accrued interest per $1,000 in the nine-place daily decimal order, five places |
| `agree` | the places at which the line is asserted, as above |

`cases/II.B/` and `cases/II.C/` are kept for practice only: this repo implements neither formula, and no golden test
reads them.

## 4. The trace layout

One record's calculation, printed by the `demo` and `sample` commands, and in its `example` form by `example II.D`.
Placeholders are in angle brackets:

```
<term> <note|bond>, <new issue|reopening>, auctioned <date>, issued <date>, due <date>
  C     coupon per 100, a year                      <coupon as published>
  i     high yield, as a decimal                    <yield / 100>
  r     days, issue date to next coupon             <r>   <issue date> to <next coupon>
  s     days in that half-year                      <s>   <previous coupon> to <next coupon>
  n     full half-years after the next coupon       <n>
  v^n   1 / (1 + i/2)^n                             <10 places>   (10 places)
  a_n   (1 - v^n) / (i/2)                           <10 places>   (10 places)
  A     interest accrued per 100, ((s - r)/s)(C/2)  <10 places>   (10 places)
        rounded to 6 places                         <6 places>
  P+A   (C/2 + (C/2)a_n + 100v^n)/(1 + (r/s)(i/2))  <10 places>   (10 places)
        rounded to 6 places                         <6 places>
  P     price, rounded once: (P+A) - A, 6 places    <6 places>   published <as published>   same|differs
  P     price, (P+A) and A rounded first            <6 places>   published <as published>   same|differs
        accrued interest per $1,000, <order>        <5 places>   published <5 places>      same|differs
```

Rules:

- **Lines.** 15 lines: the title, 13 calculation lines and the interest line. No line is longer than 100 characters,
  and no line ends in a space.
- **Columns.** Two spaces, the symbol padded to 6, the label padded to 44, then the value. A label longer than 44
  characters is not allowed: the printer refuses it, and never wraps or cuts one. For the last three lines, the
  computed value is padded to 13, then `published ` and the published value padded to 13, then `same` or `differs`.
- **Title line.** The security term, the security type in lower case, `new issue` or `reopening`, then the auction,
  issue and maturity dates, ISO `yyyy-mm-dd`.
- **Value formats.** C is printed as published. i is the published high yield with its decimal point moved two places
  to the left, so its digits stay as published. Every 10-place value is the exact value rounded half up to ten
  places, followed by three spaces and `(10 places)`; a value that ends sooner is padded with zeros, so a tie stays
  visible. Every value below 1 has a leading `0`.
- **Published values.** A published price is printed as published. A published accrued interest is printed with the
  zeros after the fifth decimal place removed (`ASSUMPTIONS.md` A9).
- **The interest line's `<order>`.** `exact` if the exact order matches, else `daily decimal` if the nine-place daily
  decimal order matches, else `exact`. With nothing published or printed, `exact`. `daily decimal` names the
  nine-place daily decimal order of `ASSUMPTIONS.md` A3(b); the short words keep the label inside its 44 columns.
- **The verdict word compares the way the class does.** From the six-place boundary on, both P lines compare at six
  places, the published price zero-padded. Before the boundary, the first P line prints ((P + A) - A) rounded half up
  to three places and compares at three places with the published price zero-padded to three, as `THREE_PLACE` does,
  and its label ends in `3 places` where the layout above shows `6 places`; the second P line prints its six-place
  value and the words `not used` in place of a verdict, because the worked-example order is not used before the
  boundary (A8).
- **A new issue** (A = 0) prints `0.0000000000` and `0.000000` on the A lines.
- **No published accrued interest** prints `published none`, and the verdict word is left out.

### The `example` form

`example II.D` prints the same 15 lines for the regulation's example II.D, read from `cases/II.D/inputs.txt`, with the
price the regulation prints read from `cases/II.D/expected.txt`:

- The title is `Worked example II.D: <C>% note, interest from <dated>, issued <issue>, due <maturity>`.
- The word `printed` takes the place of `published`.
- Each value line shows the figure at the places the regulation prints it: v^n and a_n to ten places, followed by
  three spaces and `(10 places)`; A and (P + A) to six places, followed by three spaces and `(6 places)`. Their
  "rounded to 6 places" lines repeat the six-place value.
- II.D prints no accrued interest per $1,000, so the last line shows the computed value and `printed none`.
- The command needs the keys `coupon`, `yield`, `dated`, `issue` and `maturity` in `inputs.txt` and `price` in
  `expected.txt`, and reads the price under the decimal rule of section 1: digits with one optional point, at most 20
  characters. A file with no line for one of those keys is refused at line 0, as in `inputs.txt line 0: no coupon
  line`. A value the example cannot use gives the one line `example: cases/II.D does not hold the figures the
  example needs`, which quotes nothing from the files. Both exit with code 2.

So every figure in `cases/II.D/trace.txt` is either printed in the regulation or computed by the oracle step's program
(`cases/NOTES.md` says which), and the output of `example II.D` equals that file byte for byte once carriage returns
are removed. `TraceGoldenTest` checks that, and checks each figure of that file against the figure this repo's code
gives, at the places the file shows it.
