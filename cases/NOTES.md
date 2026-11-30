# Notes on the case files

These files were written separately, from the regulation's text only (31 CFR Part 356, Appendix B,
sections I and II, in the saved copy read on 2026-11-26) and the model documents (`MODEL.md`,
`FORMAT.md`, `ASSUMPTIONS.md`). A figure the regulation prints is transcribed as printed. Every other
figure, and every check of a printed figure, comes from the program `oracle.py`; its output is
`oracle-output.txt`. Half up is assumption A1 of `ASSUMPTIONS.md`, not a rule the regulation states.

## 1. The line kinds of `oracle-output.txt`

- `<case> printed <expected line>`: a figure the regulation prints, as printed.
- `<case> computed <expected line>`: a figure the regulation does not print, from the program.
- `<case> check <key> program <value> printed <value> <verdict>`: the program's value for a printed
  figure, half up (A1) at the places printed. It follows the printed line it belongs to. The verdict
  is `same`, `differs`, or `gap <g> bound <b> agree <k> within` (or `over`).
- `II.D trace <name> <value> boundary <distance>`: the two figures of `II.D/trace.txt` that II.D does
  not print, each with its distance from the nearest tie at its places.

Every expected line of the eight cases other than `II.B` and `II.C` is the text after the tag of one
`printed` or `computed` line. The last run of the program ended without a message. Its output holds
no `differs` and no `over`.

## 2. Keys and sources, case by case

### table1

- `inputs.txt`: comments only. Each expected line carries `start` and `end` (inputs: the two dates
  chosen for the cell) and `days` (expected).
- All 48 lines: `printed`, I.A.2, Table 1. Output lines `table1 printed start ... end ... days ...`,
  each followed by a `table1 check days ...` line. All 48 check lines are `same`.
- A period that crosses a year end is judged leap by the year in which it ends, because only the
  February of that year lies inside the period. This covers the rows July to January down to
  December to June.
- The dates chosen: the 15th for the two "1st or 15th" columns, the last day of the month for the
  two last-day columns. A period ends in 1990 (regular) or in 1992 (leap); one that crosses a year
  end starts in 1989 or in 1991. The program stops unless the coupon schedule of A4, built from a
  maturity on the end date, gives the start date as the coupon date on or before (end - 1 day).

| Interest period | 15th, regular year | 15th, leap year | last days, regular year | last days, leap year |
|---|---|---|---|---|
| January to July | 181 printed | 182 printed | 181 printed | 182 printed |
| February to August | 181 printed | 182 printed | 184 printed | 184 printed |
| March to September | 184 printed | 184 printed | 183 printed | 183 printed |
| April to October | 183 printed | 183 printed | 184 printed | 184 printed |
| May to November | 184 printed | 184 printed | 183 printed | 183 printed |
| June to December | 183 printed | 183 printed | 184 printed | 184 printed |
| July to January | 184 printed | 184 printed | 184 printed | 184 printed |
| August to February | 184 printed | 184 printed | 181 printed | 182 printed |
| September to March | 181 printed | 182 printed | 182 printed | 183 printed |
| October to April | 182 printed | 183 printed | 181 printed | 182 printed |
| November to May | 181 printed | 182 printed | 182 printed | 183 printed |
| December to June | 182 printed | 183 printed | 181 printed | 182 printed |

### table2

- `inputs.txt`: comments only. Each expected line carries `rate` and `days` (inputs) and `decimal`
  (expected).
- All 24 lines: `printed`, I.A.2, Table 2: the rows for 1/8 (the first), 6 3/4, 7 7/8, 8 3/8, 10 3/4
  and 20 (the last) percent, in all four columns. Rates are written as exact decimals: 0.125, 6.75,
  7.875, 8.375, 10.75 and 20. Output lines `table2 printed rate ... days ... decimal ...`, each
  followed by a `table2 check decimal ...` line. All 24 check lines are `same`.
- The line that shows rounding rather than cutting at nine places is
  `rate 20 days 184 decimal 0.543478261`. The program stops unless the tenth decimal digit of the
  exact value of that line is 5 or more, and the check line of that line is `same`.

