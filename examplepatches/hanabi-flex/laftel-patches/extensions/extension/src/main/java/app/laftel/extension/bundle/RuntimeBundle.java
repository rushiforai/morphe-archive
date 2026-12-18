package app.laftel.extension.bundle;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.AssetFileDescriptor;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.ActivityTracker;
import app.laftel.extension.shared.Utils;

/**
 * Applies Hermes bundle edits at app start instead of at patch time, so they can be toggled.
 *
 * The APK keeps the embedded {@code assets/index.android.bundle} as built. When at least one
 * toggleable edit group is enabled, {@link #getPatchedBundlePath()} returns a patched copy in
 * {@code noBackupFilesDir/laftel-patches/}, and the patched
 * {@code ExpoReactHostDelegate.getJsBundleLoader()} loads it with
 * {@code JSBundleLoader.createFileLoader(path, "assets://index.android.bundle", true)}. Keeping the
 * {@code assets://} source URL makes JS resolve bundled images exactly as with the embedded bundle.
 *
 * Every edit is same-length, at an offset found at patch time (pattern occurs exactly once), and is
 * applied only when the bytes at that offset are still the original ones. Any problem falls back to
 * the embedded bundle.
 */
@SuppressWarnings("unused")
public final class RuntimeBundle {

    private static final String ASSET_NAME = "index.android.bundle";
    private static final String DIR_NAME = "laftel-patches";
    private static final String FILE_PREFIX = "bundle-";
    private static final String FILE_SUFFIX = ".hbc";
    private static final int FOOTER_LENGTH = 20; // SHA-1 of everything before it (HBC v74+).
    private static final byte[] HBC_MAGIC = {
            (byte) 0xC6, 0x1F, (byte) 0xBC, 0x03, (byte) 0xC1, 0x03, 0x19, 0x1F,
    };

    // Crash guard: if the app keeps dying soon after starting with a patched copy, fall back.
    private static final String PREF_FAILED_STARTS = "runtime_bundle.failed_starts";
    private static final int MAX_FAILED_STARTS = 3;
    /** A start counts as healthy once an activity has been resumed for this long. */
    private static final long HEALTHY_AFTER_MS = 3_000;

    /** One same-length edit of the embedded bundle. */
    public static final class Edit {
        public final String group;
        public final long offset;
        public final byte[] original;
        public final byte[] replacement;
        /** Optional data for the patch that registered the edit (see PatchSettings.customize). */
        public final String params;

        Edit(String group, long offset, byte[] original, byte[] replacement, String params) {
            this.group = group;
            this.offset = offset;
            this.original = original;
            this.replacement = replacement;
            this.params = params;
        }

        /** Same edit with other replacement bytes of the same length. */
        public Edit withReplacement(byte[] newReplacement) {
            if (newReplacement.length != original.length) {
                throw new IllegalArgumentException("Edit is not same-length: " + group + " @" + offset);
            }
            return new Edit(group, offset, original, newReplacement, params);
        }
    }

    private static final Object lock = new Object();
    private static boolean resolved;
    private static String resolvedPath;
    private static volatile List<String> activeGroups = Collections.emptyList();
    private static volatile boolean guardTripped;
    private static volatile String lastError;

    private RuntimeBundle() {
    }

    /**
     * Patch-time stub. The runtime bundle patch replaces the body with the edit spec:
     * one edit per line, {@code group|offset|originalHex|replacementHex[|params]}.
     */
    public static String getSpec() {
        return null;
    }

    /**
     * Injection point: start of {@code ExpoReactHostDelegate.getJsBundleLoader()}.
     * Runs on the React host background executor, before the bundle is loaded.
     *
     * @return absolute path of the patched copy to load, or null to load the embedded bundle.
     */
    public static String getPatchedBundlePath() {
        synchronized (lock) {
            // Decide once per process. Settings changes apply after a restart.
            if (resolved) return resolvedPath;
            resolved = true;
            try {
                resolvedPath = prepare();
            } catch (Throwable ex) {
                lastError = ex.toString();
                activeGroups = Collections.emptyList();
                resolvedPath = null;
                Utils.logException("Runtime bundle failed, loading the embedded bundle", ex);
            }
            return resolvedPath;
        }
    }

    /** Groups whose edits the running JS bundle contains. Empty when the embedded bundle runs. */
    public static List<String> getActiveGroups() {
        return activeGroups;
    }

    /** Groups that patches added to this APK, in spec order. */
    public static Set<String> getAvailableGroups() {
        Set<String> groups = new LinkedHashSet<>();
        for (Edit edit : parseSpec()) groups.add(edit.group);
        return groups;
    }

    /** True if the crash guard disabled the patched copy for this process. */
    public static boolean isGuardTripped() {
        return guardTripped;
    }

    public static String getLastError() {
        return lastError;
    }

