// Exercise the COMPILED production native validator, not a Python reimplementation.
// Compile against the built patches JAR and Morphe Desktop's all-JAR. Run with
// VERSION ORIGINAL_LIBIL2CPP_SO SCRATCH_OUTPUT_DIRECTORY. Never pass an input path
// as the output directory. Original inputs are read only.
import app.template.patches.offlinegames.NativeBuild;
import app.template.patches.offlinegames.NativeEdit;
import java.io.File;
import java.lang.reflect.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public final class OfflineGamesNativeTableTest {
    private static Method patch;
    private static NativeBuild build;
    private static void apply(Path file, List<NativeEdit> edits) throws Exception {
        try {
            patch.invoke(null, file.toFile(), build, edits);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception cause) throw cause;
            throw e;
        }
    }
    private static String hash(byte[] data) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
    }
    private static void check(boolean condition, String text) {
        if (!condition) throw new AssertionError(text);
        System.out.println("PASS " + text);
    }
    private static void rejects(Path path, byte[] input, String text) throws Exception {
        Files.write(path, input);
        try {
            apply(path, build.getEdits());
            throw new AssertionError("Accepted " + text);
        } catch (app.morphe.patcher.patch.PatchException expected) {
            check(Arrays.equals(Files.readAllBytes(path), input), "Rejects " + text + " without writing");
        }
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("VERSION ORIGINAL_LIBRARY OUTPUT_DIRECTORY");
        Path input = Path.of(args[1]).toRealPath();
        Path output = Files.createDirectories(Path.of(args[2])).toRealPath();
        if (output.equals(input.getParent())) throw new IllegalArgumentException("Keep output separate from original");
        try (var entries = Files.list(output)) {
            if (entries.findAny().isPresent()) throw new IllegalArgumentException("Output directory must be empty");
        }
        Class<?> table = Class.forName("app.template.patches.offlinegames.FingerprintsKt");
        Field builds = table.getDeclaredField("nativeBuilds"); builds.setAccessible(true);
        build = ((List<?>) builds.get(null)).stream().map(NativeBuild.class::cast)
            .filter(b -> b.getVersion().equals(args[0])).findFirst().orElseThrow();
        patch = table.getDeclaredMethod("patchIl2CppLibrary", File.class, NativeBuild.class, List.class);
        patch.setAccessible(true);
        byte[] stock = Files.readAllBytes(input);
        check(hash(stock).equals(build.getSha256()), "Verified original " + build.getVersion());
        Path all = output.resolve("libil2cpp-all.so");
        Files.write(all, stock); apply(all, build.getEdits());
        byte[] patched = Files.readAllBytes(all);
        Map<String, String> expected = Map.of(
            "3.17.1", "beacdf921f593d125eef8e655f367ce9c0a334e7b1bf3efc26fb81ea9d9a6138",
            "3.15.3", "5eb1547bb0582429be60c12488b07c2bc7aa1e5b9f79db1efba4e34e128cc69a",
            "3.14.1", "03945312e4de09443f912cce47814e27303fe246f061a0b77c4a717b6e028947");
        check(hash(patched).equals(expected.get(args[0])), "All production edits: " + hash(patched));
        apply(all, build.getEdits());
        check(Arrays.equals(patched, Files.readAllBytes(all)), "Repatch is byte-identical");
        List<NativeEdit> startup = build.getEdits().stream().filter(e -> e.getName().startsWith("LoaderView.")).toList();
        var saves = build.getEdits().stream().filter(e -> e.getName().startsWith("Jump.") ||
            e.getName().startsWith("MatchingNumbers.")).toList();
        var ads = build.getEdits().stream().filter(e -> !startup.contains(e) && !saves.contains(e)).toList();
        boolean latest = args[0].equals("3.17.1");
        check(startup.size() == (latest ? 4 : 3) && saves.size() == (latest ? 3 : 0) && ads.size() == 6,
            "Expected startup, Save me and ad groups");
        var click = ads.stream().filter(e -> e.getName().endsWith("OpenStorePage")).findFirst().orElseThrow();
        Path legacy = output.resolve("legacy.so");
        byte[] previous = stock.clone();
        System.arraycopy(click.getPrevious(), 0, previous, click.getOffset(), 4);
        Files.write(legacy, previous);
        apply(legacy, List.of(click));
        System.arraycopy(click.getReplacement(), 0, previous, click.getOffset(), 4);
        check(Arrays.equals(previous, Files.readAllBytes(legacy)), "Previous no-op handler upgrades to ClosePressed");
        for (var entry : Map.of("ads", ads, "startup", startup, "saves", saves).entrySet()) {
            var selected = entry.getValue();
            if (selected.isEmpty()) continue;
            String mode = entry.getKey();
            Path subset = output.resolve("libil2cpp-" + mode + ".so"); Files.write(subset, stock);
            apply(subset, selected);
            byte[] wanted = stock.clone();
            for (NativeEdit edit : selected) System.arraycopy(edit.getReplacement(), 0, wanted, edit.getOffset(), edit.getReplacement().length);
            check(Arrays.equals(wanted, Files.readAllBytes(subset)), mode + " alone changes exactly selected instructions");
            System.out.println("OUTPUT " + mode + " SHA-256 " + hash(wanted));
        }
        Path incremental = output.resolve("incremental.so"); Files.write(incremental, stock);
        for (NativeEdit edit : build.getEdits()) apply(incremental, List.of(edit));
        check(Arrays.equals(patched, Files.readAllBytes(incremental)), "Independent patch order composes to all edits");
        Path rejected = output.resolve("rejected.so");
        byte[] unknown = stock.clone(); unknown[0x100] ^= 1;
        rejects(rejected, unknown, "modification outside audited edits");
        byte[] badSite = stock.clone(); badSite[build.getEdits().get(0).getOffset()] ^= 1;
        rejects(rejected, badSite, "unknown instruction at audited site");
        rejects(rejected, Arrays.copyOf(stock, stock.length - 1), "wrong native size");
        check(Arrays.equals(stock, Files.readAllBytes(input)), "Original remains untouched");
    }
}
