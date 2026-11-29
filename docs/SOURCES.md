# Bond Auction Recompute: sources

Every outside source this repo uses, each read on 2026-11-26 and saved that day. Saved files are named here by their
source URL and their file name only. Only the CSV under `data/` is committed; the saved files are not.

This repo has no link to the US Treasury or its Fiscal Data service.

## 1. 31 CFR Part 356, Appendix B

- **Saved file:** `ecfr-31cfr356-treasury-auction-rules-incl-appendix-b.txt`.
- **URL:** https://www.ecfr.gov/api/renderer/v1/content/enhanced/current/title-31?part=356, the eCFR renderer's copy
  of the text of 31 CFR Part 356 in force when read.
- **Read on:** 2026-11-26.
- **Not the official edition:** eCFR is an editorial compilation, not the official legal edition of the Code of
  Federal Regulations.
- **Licence:** US federal regulation text. Under 17 U.S.C. 105, a work of the US Government has no US copyright; this
  is this repo's reading. The text is cited by section and quoted only in short phrases, and it is not committed
  whole.
- **Sections used:**
  - I.A.1, regular half-year payment periods and their examples;
  - I.A.2 with Table 1 (days in each half-year) and Table 2 (daily interest decimals on $1,000);
  - I.A.3, the day-count wording of its example;
  - I.D, accrued interest, with examples (1) and (2);
  - II, Definitions: P, C, i, n, r, s, v^n, a_n, the special case i = 0, and A;
  - II.A, a regular first interest payment period;
  - II.D, a reopening during a regular interest period and a new issue accruing interest from the coupon frequency
    date before its issue date;
  - II.B and II.C, transcribed into `cases/` for practice only; this repo implements neither formula.
- **Transcribed and computed:** the worked examples and tables are transcribed into `cases/`, each file citing its
  section. Figures the regulation does not print are computed by the oracle step's own program, a Python file kept
  with its output under `cases/oracle/` as evidence; nothing in the build, the tests or the demo runs it.

## 2. Fiscal Data auction records

- **Saved file:** `fiscaldata-auctions-notes-bonds-1998-2026.json.txt`.
- **URL:** the Fiscal Data API endpoint
  https://api.fiscaldata.treasury.gov/services/api/fiscal_service/v1/accounting/od/auctions_query with the filter
  `filter=security_type:in:(Note,Bond),auction_date:gte:1998-01-01`, `sort=auction_date` and `page[size]=10000`,
  and a `fields` parameter naming `cusip` and the 19 columns kept in the CSV. The saved file's header records the URL
  with the field list shortened.
- **Read on:** 2026-11-26.
- **Licence:** the Fiscal Data API documentation (https://fiscaldata.treasury.gov/api-documentation/, saved as
  `fiscaldata-api-documentation.txt`, section "License and Authorization") states: "The data is offered free, without
  restriction, and available to copy, adapt, redistribute, or otherwise use for non-commercial or commercial
  purposes." The Fiscal Data About Us page (https://fiscaldata.treasury.gov/about-us/, saved as
  `fiscaldata-about-us-licensing.txt`) has a Licensing section to the same end.
- **Field values:** the same documentation states that every field is returned as a string and a missing value as
  the string `null` (`FORMAT.md` section 1).

### The conversion

The saved file was converted to `data/auctions-fixed-rate.csv` once, outside this repo, before this repo's first commit:

- **Records kept:** those whose `inflation_index_security` and `floating_rate` are both `No`, the fixed-rate notes
  and bonds, in the saved order.
- **Column dropped:** `cusip`. CUSIP identifiers are licensed by a third party, not under the open licence above, so
  they are not committed.
- **Fields kept:** the other 19, in the saved order, as the header line. Every kept string is byte for byte as
  published, joined by commas with no quoting.
- **Bytes:** ASCII only, LF line endings and a final LF.

The converter's source is kept outside this repo.

The conversion printed these three lines, copied here from its output:

```
input sha256 f3a5001576e9886e3e21cb399cada715f2ae79bd79594dc585c2dd3576ccf06b
rows 1693
output sha256 bb2af6e7245650122e71ed330d8fb58c3effe2b75b259b3bf2ab8ce557c62b40
```

The input SHA-256 is the hash of the saved file, which is the API response preceded by a short text header recording
its URL and read date. It identifies that saved copy, not the raw API response, and a fresh download can differ,
because the publisher may correct or add records. The committed CSV's own hash and row count are what `DataFileTest`
checks.

## 3. This repo

MIT licence (`LICENSE`). It gives no investment advice and describes a dated copy of public auction results, read on
2026-11-26 and converted to CSV, not a live feed.
