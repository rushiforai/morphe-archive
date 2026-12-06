import app.morphe.patcher.apk.ApkMerger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Merges a split bundle (.apkm, .apks or .xapk) into one APK with the desktop CLI's own merger,
 * called the way the CLI's patch command calls it before it patches.
 *
 * <p>morphe-desktop 1.17.0 merges a bundle into {@code <name>-merged.apk} beside its output,
 * patches that and deletes it on the way out, so nothing the scripts could compare a patched APK
 * with was left behind: the resource check fell back to base.apk, which lacks every resource the
 * splits carry, and the receipt read its manifest baseline off base.apk too. The scripts merge
 * first now and hand the CLI the merged APK, which it patches as it is, so the table and manifest
 * the patched APK was rebuilt from are a file they hold.
 *
 * <p>The call is the CLI's own (PatchEngine, desktop 2.6.3): {@code mergeBundle} on the bundle's
 * absolute path with no target device, which is what it passes unless --striplibs keeps exactly
 * one ABI (the scripts never pass it), and its default no-op step callback. mergeBundle merges into
 * {@code <name>-merged.apk} inside the work folder it is handed, validating the modules but not
 * the res folder, and pulls any OBB files out beside it. This moves the APK to the path asked for
 * and deletes the folder. Desktop 2.5.0 added mergeBundle and gave merge() a TargetDevice and a
 * step callback in place of its last flag, so the seven-argument merge() this used through 2.4.0
 * no longer compiles.
 *
 *   java -cp &lt;cli jar&gt; MergeSplits.java &lt;bundle&gt; &lt;merged.apk&gt;
 */
public final class MergeSplits {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("usage: MergeSplits <bundle> <merged.apk>");
            System.exit(2);
        }
        File bundle = new File(args[0]).getAbsoluteFile();
        File merged = new File(args[1]).getAbsoluteFile();
        if (!bundle.isFile()) {
            System.err.println("[merge] no bundle at " + bundle.getPath());
            System.exit(2);
        }
        File work = new File(merged.getParentFile(), merged.getName() + ".work");
        deleteTree(work.toPath());
        try {
            ApkMerger.MergedBundle result = new ApkMerger().mergeBundle(bundle, work, null, step -> kotlin.Unit.INSTANCE);
            File apk = result.getApk();
            // The merger answers with a path, so the file is the only evidence it worked.
            if (apk == null || !apk.isFile() || apk.length() == 0) {
                System.err.println("[merge] the merge of " + bundle.getName() + " wrote no APK in " + work.getPath());
                System.exit(1);
            }
            Files.move(apk.toPath(), merged.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            deleteTree(work.toPath());
        }
        if (!merged.isFile() || merged.length() == 0) {
            System.err.println("[merge] the merge of " + bundle.getName() + " wrote no APK at " + merged.getPath());
            System.exit(1);
        }
        System.out.println("[merge] " + bundle.getName() + " -> " + merged.getName() + ", " + merged.length() + " bytes");
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) return;
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : (Iterable<Path>) paths.sorted(Comparator.reverseOrder())::iterator) Files.delete(path);
        }
    }
}