    /** Clears the crash guard, for example after the user changes patch settings. */
    public static void resetCrashGuard() {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs != null) prefs.edit().putInt(PREF_FAILED_STARTS, 0).commit();
    }

    // ---- spec ----

    public static List<Edit> parseSpec() {
        String spec = getSpec();
        if (spec == null || spec.isEmpty()) return Collections.emptyList();
        List<Edit> edits = new ArrayList<>();
        for (String line : spec.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length != 4 && parts.length != 5) {
                throw new IllegalArgumentException("Bad spec line: " + line);
            }
            byte[] original = hexToBytes(parts[2]);
            byte[] replacement = hexToBytes(parts[3]);
            if (original.length != replacement.length || original.length == 0) {
                throw new IllegalArgumentException("Edit is not same-length: " + line);
            }
            String params = parts.length == 5 ? parts[4] : null;
            edits.add(new Edit(parts[0], Long.parseLong(parts[1]), original, replacement, params));
        }
        return edits;
    }

    // ---- preparation ----

    private static String prepare() throws Exception {
        List<Edit> all = parseSpec();
        if (all.isEmpty()) return null;

        // Read each group's settings once, so the cache key, the bytes and the active state agree.
        Map<String, String> variants = new TreeMap<>();
        Set<String> failed = new TreeSet<>(); // Groups that are off or whose settings failed.
        Map<String, List<Edit>> byGroup = new LinkedHashMap<>();
        for (Edit edit : all) {
            if (failed.contains(edit.group)) continue;
            if (!variants.containsKey(edit.group)) {
                if (!PatchSettings.isEnabled(edit.group)) {
                    failed.add(edit.group); // Not an error, just skipped.
                    continue;
                }
                variants.put(edit.group, PatchSettings.variant(edit.group));
            }
            try {
                List<Edit> list = byGroup.get(edit.group);
                if (list == null) byGroup.put(edit.group, list = new ArrayList<>());
                list.add(PatchSettings.customize(edit, variants.get(edit.group)));
            } catch (Throwable ex) {
                // One feature's bad settings must not turn off the others.
                Utils.logException("Runtime bundle group " + edit.group + " skipped", ex);
                failed.add(edit.group);
                variants.remove(edit.group);
                byGroup.remove(edit.group);
            }
        }
        Set<String> enabled = new TreeSet<>(byGroup.keySet());
        List<Edit> edits = new ArrayList<>();
        for (List<Edit> list : byGroup.values()) edits.addAll(list);
        variants.keySet().retainAll(enabled);
        Context context = Utils.getContext();
        if (context == null) return null;
        File dir = new File(context.getNoBackupFilesDir(), DIR_NAME);

        if (edits.isEmpty()) {
            Utils.logInfo("No runtime bundle edits enabled, loading the embedded bundle");
            deleteStale(dir, null);
            return null;
        }

        if (!passCrashGuard()) {
            guardTripped = true;
            Utils.logException("Patched bundle failed to start " + MAX_FAILED_STARTS
                    + " times in a row, loading the embedded bundle once", new IllegalStateException());
            deleteStale(dir, null);
            return null;
        }

        long length;
        try (AssetFileDescriptor fd = context.getAssets().openFd(ASSET_NAME)) {
            length = fd.getLength(); // Throws if the asset is compressed; the bundle is STORED.
        }
        byte[] footer = readAssetFooter(context, length);

        PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
        long versionCode = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        String key = sha1Hex((getSpec() + "\n" + enabled + "\n" + variants
                + "\n" + bytesToHex(footer) + "\n" + length + "\n" + versionCode + "\n"
                + info.lastUpdateTime).getBytes(StandardCharsets.UTF_8)).substring(0, 16);

        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Cannot create " + dir);
        File target = new File(dir, FILE_PREFIX + key + FILE_SUFFIX);

        if (target.isFile() && target.length() == length && isApplied(target, edits)) {
            Utils.logDebug("Using cached patched bundle " + target.getName());
        } else {
            long start = System.currentTimeMillis();
            build(context, length, target, edits);
            Utils.logInfo("Built patched bundle " + target.getName() + " in "
                    + (System.currentTimeMillis() - start) + " ms");
        }
        deleteStale(dir, target);

        activeGroups = Collections.unmodifiableList(new ArrayList<>(enabled));
        for (Map.Entry<String, String> entry : variants.entrySet()) {
            PatchSettings.markActive(entry.getKey(), entry.getValue());
        }
        Utils.logInfo("Loading patched bundle with " + enabled + " " + variants);
        return target.getAbsolutePath();
    }

    private static boolean passCrashGuard() {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return true;
        int failed = prefs.getInt(PREF_FAILED_STARTS, 0);
        if (failed >= MAX_FAILED_STARTS) {
            // Skip the patched copy for this start only. The next start tries it again
            // (the patch settings screen tells the user so).
            prefs.edit().putInt(PREF_FAILED_STARTS, 0).commit();
            return false;
        }
        prefs.edit().putInt(PREF_FAILED_STARTS, failed + 1).commit();
        // Count this start as healthy once an activity has been on screen for a moment.
        ActivityTracker.onFirstResume(activity -> new Handler(Looper.getMainLooper()).postDelayed(
                RuntimeBundle::resetCrashGuard, HEALTHY_AFTER_MS));
        return true;
    }

    private static byte[] readAssetFooter(Context context, long length) throws IOException {
        byte[] footer = new byte[FOOTER_LENGTH];
        try (InputStream in = context.getAssets().open(ASSET_NAME)) {
            skipFully(in, length - FOOTER_LENGTH);
            readFully(in, footer, 0, FOOTER_LENGTH);
        }
        return footer;
    }

    private static boolean isApplied(File file, List<Edit> edits) {
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            for (Edit edit : edits) {
                byte[] actual = new byte[edit.replacement.length];
                raf.seek(edit.offset);
                raf.readFully(actual);
                if (!Arrays.equals(actual, edit.replacement)) return false;
            }
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static void build(Context context, long length, File target, List<Edit> edits) throws Exception {
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        //noinspection ResultOfMethodCallIgnored
        tmp.delete();
        try {
            try (InputStream in = context.getAssets().open(ASSET_NAME);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                out.getFD().sync();
            }
            if (tmp.length() != length) {
                throw new IOException("Copied " + tmp.length() + " bytes, expected " + length);
            }

            try (RandomAccessFile raf = new RandomAccessFile(tmp, "rw")) {
                byte[] magic = new byte[HBC_MAGIC.length];
                raf.readFully(magic);
                if (!Arrays.equals(magic, HBC_MAGIC)) throw new IOException("Not a Hermes bytecode bundle");

                for (Edit edit : edits) {
                    if (edit.offset < 0 || edit.offset + edit.original.length > length - FOOTER_LENGTH) {
                        throw new IOException("Edit outside the bundle: " + edit.group + " @" + edit.offset);
                    }
                    byte[] actual = new byte[edit.original.length];
                    raf.seek(edit.offset);
                    raf.readFully(actual);
                    if (!Arrays.equals(actual, edit.original)) {
                        throw new IOException("Unexpected bundle bytes for " + edit.group + " @" + edit.offset);
                    }
                    raf.seek(edit.offset);
                    raf.write(edit.replacement);
                }

                // Recompute the footer: SHA-1 over [0, length - 20).
                MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
                byte[] buffer = new byte[64 * 1024];
                long remaining = length - FOOTER_LENGTH;
                raf.seek(0);
                while (remaining > 0) {
                    int read = raf.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                    if (read < 0) throw new IOException("Unexpected end of bundle");
                    sha1.update(buffer, 0, read);
                    remaining -= read;
                }
                raf.seek(length - FOOTER_LENGTH);
                raf.write(sha1.digest());
                raf.getFD().sync();
            }

            // Never overwrite a file Hermes may have mapped: write a new file and rename it.
            if (!tmp.renameTo(target)) throw new IOException("Cannot rename to " + target);
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    /** Deletes old patched copies; {@code keep} may be null to delete all of them. */
    private static void deleteStale(File dir, File keep) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            String name = file.getName();
            if (!file.equals(keep) && name.startsWith(FILE_PREFIX)) {
                // Unlinking is safe even if an old process still maps the file.
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
    }

    // ---- helpers ----

    private static void skipFully(InputStream in, long count) throws IOException {
        long left = count;
        byte[] scratch = null;
        while (left > 0) {
            long skipped = in.skip(left);
            if (skipped > 0) {
                left -= skipped;
                continue;
            }
            if (scratch == null) scratch = new byte[8192];
            int read = in.read(scratch, 0, (int) Math.min(scratch.length, left));
            if (read < 0) throw new IOException("Unexpected end of asset");
            left -= read;
        }
    }

    private static void readFully(InputStream in, byte[] buffer, int offset, int count) throws IOException {
        int done = 0;
        while (done < count) {
            int read = in.read(buffer, offset + done, count - done);
            if (read < 0) throw new IOException("Unexpected end of asset");
            done += read;
        }
    }

    static byte[] hexToBytes(String hex) {
        String clean = hex.replace(" ", "");
        if (clean.length() % 2 != 0) throw new IllegalArgumentException("Odd hex length: " + hex);
        byte[] out = new byte[clean.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(clean.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b & 0xFF));
        return sb.toString();
    }

    private static String sha1Hex(byte[] data) throws Exception {
        return bytesToHex(MessageDigest.getInstance("SHA-1").digest(data));
    }
}