### I.D-1

- `inputs.txt`: `coupon`, `dated`, `issue`, `maturity`.
- `start 2000-05-15 end 2000-11-15 days 184 decimal 0.183423913`: `printed`, I.D, example (1): the
  half-year, its days and its daily decimal (also in I.A.2, Table 2). `start` and `end` are carried;
  `days` and `decimal` are expected.
- `start 2000-05-15 end 2000-08-15 days 92 product 16.874999996`: `printed`, I.D, example (1): the
  accrual period, its days and the product. `days` and `product` are expected.
- `ai_daily 16.87500`: `printed`, I.D, example (1).
- `ai_exact 16.87500`: `computed`, function `exact_order` on the split made by `interest`; output
  line `I.D-1 computed ai_exact 16.87500`. It rests on A3(a) and A1.

### I.D-2

- `inputs.txt`: `coupon`, `dated`, `issue`, `maturity`.
- `start 1985-02-15 end 1985-08-15 days 181 decimal 0.296961326` and
  `start 1985-08-15 end 1986-02-15 days 184 decimal 0.292119565`: `printed`, I.D, example (2): the two
  half-years, their days and their daily decimals. `days` and `decimal` are expected.
- `start 1985-07-02 end 1985-08-15 days 44 product 13.066298344` and
  `start 1985-08-15 end 1985-11-04 days 81 product 23.661684765`: `printed`, I.D, example (2): the
  accrual inside each half-year, its days and the product. `days` and `product` are expected.
- `sum 36.727983109` and `ai_daily 36.72798`: `printed`, I.D, example (2).
- `ai_exact 36.72798`: `computed`, function `exact_order` on the split made by `interest`; output
  line `I.D-2 computed ai_exact 36.72798`. It rests on A3(a) and A1.

### II.A

- `inputs.txt`: `coupon`, `yield`, `dated`, `issue`, `maturity`.
- `r 184`, `s 184`, `n 59`, `vn 0.0779403508`, `an 20.8610780353 agree 8`: `printed`, II.A,
  Definitions.
- `factor 1.0442`, `rhs 103.4362514884 agree 8`, `price 99.057893`: `printed`, II.A, Resolution,
  steps (2) and (4).

### II.D

- `inputs.txt`: `coupon`, `yield`, `dated`, `issue`, `maturity`.
- `r 167`, `s 181`, `n 19`, `vn 0.4125703996`, `an 12.3150859630 agree 8`, `accrued 0.367403`:
  `printed`, II.D, Definitions.
- `factor 1.044010497`, `rhs 104.5036982843 agree 8`, `p_plus_a 100.098321`, `price 99.730918`:
  `printed`, II.D, Resolution, steps (2), (4) and (6).
- `trace.txt`, figure by figure:
  - Lines 1 to 12 (the title, C, i, r, s, n, v^n, a_n, A with its repeat, P+A with its repeat):
    `printed`, II.D, Example, Definitions and Resolution. C, i and the dates are written as in
    `inputs.txt`. The dates on the r and s lines are the periods II.D prints beside r and s.
  - Line 13, the first value: `computed` (list 2 below). Its `printed 99.730918` is P of step (6);
    the two values are equal at six places, so the word is `same`.
  - Line 14: `printed`. Steps (5) and (6) of II.D print P as the six-place (P + A) less the
    six-place A.
  - Line 15, the value: `computed` (list 2 below). II.D prints no accrued interest per $1,000, so
    the line ends `printed none`.

### month-end

- `inputs.txt`: comments only. Each expected line carries `issue` and `maturity` (inputs) and
  `prev`, `next`, `r`, `s`, `n` (expected).
- All 30 lines: `computed`, function `schedule` (with `coupon_date`, `month_end` and `days`); output
  lines `month-end computed issue ... maturity ... prev ... next ... r ... s ... n ...`.
