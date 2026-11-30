# Numbers

Printed by the `counts` command. ReadmeBlocksTest fails the build when this file differs.

```text
Java lines (non-blank, non-comment, src/main, src/test and tools): 2635 in 49 files (cap 3350)
Drill headroom: 200 lines held back for practice drills
Size slack: 150 lines kept unused for later fixes
Build limit: 3150 lines (cap less drill headroom)
Stop line: 3000 lines (build limit less size slack)
Longest line: 120 characters at src/main/java/auctions/report/LineCounter.java:134 (limit 120)
Largest class: 163 lines in src/test/java/auctions/exact/FractionTest.java (limit 200)
```

The run on `data/auctions-fixed-rate.csv`, with the key of each record in a class other than the five commonest: its auction date, security term and issue date.

```text
Six-place boundary: 2004-09-29
Price per 100:
     8  NOT_PUBLISHED (not published)
     0  OUTSIDE_MODEL (outside the model)
  1346  ONCE (matches rounded once)
   174  WORKED_ORDER (matches only with the worked-example order)
     1  PUBLISHED_INTEREST (matches only with the published interest figure)
     0  DIFFERS (differs)
   164  THREE_PLACE (matches at three places, before six-place prices began)
     0  THREE_PLACE_DIFFERS (differs at three places)
Accrued interest per $1,000:
   990  BOTH_ORDERS (matches both orders)
     1  DAILY_DECIMAL_ONLY (matches only the nine-place daily decimal order)
     0  EXACT_ONLY (matches only the exact order)
     1  TIE_LOWER_NEIGHBOUR (matches neither; the exact value is a tie at five places and the published figure is the lower neighbour)
     0  NEITHER (matches neither)
   701  NOT_PUBLISHED_NONE_ACCRUED (not published; the model accrues none)
     0  NOT_PUBLISHED_BUT_ACCRUED (not published, though the model accrues some)
Key: DAILY_DECIMAL_ONLY 2026-10-21 19-Year 10-Month 2026-10-23
Key: NOT_PUBLISHED 1998-02-10 3-Year 1998-02-17
Key: NOT_PUBLISHED 1998-02-11 10-Year 1998-02-17
Key: NOT_PUBLISHED 1998-02-12 29-Year 9-Month 1998-02-17
Key: NOT_PUBLISHED 1998-05-12 3-Year 1998-05-15
Key: NOT_PUBLISHED 1998-05-13 10-Year 1998-05-15
Key: NOT_PUBLISHED 1998-08-12 9-Year 9-Month 1998-08-17
Key: NOT_PUBLISHED 1998-08-13 30-Year 1998-08-17
Key: NOT_PUBLISHED 2026-10-21 19-Year 10-Month 2026-10-23
Key: PUBLISHED_INTEREST 2015-09-10 29-Year 11-Month 2015-09-15
Key: TIE_LOWER_NEIGHBOUR 2015-09-10 29-Year 11-Month 2015-09-15
```
