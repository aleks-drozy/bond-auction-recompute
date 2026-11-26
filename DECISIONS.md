# Decisions: bond-auction-recompute

Non-obvious calls made while building this repo, with the date, written by the AI agents that built it.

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
