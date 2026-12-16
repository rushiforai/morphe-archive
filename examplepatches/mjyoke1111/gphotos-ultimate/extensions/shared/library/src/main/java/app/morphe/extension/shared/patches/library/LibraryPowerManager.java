package app.morphe.extension.shared.patches.library;

import android.content.Context;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;

/**
 * Runtime manager for Library Power v1: stock-first toggle, strictly read-only MediaStore +
 * {@code gphotos*.db} audit + directory-cached Takeout sidecars, and atomic v1 manifest export.
 */
public final class LibraryPowerManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    public static final String PREF_KEY_ENABLED = "morphe_library_power_enabled";
    public static final int MAX_SCAN_ITEMS = LocalLibraryIndex.MAX_SCAN_ITEMS;

    private static final String EXPORTS_DIR = "morphe_exports";
    private static final String MANIFEST_PREFIX = "library_manifest_";
    private static final String MANIFEST_SUFFIX = ".json";
    private static final int MAX_CLOUD_INDEX_ROWS = 150_000;
    private static final int MAX_EXPORT_FILES = 10;
    private static final long MAX_SIDECAR_BYTES = 64L * 1024L;
    private static final long TEMP_PRUNE_AGE_MS = 60_000L;

    private LibraryPowerManager() {}

    public static final class ScanResult {
        public final List<LibraryDateParser.MediaRecord> records;
        public final LibraryDateParser.LibrarySummary summary;
        public final long scannedAtMs;
        public final String cloudLedgerDb;
        public final boolean truncated;
        public final String warning;

        public ScanResult(List<LibraryDateParser.MediaRecord> records,
                          LibraryDateParser.LibrarySummary summary,
                          long scannedAtMs,
                          String cloudLedgerDb,
                          boolean truncated,
                          String warning) {
            this.records = records != null
                    ? Collections.unmodifiableList(new ArrayList<>(records))
                    : Collections.emptyList();
            this.summary = summary != null ? summary : LibraryDateParser.summarize(this.records);
            this.scannedAtMs = scannedAtMs;
            this.cloudLedgerDb = cloudLedgerDb != null ? cloudLedgerDb : "Unavailable";
            this.truncated = truncated;
            this.warning = warning;
        }
    }

    public static boolean isEnabled(Context context) {
        return context != null && LocalLibraryIndex.morphePrefs(context).getBoolean(PREF_KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context != null) LocalLibraryIndex.morphePrefs(context).edit().putBoolean(PREF_KEY_ENABLED, enabled).apply();
    }

    public static String getSummary(Context context) {
        return isEnabled(context)
                ? "Smart filters, date-drift audit & v1 manifest export active"
                : "Off — stock Google Photos library";
    }

    @SuppressWarnings("deprecation")
    public static ScanResult scanLocalLibrary(Context context) {
        long now = System.currentTimeMillis();
        if (context == null) {
            return new ScanResult(Collections.emptyList(), LibraryDateParser.summarize(null),
                    now, "Unavailable", false, "Context unavailable");
        }
        Context appContext = context.getApplicationContext();
        LocalLibraryIndex.MediaScanOutput scan = LocalLibraryIndex.scanMediaStore(
                appContext, MediaStore.Files.FileColumns.DATE_ADDED + " DESC",
                false, false, true, MAX_SCAN_ITEMS);
        List<LocalLibraryIndex.LocalMediaRow> scanned = scan.items;

        LocalLibraryIndex.CloudIndex cloudIndex = buildReadOnlyCloudIndex(appContext, scanned);
        Map<String, Set<String>> sidecarDirCache = new HashMap<>();
        List<LibraryDateParser.MediaRecord> records = new ArrayList<>(scanned.size());
        for (LocalLibraryIndex.LocalMediaRow raw : scanned) {
            if (Thread.currentThread().isInterrupted()) break;
            LibraryDateParser.ParsedDate parsed = tryParseAdjacentTakeoutSidecar(raw.dataPath, sidecarDirCache);
            if (parsed == null) parsed = LibraryDateParser.parseFromFilename(raw.filename);
            boolean hasDrift = parsed != null && LibraryDateParser.hasDateDrift(raw.captureTimeMs, parsed.epochMs);
            records.add(new LibraryDateParser.MediaRecord(
                    raw.filename, raw.bucketName, raw.mimeType, raw.sizeBytes, raw.captureTimeMs,
                    cloudIndex.isMatched(raw, false, true), parsed, hasDrift));
        }
        return new ScanResult(records, LibraryDateParser.summarize(records), now,
                cloudIndex.primaryDb, scan.truncated, scan.warning);
    }

    private static LocalLibraryIndex.CloudIndex buildReadOnlyCloudIndex(
            Context context, List<LocalLibraryIndex.LocalMediaRow> scanned) {
        return LocalLibraryIndex.queryReadOnlyCloudIndex(
                context, scanned, true, MAX_CLOUD_INDEX_ROWS, "Unavailable");
    }

    public static File saveManifestToPrivateDir(Context context, List<LibraryDateParser.MediaRecord> records) {
        if (context == null) return null;
        File tmp = null;
        try {
            File dir = new File(context.getApplicationContext().getFilesDir(), EXPORTS_DIR);
            if (!dir.exists() && !dir.mkdirs()) return null;

            long now = System.currentTimeMillis();
            byte[] bytes = LibraryDateParser.exportManifestJson(records, now).getBytes(StandardCharsets.UTF_8);
            tmp = new File(dir, "." + MANIFEST_PREFIX + now + ".tmp");
            File target = new File(dir, MANIFEST_PREFIX + now + MANIFEST_SUFFIX);

            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(bytes);
                fos.flush();
                try { fos.getFD().sync(); } catch (Throwable ignored) {}
            }
            if (!tmp.renameTo(target)) {
                tmp.delete();
                return null;
            }
            tmp = null;
            LocalLibraryIndex.pruneFiles(dir, MANIFEST_PREFIX, MANIFEST_SUFFIX, MAX_EXPORT_FILES, TEMP_PRUNE_AGE_MS);
            return target;
        } catch (Throwable t) {
            if (tmp != null && tmp.exists()) tmp.delete();
            Logger.printException(() -> "LibraryPowerManager.saveManifestToPrivateDir failed", t);
            return null;
        }
    }

    private static LibraryDateParser.ParsedDate tryParseAdjacentTakeoutSidecar(
            String mediaPath, Map<String, Set<String>> sidecarDirCache) {
        if (mediaPath == null || mediaPath.isEmpty()) return null;
        File mediaFile = new File(mediaPath);
        File parentDir = mediaFile.getParentFile();
        if (parentDir == null) return null;

        String parentPath = parentDir.getPath();
        Set<String> jsonNames = sidecarDirCache.get(parentPath);
        if (jsonNames == null) {
            String[] names = null;
            try {
                names = parentDir.list((d, name) -> name != null && name.toLowerCase(Locale.US).endsWith(".json"));
            } catch (Throwable ignored) {}
            jsonNames = (names == null || names.length == 0) ? Collections.emptySet() : new HashSet<>();
            if (names != null && names.length > 0) Collections.addAll(jsonNames, names);
            sidecarDirCache.put(parentPath, jsonNames);
        }
        if (jsonNames.isEmpty()) return null;

        String baseName = mediaFile.getName();
        if (baseName.isEmpty()) return null;
        int dot = baseName.lastIndexOf('.');
        String[] candidates = {
                baseName + ".json",
                baseName + ".supplemental-metadata.json",
                dot > 0 ? baseName.substring(0, dot) + ".json" : null
        };
        for (String cand : candidates) {
            if (cand == null || !jsonNames.contains(cand)) continue;
            try {
                File f = new File(parentDir, cand);
                if (!f.isFile() || !f.canRead()) continue;
                long len = f.length();
                if (len <= 0L || len > MAX_SIDECAR_BYTES) continue;
                LibraryDateParser.ParsedDate parsed = LibraryDateParser.parseFromTakeoutSidecarJson(
                        LocalLibraryIndex.readUtf8File(f, (int) len));
                if (parsed != null) return parsed;
            } catch (Throwable ignored) {}
        }
        return null;
    }
}
