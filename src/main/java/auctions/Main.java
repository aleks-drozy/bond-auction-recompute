package auctions;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import auctions.report.Counts;

/**
 * Command line entry point. The demo scripts compile it once into target/demo-classes and name the repo root in the
 * property auctions.root; without that property the current folder is the repo root.
 */
public final class Main {

    static final String DEMO_LINE = "Bond Auction Recompute skeleton: build and demo wiring only.";
    static final String USAGE = "usage: [demo] | counts";
    static final Path ROOT = Path.of(System.getProperty("auctions.root", "")).normalize();

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, ROOT, System.out);
        System.out.flush();
        if (code != 0) {
            System.exit(code);
        }
    }

    /**
     * Runs one command on the repo at the given root and returns the exit code: 0 success, 2 bad usage or a source tree
     * that cannot be read.
     */
    static int run(String[] args, Path root, PrintStream out) {
        String command = args.length == 0 ? "demo" : args[0];
        if (command.equals("demo") && args.length <= 1) {
            out.println(DEMO_LINE);
            return 0;
        }
        if (command.equals("counts") && args.length == 1) {
            return counts(root, out);
        }
        out.println(USAGE);
        return 2;
    }

    private static int counts(Path root, PrintStream out) {
        try {
            out.print(Counts.block(root));
            return 0;
        } catch (UncheckedIOException e) {
            out.println("counts: " + e.getMessage().replace('\\', '/') + " (run it from the repo root)");
            return 2;
        }
    }
}
