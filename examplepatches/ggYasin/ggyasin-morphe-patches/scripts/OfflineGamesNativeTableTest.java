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
            "3.17.1", "6ad6a9539d330128c69e6fd64472e656616b3e31bd089923249e0e9edf2097a1",
            "3.15.3", "8712fcd81e74bf32e35eaa147fddda4961a6cceb4f0ff86dc7ad4aa0996f469e",
            "3.14.1", "4f8b531d0240f7dcb6bd95708670610a629fb6eeae0537083ce71a3ed3a826e2");
        check(hash(patched).equals(expected.get(args[0])), "All production edits: " + hash(patched));
        apply(all, build.getEdits());
        check(Arrays.equals(patched, Files.readAllBytes(all)), "Repatch is byte-identical");
        List<NativeEdit> startup = build.getEdits().stream().filter(e -> e.getName().startsWith("LoaderView.")).toList();
        List<NativeEdit> ads = build.getEdits().stream().filter(e -> !startup.contains(e)).toList();
        check(startup.size() == 3 && ads.size() == 6, "Nine edits partition into three startup and six ad edits");
        for (String mode : List.of("ads", "startup")) {
            Path subset = output.resolve("libil2cpp-" + mode + ".so"); Files.write(subset, stock);
            List<NativeEdit> selected = mode.equals("ads") ? ads : startup;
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
