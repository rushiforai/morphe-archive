package tools.audit;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Checks a patched APK without any patch code.
 *
 * <pre>
 *   tools/audit actions APK
 *   tools/audit changes INPUT OUTPUT                      prints every difference, see {@link Changes}
 *   tools/audit types INPUT OUTPUT                        prints new type problems, see {@link Types}
 *   tools/audit verify INPUT OUTPUT CHANGES MODE [base|full|huawei|alone]      MODE: jvm | manager | manager:&lt;abi&gt;
 * </pre>
 *
 * {@code verify} requires exactly the reviewed differences in CHANGES, and checks the archive, the resource table,
 * the guards and the startup profile. It reads MANAGER_SIGNER_SHA256 from the environment in the Manager modes.
 *
 * Exit status 0 when every assertion holds, 1 on a failed assertion (one {@code FAIL <check>: <detail>}
 * line on stderr), 2 on bad arguments, 3 on an infrastructure error.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        int status;
        try {
            status = run(args);
        } catch (AuditFailure failure) {
            System.err.println("FAIL " + failure.getMessage());
            status = 1;
        } catch (IOException | UncheckedIOException e) {
            System.err.println("ERROR infrastructure: " + e);
            status = 3;
        } catch (RuntimeException e) {
            System.err.println("ERROR internal: " + e);
            e.printStackTrace();
            status = 3;
        }
        System.exit(status);
    }

    static int run(String[] args) throws IOException {
        if (args.length == 2 && args[0].equals("actions")) {
            byte[] apk = Pins.readRegular(Path.of(args[1]));
            Pins.requireStandard(apk, "APK");
            Map<String, byte[]> entries = Apk.entries(apk, List.of(ResourceAudit.MANIFEST));
            List<String> actions = Actions.of(BinaryXml.read(ResourceAudit.MANIFEST, entries.get(ResourceAudit.MANIFEST)),
                    line -> System.err.println(line));
            for (String action : actions) System.out.println(action);
            return 0;
        }
        if ((args.length == 5 || args.length == 6) && args[0].equals("verify")) {
            PatchProfile profile = PatchProfile.parse(args.length == 5 ? "full" : args[5]);
            if (profile == null) {
                System.err.println("usage: patch profile is base, full, huawei or alone");
                return 2;
            }
            Mode mode = Mode.parse(args[4]);
            if (mode == null) {
                System.err.println("usage: MODE is jvm, manager or manager:<abi> with abi one of " + Mode.ABIS);
                return 2;
            }
            byte[] input = Pins.readRegular(Path.of(args[1]));
            Pins.requireStandard(input, "INPUT");
            List<String> reviewed = new String(Pins.readRegular(Path.of(args[3])), StandardCharsets.UTF_8).lines().toList();
            verify(input, Pins.readRegular(Path.of(args[2])), reviewed, mode, profile, System.getenv("MANAGER_SIGNER_SHA256"), System.out::println);
            System.out.println("PASS verify " + mode + " " + profile.name().toLowerCase(java.util.Locale.ROOT));
            return 0;
        }
        if (args.length == 3 && args[0].equals("changes")) {
            byte[] input = Pins.readRegular(Path.of(args[1]));
            Pins.requireStandard(input, "INPUT");
            Sides sides = new Sides(ZipArchive.read(input, "input"), ZipArchive.read(Pins.readRegular(Path.of(args[2])), "output"));
            var text = new StringBuilder();
            for (String line : sides.changes()) text.append(line).append('\n');
            System.out.write(text.toString().getBytes(StandardCharsets.UTF_8));
            System.out.flush();
            return 0;
        }
        if (args.length == 3 && args[0].equals("types")) {
            Pins.requireStandard(Pins.readRegular(Path.of(args[1])), "INPUT");
            Types.added(Path.of(args[1]).toFile(), Path.of(args[2]).toFile()).forEach(System.out::println);
            return 0;
        }
        System.err.println("usage: tools/audit actions APK | changes INPUT OUTPUT | types INPUT OUTPUT | verify INPUT OUTPUT CHANGES MODE [base|full|huawei|alone]");
        return 2;
    }

    /** Both archives with their decoded DEX files. */
    static final class Sides {
        final ZipArchive in;
        final ZipArchive out;
        final Map<String, DexModel> before;
        final Map<String, DexModel> after;

        Sides(ZipArchive in, ZipArchive out) {
            this.in = in;
            this.out = out;
            before = models(in);
            after = models(out);
        }

        List<String> changes() {
            return Changes.of(in, out, before, after);
        }

        private static Map<String, DexModel> models(ZipArchive archive) {
            Map<String, DexModel> models = new LinkedHashMap<>();
            for (int i = 1; archive.entries.containsKey(ArchiveAudit.dexName(i)); i++) {
                String name = ArchiveAudit.dexName(i);
                models.put(name, DexModel.read(name, archive.entries.get(name).data()));
            }
            return models;
        }
    }

    static void verify(byte[] inputBytes, byte[] outputBytes, List<String> reviewed, Mode mode, PatchProfile profile, String pin, Consumer<String> report) {
        ZipArchive in = ZipArchive.read(inputBytes, "input");
        ZipArchive out = ZipArchive.read(outputBytes, "output");
        ArchiveAudit.DexLayout layout = ArchiveAudit.check(in, out, mode, profile, pin, report);
        Sides sides = new Sides(in, out);
        List<String> expected = switch (profile) {
            case BASE -> Changes.withoutAccounts(reviewed);
            case FULL, ALONE -> reviewed;
            case HUAWEI -> Changes.withHuawei(reviewed);
        };
        Changes.check(expected, sides.changes());
        report.accept("changes: exactly the " + expected.size() + " reviewed lines");
        ResourceAudit.check(in, out, profile, report);
        ProfileAudit.check(side(in, List.copyOf(sides.before.keySet())), side(out, layout.output()), sides.before, sides.after,
                DexAudit.classes(sides.before), DexAudit.classes(sides.after), report);
    }

    static DexAudit.Side side(ZipArchive archive, List<String> names) {
        Map<String, byte[]> dex = new HashMap<>();
        for (String name : names) dex.put(name, archive.entries.get(name).data());
        return new DexAudit.Side(names, dex, data(archive, ArchiveAudit.PROFILE), data(archive, ArchiveAudit.PROFILE_METADATA),
                data(archive, ArchiveAudit.ART_PROFILE));
    }

    private static byte[] data(ZipArchive archive, String name) {
        ZipArchive.Entry e = archive.entries.get(name);
        return e == null ? null : e.data();
    }
}