- No printed figure stands behind this case. `prev` and `next` rest on A4 (the coupon schedule, with
  its reading of month-end maturities, which is the model document's own). `r`, `s`, `n` and the
  day count rest on A5.
- Ten schedules: the eight maturities asked for (January 31, February 28 in a common year,
  February 29, April 30, May 31, August 31, November 30, a 15th) and two more under the second
  sentence of A4 (August 30, and February 28 in a leap year). Each has three issue dates: a coupon
  date, one day after it and one day before it.

### i-zero

- `inputs.txt`: `coupon`, `yield`, `dated`, `issue`, `maturity`. The case was made for this folder:
  C is 4.25, i is 0, the issue date is a coupon date and n is 3.
- `r 184`, `s 184`, `n 3`: `computed`, function `schedule`; output lines `i-zero computed r 184`,
  `i-zero computed s 184`, `i-zero computed n 3`. They rest on A4 and A5.
- `v 1.0000000000`, `vn 1.0000000000`, `an 3.0000000000`, `factor 1.000000000`,
  `rhs 108.5000000000`, `price 108.500000`: `computed`, function `price_figures`; output lines
  `i-zero computed <key> <value>`. No printed figure stands behind this case. It rests on A7 (with
  i = 0, a_n = n; the program takes a_n by summation, as II, Definitions, special case, says) and on
  II.A. The places written rest on A1.

### II.B and II.C

- Practice only. The repo implements neither formula, no test reads these cases, the program
  computes neither, and neither has a line in `oracle-output.txt`.
- `inputs.txt`: `coupon`, `yield`, `issue`, `maturity`. `expected.txt`: `n`, `r`, `s`, `vn`, `an`,
  `factor`, `rhs`, `price`; II.C also has `v`.
- Every line is `printed`: II.B and II.C, Definitions and Resolution. No line carries `agree`,
  because the program computes no bound for these two cases.

## 3. Open points decided

1. The gap on a check line. The gap is taken between the two values on the line: the program's
   value at the places printed, and the printed value. It is compared with the bound as exact
   fractions; both are written at 15 places.
2. The bound. For each printed figure that is not exact and that enters the step the regulation
   prints for a figure, half a unit in its last printed place is carried through that step (a sum,
   a difference or a quotient), taken at the program's exact values. A printed figure that equals
   its exact value adds nothing (the II.A factor, 1.0442). The steps, as printed in II.A and II.D:
   a_n is a quotient on the ten-place v^n; the right side is a sum on the ten-place a_n and v^n; P of
   II.A and (P + A) of II.D are the right side over the factor; P of II.D is (P + A) less A, both at
   six places. k is the largest whole number, not above the places printed, for which the bound is
   less than one unit in the k-th decimal place.
3. Final figures. `price` and `ai_daily` never carry `agree`. The check line of the II.D `price`
   shows `agree 5`; the expected line carries none and stands at its six printed places.
4. I.D and the two interest orders. The decimal, the products, their sum and the five-place figure
   of I.D belong to the nine-place daily decimal order of A3(b), in which the nine-place decimal is
   part of the order. The program computes them in that order, so their check lines are `same` or
   `differs` and no bound enters. `ai_exact` is the exact order of A3(a).
5. Maturity dates in I.D. Neither example prints a maturity date. `maturity` is read from the term:
   2005-05-15 (a 5-year note first issued on 2000-05-15) and 2005-08-15 (a 20-year 1-month bond
   first issued on 1985-07-02, with printed coupon dates of February 15 and August 15). The expected
   figures rest only on the coupon dates the examples print.
6. Dated date in II.A and i-zero. II.A prints no dated date. The issue date is a coupon frequency
   date and is written as `dated`. i-zero does the same.
7. Printed figures with no key. The three terms of the right side in step (1) of II.A, II.B, II.C
   and II.D have no key in `FORMAT.md` section 3 and are left out. The periods printed beside r and
   s are not written as `prev` and `next` lines; for II.D they stand on the r and s lines of
   `trace.txt`, and for II.B and II.C in a comment.
8. II.C prints v^n twice, at six places in the Definitions and at ten in the Resolution. Both are
   transcribed, as two `vn` lines.
9. i-zero. "A 3-period case" is read as n = 3. Its figures are written at the places at which II
   prints figures of the same kind: v, v^n, a_n and the right side at ten, the factor at nine, P at
   six. The yield is written `0`.
10. Rates. A Table 2 line uses `rate`; the I.D inputs use `coupon` for the same percent figure,
    because the two interest orders take C.
11. `trace.txt`. The title writes C as in `inputs.txt` (`9.50`), directly followed by `%`, and every
    date ISO.
12. Whole numbers (days, r, s, n and k) are written with no point.

## 4. The four lists

### List 1. Lines that carry `agree <k>`

| Case | Line | Rounded inputs, with section | Bound | Gap | k |
|---|---|---|---|---|---|
| II.A | `an 20.8610780353 agree 8` | v^n 0.0779403508 (II.A, Definitions) | 0.000000001131222 | 0.000000000000000 | 8 |
| II.A | `rhs 103.4362514884 agree 8` | a_n 20.8610780353 and v^n 0.0779403508 (II.A, Definitions and Resolution) | 0.000000005218750 | 0.000000000000000 | 8 |
| II.D | `an 12.3150859630 agree 8` | v^n 0.4125703996 (II.D, Definitions) | 0.000000001048218 | 0.000000000000000 | 8 |
| II.D | `rhs 104.5036982843 agree 8` | a_n 12.3150859630 and v^n 0.4125703996 (II.D, Definitions and Resolution) | 0.000000005237500 | 0.000000003600000 | 8 |

On the last of these the program's value is 104.5036982807 and the printed one 104.5036982843; the
gap is within the bound.

Three more check lines take the gap form, and their expected lines carry no `agree`:

| Case | Line | Rounded inputs, with section | Bound | Gap | k |
|---|---|---|---|---|---|
| II.A | `price 99.057893` | the right side 103.4362514884 (II.A, Resolution, steps (2) and (3)) | 0.000000000047884 | 0.000000000000000 | 6, the places printed; a final figure |
| II.D | `p_plus_a 100.098321` | the right side 104.5036982843 and the factor 1.044010497 (II.D, Resolution, steps (1) to (3)) | 0.000000047987219 | 0.000000000000000 | 6, the places printed |
| II.D | `price 99.730918` | (P + A) 100.098321 and A 0.367403 (II.D, Resolution, step (5)) | 0.000001000000000 | 0.000000000000000 | 5; a final figure, so no `agree` |

The verdict of all seven lines is `within`.

### List 2. The unprinted lines of `II.D/trace.txt`

- Line 13 (`price, rounded once`): 99.730918. Function `price_figures`, called by `price_case`: the
  exact (P + A) - A, written half up (A1) at six places. Output line
  `II.D trace price_once 99.730918 boundary 0.000000430932560`. Distance from the nearest tie at
  six places: 0.000000430932560.
- Line 15 (`accrued interest per $1,000`): 3.67403. Function `exact_order` on the split made by
  `interest`, written half up (A1) at five places. Output line
  `II.D trace ai_exact 3.67403 boundary 0.000001850828729`. Distance from the nearest tie at five
  places: 0.000001850828729.
- Both come from the exact inputs of `II.D/inputs.txt`. The program used no printed, rounded figure
  for either, so no bound is set against either distance.

### List 3. `II.D/trace.txt` against the trace layout of `FORMAT.md` section 4

- 15 lines: the title, 13 calculation lines and the interest line. Each line ends with LF and
  nothing follows the last LF. No line is longer than 100 characters and no line ends in a space.
- Columns: two spaces, the symbol padded to 6, the label padded to 44, then the value. On the last
  three lines the computed value is padded to 13; then come `printed ` and the printed value padded
  to 13, then the word `same`. The interest line ends `printed none`, with no verdict word.
- The `example` form: the title `Worked example II.D: ...`; `printed` in place of `published`; v^n
  and a_n at ten places, each followed by three spaces and `(10 places)`; A and (P + A) at six
  places, each followed by three spaces and `(6 places)`, with their "rounded to 6 places" lines
  repeating the six-place value. The order word on the interest line is `exact`, because nothing is
  printed.

### List 4. Readings of the regulation that differ from the model documents

none found
