# oracle.py: written by a separate AI agent from the regulation's text and the model
# documents only, without sight of this repo's code. It is evidence for the expected
# figures under cases/. Nothing in the build, the tests, the demo or the workflow file
# runs it. It is not the tool. Python, standard library only: fractions and datetime.
# Run: python -I oracle.py (it reads no file and writes oracle-output.txt in the
# folder it is run from).
from fractions import Fraction
from datetime import date

LINES = ["# Output of oracle.py, written by the program itself."]
KEYS = "r s n v vn an accrued factor rhs p_plus_a price".split()


# ASSUMPTIONS A1: "normal rounding procedures" is read as half up, so a tie goes up. This
# is the model's reading; the regulation does not define the phrase. Whole-number
# arithmetic only, for x = n/d that is not negative.
def half_up(x, places):
    x = Fraction(x)
    if x < 0:
        raise SystemExit("half_up: a negative value was passed")
    n, d = x.numerator, x.denominator
    q = (2 * n * 10**places + d) // (2 * d)
    digits = str(q).rjust(places + 1, "0")
    if places == 0:
        return digits
    return digits[:-places] + "." + digits[-places:]


# Start-up checks of half_up on exact ties at five and six places (A1). A slip to
# half-to-even stops the run here, before anything is computed or written.
for got, want in ((half_up(Fraction(1000005, 1000000), 5), "1.00001"),
                  (half_up(Fraction(1000025, 1000000), 5), "1.00003"),
                  (half_up(Fraction(10000005, 10000000), 6), "1.000001"),
                  (half_up(Fraction(10000025, 10000000), 6), "1.000003"),
                  (half_up(Fraction(5, 1000000), 5), "0.00001"),
                  (half_up(Fraction(10000249, 10000000), 5), "1.00002")):
    if got != want:
        raise SystemExit("start-up check of half_up did not hold: " + got + " for " + want)


# The one output function (digits by A1). A computed figure comes as (value, places) and
# gets its digits from half_up; a printed figure comes as the quoted string it was entered
# as; a date is written ISO; keys and tags are plain words.
def emit(*parts):
    words = []
    for p in parts:
        if type(p) is tuple:
            v, places = p
            if not (type(v) is int or type(v) is Fraction):
                raise SystemExit("emit: a computed figure is neither an int nor a Fraction")
            words.append(half_up(v, places))
        elif type(p) is date:
            words.append(p.isoformat())
        elif type(p) is str:
            words.append(p)
        else:
            raise SystemExit("emit: a part of an unknown kind was passed")
    LINES.append(" ".join(words))


# A1: half a unit in the last printed place of a printed figure that is not the exact
# value, and nothing where the figure as printed equals the exact value.
def half_unit(printed, exact):
    if Fraction(printed) == exact:
        return Fraction(0)
    return Fraction(1, 2 * 10**len(printed.partition(".")[2]))


# A1: the distance from x to the nearest tie between two neighbours at these places.
def boundary(x, places):
    return Fraction(1, 2 * 10**places) - abs(x - Fraction(half_up(x, places)))


# Appendix B figures as printed: one printed line, then one check line for each figure on
# it, with the program's value at the places printed (A1). Each figure comes as (key,
# print, exact value, bound). A bound is given where the regulation prints the figure as
# a sum, a difference or a quotient of printed figures that are not exact. The gap
# between the two values on the check line is set against it, and k is the largest count
# of places, not above the places printed, at which the bound is less than one unit. A
# final figure never carries the agree word.
def printed_line(case, carried, figures, final=False):
    words, checks = list(carried), []
    for key, pr, exact, bound in figures:
        places = len(pr.partition(".")[2])
        own = half_up(exact, places)
        words += [key, pr]
        if bound:
            k = places
            while k > 0 and bound >= Fraction(1, 10**k):
                k -= 1
            gap = abs(Fraction(own) - Fraction(pr))
            if k < places and not final:
                words += ["agree", (k, 0)]
            verdict = ["gap", (gap, 15), "bound", (bound, 15), "agree", (k, 0),
                       "within" if gap <= bound else "over"]
        else:
            verdict = ["same" if own == pr else "differs"]
        checks.append([case, "check", key, "program", (exact, places), "printed", pr] + verdict)
    emit(case, "printed", *words)
    for c in checks:
        emit(*c)


