package auctions;

import auctions.check.Classifier;
import auctions.check.Outcome;
import auctions.data.AuctionCsvReader;
import auctions.data.InputException;
import auctions.report.Numbers;
import auctions.report.SampleOutput;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

/**
 * Command line entry point. The demo scripts compile it once into target/demo-classes and name the repo root in the
 * property auctions.root, so the data file is found from any folder, while a file given to check is found from the
 * folder the user is in. No command writes a file. Exit codes: 0 success, whatever the classes; 2 bad usage or an
 * input that is refused. The trace printer and the example and sample commands are not built (DECISIONS.md).
 */
public final class Main {

    static final String USAGE = "usage: [demo] | check [csv] | counts";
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
            if (command.equals("demo") && args.length <= 1) {
                String result = SampleOutput.result(SampleOutput.outcomes(root));
                out.print(result + "\n\n" + DISCLAIMER + "\nmore: check, counts\n");
                return 0;
            }
            if (command.equals("check") && args.length <= 2) {
                Path csv = args.length == 2 ? Path.of(args[1]) : root.resolve("data/auctions-fixed-rate.csv");
                List<Outcome> all = Classifier.classify(AuctionCsvReader.read(csv));
                out.print(Numbers.totals(all) + SampleOutput.result(all) + "\n");
                return 0;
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
            // run from another folder, with no source tree to count
            out.print(command + ": " + e.getMessage().replace('\\', '/') + " (run it from the repo root)\n");
            return 2;
        }
        out.print(USAGE + "\n");
        return 2;
    }
}
