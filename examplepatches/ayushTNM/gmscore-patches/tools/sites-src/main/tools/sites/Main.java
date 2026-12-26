package tools.sites;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Read-only DEX identity inventory of the standard input (Ledger v1, Routing evidence).
 *
 * <pre>
 *   tools/sites scan APK          print what the scanner finds, as tab-separated records, to author the inventory
 *   tools/sites check APK SITES   rescan the input and verify the ledger SITES and the routing.md above its directory
 * </pre>
 *
 * Exit 0 on success, 1 on a ledger or input mismatch, 2 on bad arguments, 3 on an unreadable or unexpected input.
 */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        try {
            if (args.length == 2 && args[0].equals("scan")) {
                scan(Path.of(args[1]));
            } else if (args.length == 3 && args[0].equals("check")) {
                check(Path.of(args[1]), Path.of(args[2]));
            } else {
                System.err.println("usage: tools/sites scan APK | check APK SITES");
                System.exit(2);
            }
        } catch (Ledger.Invalid e) {
            System.err.println("sites: FAIL " + e.getMessage());
            System.exit(1);
        } catch (IOException | RuntimeException e) {
            System.err.println("sites: ERROR " + e);
            System.exit(3);
        }
    }

    /** The standard input only: its exact SHA-256 is the contract pin. */
    static Input standardInput(Path apk) throws IOException {
        Input input = Input.read(apk);
        if (!input.sha256.equals(Pins.INPUT_SHA256)) throw new Ledger.Invalid("binding", "APK is not the standard input");
        return input;
    }

    /** Any supported release, for listing its uses. */
    private static Input supportedInput(Path apk) throws IOException {
        Input input = Input.read(apk);
        if (!input.sha256.equals(Pins.INPUT_SHA256) && !input.sha256.equals(Pins.SCAN_SHA256)) throw new Ledger.Invalid("binding", "APK is not a supported input");
        return input;
    }

    private static void check(Path apk, Path sites) throws IOException {
        Input input = standardInput(apk);
        if (!Files.isRegularFile(sites, LinkOption.NOFOLLOW_LINKS)) throw new IOException("SITES is not a regular file");
        Path routingPath = sites.toAbsolutePath().getParent().resolveSibling("routing.md");
        if (!Files.isRegularFile(routingPath, LinkOption.NOFOLLOW_LINKS)) throw new IOException("routing.md is not a regular file above SITES");
        Ledger ledger = Ledger.parse(Files.readAllBytes(sites));
        String routing = new String(Files.readAllBytes(routingPath), StandardCharsets.UTF_8);
        Check.Summary summary = Check.run(input, ledger, routing);
        System.out.println("sites: OK input=" + input.sha256 + " sites=" + summary.sites() + " renames=" + summary.renames() + " observations=" + summary.observations()
                + " counts=" + summary.counts() + " domain=" + summary.domain() + " anchors=" + summary.anchors()
                + " preconditions=" + summary.preconditions() + " fingerprints=" + summary.fingerprints() + " cited=" + summary.cited());
    }

    private static void scan(Path apk) throws IOException {
        Input input = supportedInput(apk);
        Domain domain = Domain.of(input);
        Scan scan = Scan.of(input, domain);
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, String> pair : domain.targets.entrySet()) out.add("target\t" + pair.getKey() + "\t" + pair.getValue());
        for (String value : domain.values) out.add("domain\t" + value);
        for (Scan.Found f : scan.found) {
            out.add(String.join("\t", "site", f.dex(), f.cls(), f.member(), f.kind(), Integer.toString(f.ordinal()), f.locator(), f.before(), parts(f.parts())));
        }
        for (Scan.Related r : scan.related) {
            out.add(String.join("\t", "related", r.dex(), r.cls(), r.member(), r.locator(), r.sink(), String.valueOf(r.resolved()), parts(r.parts())));
        }
        scan.poolOnly.forEach((dex, pool) -> pool.forEach((value, why) -> out.add(String.join("\t", "pool", dex, value, why))));
        for (String line : out) System.out.println(line.replace("\n", "\\n"));
    }

    private static String parts(List<Scan.Part> parts) {
        return parts.stream().map(p -> p.source() + "@" + p.locator() + "=" + p.value()).collect(Collectors.joining(" + "));
    }
}