# A4: the last day of month m of year y.
def month_end(y, m):
    return date.fromordinal(date(y + m // 12, m % 12 + 1, 1).toordinal() - 1)


# A4 and II, Definitions: the coupon frequency date k half-years before the maturity date.
# A month-end maturity gives month ends; any other gives the maturity's day of the month,
# or the month's last day when the month is shorter.
def coupon_date(maturity, k):
    idx = maturity.year * 12 + maturity.month - 1 - 6 * k
    last = month_end(idx // 12, idx % 12 + 1)
    if maturity == month_end(maturity.year, maturity.month) or maturity.day > last.day:
        return last
    return date(last.year, last.month, maturity.day)


# A5 and I.A.3: days from, but not including, the first date, to and including the second.
def days(a, b):
    return b.toordinal() - a.toordinal()


# A5 and II, Definitions: prev, next, r, s and n for an issue date and a maturity date.
def schedule(issue, maturity):
    if not issue < maturity:
        raise SystemExit("schedule: the issue date is not before the maturity date")
    k = 0
    while coupon_date(maturity, k + 1) > issue:
        k += 1
    prev, nxt = coupon_date(maturity, k + 1), coupon_date(maturity, k)
    return prev, nxt, days(issue, nxt), days(prev, nxt), k


# II, Definitions, and II.D, which is II.A when r = s (MODEL section 4): every figure
# exact, in the order of KEYS. a_n is the summation v + v^2 + ... + v^n of the special
# case, which also serves i = 0 (A7).
def price_figures(C, i, r, s, n):
    v = 1 / (1 + i / 2)
    vn = v**n
    an = sum(v**k for k in range(1, n + 1))
    if i != 0 and an != (1 - vn) / (i / 2):
        raise SystemExit("price_figures: the summation and the closed form of a_n differ")
    accrued = Fraction(s - r, s) * C / 2
    factor = 1 + Fraction(r, s) * i / 2
    rhs = C / 2 + C / 2 * an + 100 * vn
    return [r, s, n, v, vn, an, accrued, factor, rhs, rhs / factor, rhs / factor - accrued]


# II.A and II.D, the worked examples: each printed figure against the exact one. The
# bounds follow the steps as the regulation prints them: a_n is a quotient on the printed
# v^n; the right side is a sum on the printed a_n and v^n; then comes a quotient on the
# printed right side and factor; in II.D, P is the difference of the printed (P + A) and
# A. The half units are carried through these steps at the program's exact values.
def price_case(case, C, i, dated, issue, maturity, pr):
    C, i = Fraction(C), Fraction(i)
    prev, nxt, r, s, n = schedule(issue, maturity)
    if dated != prev:
        raise SystemExit(case + ": the dated date is not the coupon date on or before the issue")
    ex = dict(zip(KEYS, price_figures(C, i, r, s, n)))
    h = {key: half_unit(pr[key], ex[key]) for key in pr}
    quotient = (ex["rhs"] + h["rhs"]) / (ex["factor"] - h["factor"]) - ex["rhs"] / ex["factor"]
    bound = {"an": h["vn"] / (i / 2), "rhs": C / 2 * h["an"] + 100 * h["vn"], "price": quotient}
    if "p_plus_a" in pr:
        bound["p_plus_a"], bound["price"] = quotient, h["p_plus_a"] + h["accrued"]
    elif r != s:
        raise SystemExit(case + ": II.A needs an issue date that is a coupon date")
    for key in KEYS:
        if key in pr:
            printed_line(case, [], [(key, pr[key], ex[key], bound.get(key))], key == "price")
    return ex


# I.D.1 to I.D.3 and A3: the accrual period, from the dated date to the issue date, split
# at the coupon dates of A4. Each part holds the half-year's start, end and days, then
# the start, end and days of the accrual inside it.
def interest(dated, issue, maturity):
    parts, k = [], schedule(issue, maturity)[4]
    while True:
        a, b = coupon_date(maturity, k + 1), coupon_date(maturity, k)
        lo, hi = max(a, dated), min(b, issue)
        if lo < hi:
            parts.insert(0, (a, b, days(a, b), lo, hi, days(lo, hi)))
        if a <= dated:
            return parts
        k += 1


# A3(a), I.D.2 and I.D.4: the exact order per $1,000, summed exact. It is rounded once,
# to five places, when it is written.
def exact_order(C, parts):
    return sum(C / 2 * 10 * Fraction(p[5], p[2]) for p in parts)


# A3(b) and I.A.2, Table 2: the daily decimal on $1,000, rounded half up to nine places.
def daily_decimal(C, half_days):
    return Fraction(half_up(C / 2 * 10 / half_days, 9))


# A3(b) and the I.D examples: each nine-place daily decimal times its days, summed exact.
def daily_order(C, parts):
    return sum(daily_decimal(C, p[2]) * p[5] for p in parts)


# I.D, examples (1) and (2). Each entry of halves holds, as printed: the half-year's start
# and end, the accrual's start and end, the half-year's days, its decimal, the accrual's
# days and the product. The decimal, the products, their sum and the five-place figure
# are the nine-place daily decimal order of A3(b); the exact order of A3(a) is computed.
def interest_case(case, C, dated, issue, maturity, halves, total, five):
    C = Fraction(C)
    parts = interest(dated, issue, maturity)
    if [p[:2] + p[3:5] for p in parts] != [h[:4] for h in halves]:
        raise SystemExit(case + ": the split of the accrual period is not the one entered")
    for p, h in zip(parts, halves):
        printed_line(case, ["start", h[0], "end", h[1]],
                     [("days", h[4], p[2], None), ("decimal", h[5], C / 2 * 10 / p[2], None)])
        printed_line(case, ["start", h[2], "end", h[3]],
                     [("days", h[6], p[5], None),
                      ("product", h[7], daily_decimal(C, p[2]) * p[5], None)])
    if total:
        printed_line(case, [], [("sum", total, daily_order(C, parts), None)])
    printed_line(case, [], [("ai_daily", five, daily_order(C, parts), None)], True)
    emit(case, "computed", "ai_exact", (exact_order(C, parts), 5))


# I.A.2, Table 1, as printed. Rows: January to July down to December to June. Columns:
# the 1st or 15th in a regular year and in a leap year, then the last days in a regular
# year and in a leap year.
T1 = (("181", "182", "181", "182"), ("181", "182", "184", "184"), ("184", "184", "183", "183"),
      ("183", "183", "184", "184"), ("184", "184", "183", "183"), ("183", "183", "184", "184"),
      ("184", "184", "184", "184"), ("184", "184", "181", "182"), ("181", "182", "182", "183"),
      ("182", "183", "181", "182"), ("181", "182", "182", "183"), ("182", "183", "181", "182"))
# The dates chosen for each cell: the 15th for the first two columns and the month's last
# day for the other two. The period ends in 1990 (a regular year) or in 1992 (a leap
# year); a period that crosses a year end starts in the year before. The schedule of A4,
# built from a maturity on the end date, must give the start date back.
for m in range(12):
    for col in range(4):
        y2 = 1990 + 2 * (col % 2)
        y1 = y2 if m < 6 else y2 - 1
        m2 = (m + 6) % 12 + 1
        start = date(y1, m + 1, 15) if col < 2 else month_end(y1, m + 1)
        end = date(y2, m2, 15) if col < 2 else month_end(y2, m2)
        if schedule(date.fromordinal(end.toordinal() - 1), end)[:2] != (start, end):
            raise SystemExit("table1: the chosen dates are not two consecutive coupon dates")
        printed_line("table1", ["start", start, "end", end],
                     [("days", T1[m][col], days(start, end), None)])

# I.A.2, Table 2, as printed: the rows for 1/8 (the first), 6 3/4, 7 7/8, 8 3/8, 10 3/4
# and 20 (the last) percent, each rate entered as its exact decimal; the columns are the
# half-years of 184, 183, 182 and 181 days.
T2 = (("0.125", "0.003396739", "0.003415301", "0.003434066", "0.003453039"),
      ("6.75", "0.183423913", "0.184426230", "0.185439560", "0.186464088"),
      ("7.875", "0.213994565", "0.215163934", "0.216346154", "0.217541436"),
      ("8.375", "0.227581522", "0.228825137", "0.230082418", "0.231353591"),
      ("10.75", "0.292119565", "0.293715847", "0.295329670", "0.296961326"),
      ("20", "0.543478261", "0.546448087", "0.549450549", "0.552486188"))
for row in T2:
    for half, pr in zip(("184", "183", "182", "181"), row[1:]):
        printed_line("table2", ["rate", row[0], "days", half],
                     [("decimal", pr, Fraction(row[0]) / 2 * 10 / int(half), None)])
# The line named in cases/NOTES.md as showing rounding, not cutting, at nine places: the
# 20 percent row, 184 days. The tenth decimal digit of its exact value must be 5 or more.
x = Fraction("20") / 2 * 10 / 184
if x.numerator * 10**10 // x.denominator % 10 < 5:
    raise SystemExit("table2: the named line does not show rounding at nine places")

# I.D, example (1), as printed. The maturity date is read from the term (a 5-year note of
# May 15, 2000); the example prints only the coupon dates of May 15 and November 15.
interest_case("I.D-1", "6.75", date(2000, 5, 15), date(2000, 8, 15), date(2005, 5, 15),
              [(date(2000, 5, 15), date(2000, 11, 15), date(2000, 5, 15), date(2000, 8, 15),
                "184", "0.183423913", "92", "16.874999996")], None, "16.87500")
# I.D, example (2), as printed. The maturity date is read from the term (a 20-year 1-month
# bond of July 2, 1985); the example prints only the coupon dates of February 15 and
# August 15.
interest_case("I.D-2", "10.75", date(1985, 7, 2), date(1985, 11, 4), date(2005, 8, 15),
              [(date(1985, 2, 15), date(1985, 8, 15), date(1985, 7, 2), date(1985, 8, 15),
                "181", "0.296961326", "44", "13.066298344"),
               (date(1985, 8, 15), date(1986, 2, 15), date(1985, 8, 15), date(1985, 11, 4),
                "184", "0.292119565", "81", "23.661684765")], "36.727983109", "36.72798")

# II.A, Example, Definitions and Resolution, as printed. No dated date is printed; the
# issue date, a coupon frequency date, is taken as the dated date.
price_case("II.A", "8.75", "0.0884", date(1990, 5, 15), date(1990, 5, 15), date(2020, 5, 15),
           dict(zip("r s n vn an factor rhs price".split(),
                    ("184", "184", "59", "0.0779403508", "20.8610780353", "1.0442",
                     "103.4362514884", "99.057893"))))

# II.D, Example, Definitions and Resolution, as printed.
DD = (date(1985, 11, 15), date(1985, 11, 29), date(1995, 11, 15))
D = price_case("II.D", "9.50", "0.0954", DD[0], DD[1], DD[2],
               dict(zip("r s n vn an accrued factor rhs p_plus_a price".split(),
                        ("167", "181", "19", "0.4125703996", "12.3150859630", "0.367403",
                         "1.044010497", "104.5036982843", "100.098321", "99.730918"))))
# The two figures of cases/II.D/trace.txt that II.D does not print: P rounded once, at six
# places (II, Definitions, the definition of P), and the accrued interest per $1,000 in
# the exact order of A3(a), at five. Each comes with its distance from the nearest tie.
# Both are computed from the exact inputs above, so no bound of a printed figure enters.
ai = exact_order(Fraction("9.50"), interest(DD[0], DD[1], DD[2]))
for key, x, places in (("price_once", D["price"], 6), ("ai_exact", ai, 5)):
    emit("II.D", "trace", key, (x, places), "boundary", (boundary(x, places), 15))

# month-end: cases of this program's own under A4 and A5; no printed figure stands behind
# them. Each row is a maturity date and one of its coupon dates; the issue dates are that
# coupon date, one day after it and one day before it.
ME = ((date(2031, 1, 31), date(2028, 7, 31)), (date(2031, 2, 28), date(2028, 2, 29)),
      (date(2032, 2, 29), date(2030, 2, 28)), (date(2030, 4, 30), date(2027, 10, 31)),
      (date(2030, 5, 31), date(2027, 11, 30)), (date(2030, 8, 31), date(2027, 8, 31)),
      (date(2030, 11, 30), date(2028, 5, 31)), (date(2030, 11, 15), date(2027, 5, 15)),
      (date(2030, 8, 30), date(2028, 2, 29)), (date(2032, 2, 28), date(2029, 8, 28)))
RSN = "r s n".split()
for maturity, c in ME:
    if schedule(c, maturity)[0] != c:
        raise SystemExit("month-end: a date entered as a coupon date is not one")
    for issue in (c, date.fromordinal(c.toordinal() + 1), date.fromordinal(c.toordinal() - 1)):
        prev, nxt, r, s, n = schedule(issue, maturity)
        emit("month-end", "computed", "issue", issue, "maturity", maturity, "prev", prev,
             "next", nxt, RSN[0], (r, 0), RSN[1], (s, 0), RSN[2], (n, 0))

# i-zero: a case of this program's own under A7 and II, Definitions, special case; no
# printed figure stands behind it. C is four and a quarter, i = 0, the issue date is a
# coupon date and n = 3, so P comes from II.A with a_n by summation. Written at the
# places at which II prints figures of the same kind.
ZC, ZI, ZD, ZM = Fraction("4.25"), Fraction("0"), date(2001, 5, 15), date(2003, 5, 15)
prev, nxt, r, s, n = schedule(ZD, ZM)
zero = dict(zip(KEYS, price_figures(ZC, ZI, r, s, n)))
if not (prev == ZD and r == s and n == 3 and zero["an"] == n):
    raise SystemExit("i-zero: the case is not a three-period II.A case with a_n = n")
for key, places in zip("r s n v vn an factor rhs price".split(), (0, 0, 0, 10, 10, 10, 9, 10, 6)):
    emit("i-zero", "computed", key, (zero[key], places))

with open("oracle-output.txt", "w", encoding="ascii", newline="\n") as out:
    out.write("\n".join(LINES) + "\n")
