package auctions;

import auctions.check.Classifier;
import auctions.check.Outcome;
import auctions.data.AuctionCsvReader;
import auctions.data.InputException;
import auctions.report.Numbers;
import auctions.report.SampleOutput;
import auctions.report.TracePrinter;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Command line entry point. The demo scripts compile it once into target/demo-classes and name the repo root in the
 * property auctions.root, so the data file and the case are found from any folder, while a file given to check is
 * found from the folder the user is in. No command writes a file. Exit codes: 0 success, whatever the classes; 2 with
 * one line for bad usage, a file that is refused, a file name that is not a valid path, a data file with no headline
 * record, case files the example cannot use, or counts run where there is no source tree.
 */
public final class Main {

    static final String USAGE = "usage: [demo] | check [csv] | example II.D | sample | counts";
    static final String DISCLAIMER = "No link to the US Treasury or its Fiscal Data service, and no investment advice."
            + " It reads a dated copy of public auction results, not a live feed.";

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, SampleOutput.ROOT, System.out);
        System.out.flush();
        if (code != 0) {
            System.exit(code);
        }
    }

    /** Runs one command on the repo at the given root and returns the exit code. */
    static int run(String[] args, Path root, PrintStream out) {
        String command = args.length == 0 ? "demo" : args[0];
        try {
            if ((command.equals("demo") || command.equals("sample")) && args.length <= 1) {
                // one read of the data file gives both the block and the sentence
                List<Outcome> all = SampleOutput.outcomes(root);
                out.print(SampleOutput.block(all) + "\n" + SampleOutput.result(all) + "\n");
                if (command.equals("demo")) {
                    out.print("\n" + DISCLAIMER + "\nmore: example II.D, check\n");
                }
                return 0;
            }
            if (command.equals("check") && args.length <= 2) {
                Path csv = args.length == 2 ? Path.of(args[1]) : root.resolve("data/auctions-fixed-rate.csv");
                List<Outcome> all = Classifier.classify(AuctionCsvReader.read(csv));
                out.print(Numbers.totals(all) + SampleOutput.result(all) + "\n");
                return 0;
            }
            // the one example is named here, so no path is ever made from the argument
            if (command.equals("example") && args.length == 2 && args[1].equals("II.D")) {
                try {
                    out.print(TracePrinter.example("II.D", root.resolve("cases/II.D")));
                    return 0;
                } catch (IllegalArgumentException | DateTimeException e) {
                    // a value the example cannot use; the message may quote the case file, so it is not printed
                    out.print("example: cases/II.D does not hold the figures the example needs\n");
                    return 2;
                }
            }
            if (command.equals("counts") && args.length == 1) {
                out.print(Numbers.page(root));
                return 0;
            }
        } catch (InputException e) {
            out.print(e.refusalLine() + "\n");
            return 2;
        } catch (InvalidPathException e) {
            // the name is not echoed, so the line stays printable ASCII
            out.print(command + ": the file name is not a valid path here\n");
            return 2;
        } catch (UncheckedIOException e) {
            // counts, run where there is no source tree; the message holds the folder's whole path, so is not printed
            out.print(command + ": cannot read Java sources under src and tools (run it from the repo root)\n");
            return 2;
        } catch (NoSuchElementException e) {
            // demo or sample, on a data file in which no record qualifies as the headline (Headline.pick)
            out.print(command + ": no record in this file qualifies for the headline\n");
            return 2;
        }
        out.print(USAGE + "\n");
        return 2;
    }
}
