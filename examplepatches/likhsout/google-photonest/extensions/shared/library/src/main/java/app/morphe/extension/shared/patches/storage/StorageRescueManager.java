package app.morphe.extension.shared.patches.storage;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Android runtime preferences and read-only media/SQLite analyzer for Storage Rescue v1.
 * Disabled by default ({@code false}); zero files are modified or deleted.
 */
public final class StorageRescueManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    public static final String PREF_KEY_ENABLED = "morphe_storage_rescue_enabled";
    public static final String PREF_KEY_KEEP_RECENT_DAYS = "morphe_storage_rescue_keep_days";
    public static final String PREF_KEY_SKIP_RAW_HEIC = "morphe_storage_rescue_skip_raw_heic";
    public static final String PREF_KEY_SKIP_VIDEOS = "morphe_storage_rescue_skip_videos";
    public static final int MAX_SCAN_ITEMS = LocalLibraryIndex.MAX_SCAN_ITEMS;

    private static volatile String sLastScannedDbName = "None detected";

    public static final class DeviceScanResult {
        public final StorageRescuePlanner.Plan plan;
        public final String dbSource;

        public DeviceScanResult(StorageRescuePlanner.Plan plan, String dbSource) {
            this.plan = plan;
            this.dbSource = dbSource != null ? dbSource : "None detected";
        }
    }

    private StorageRescueManager() {}

    private static SharedPreferences prefs(Context context) {
        return LocalLibraryIndex.morphePrefs(context);
    }

    public static boolean isEnabled(Context context) {
        return context != null && prefs(context).getBoolean(PREF_KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context != null) prefs(context).edit().putBoolean(PREF_KEY_ENABLED, enabled).apply();
    }

    public static int getKeepRecentDays(Context context) {
        return context == null ? StorageRescuePlanner.DEFAULT_KEEP_RECENT_DAYS
                : prefs(context).getInt(PREF_KEY_KEEP_RECENT_DAYS, StorageRescuePlanner.DEFAULT_KEEP_RECENT_DAYS);
    }

    public static void setKeepRecentDays(Context context, int keepRecentDays) {
        if (context != null) prefs(context).edit().putInt(PREF_KEY_KEEP_RECENT_DAYS, keepRecentDays).apply();
    }

    public static boolean isSkipRawHeicMotion(Context context) {
        return context == null || prefs(context).getBoolean(PREF_KEY_SKIP_RAW_HEIC, true);
    }

    public static void setSkipRawHeicMotion(Context context, boolean skip) {
        if (context != null) prefs(context).edit().putBoolean(PREF_KEY_SKIP_RAW_HEIC, skip).apply();
    }

    public static boolean isSkipVideos(Context context) {
        return context != null && prefs(context).getBoolean(PREF_KEY_SKIP_VIDEOS, false);
    }

    public static void setSkipVideos(Context context, boolean skip) {
        if (context != null) prefs(context).edit().putBoolean(PREF_KEY_SKIP_VIDEOS, skip).apply();
    }

    public static StorageRescuePlanner.Policy getPolicy(Context context) {
        return new StorageRescuePlanner.Policy(
                getKeepRecentDays(context), isSkipRawHeicMotion(context), isSkipVideos(context),
                StorageRescuePlanner.DEFAULT_MIN_SIZE_BYTES);
    }

    public static void applyPolicy(Context context, int keepRecentDays, boolean skipRawHeicMotion, boolean skipVideos) {
        if (context != null) {
            prefs(context).edit()
                    .putInt(PREF_KEY_KEEP_RECENT_DAYS, keepRecentDays)
                    .putBoolean(PREF_KEY_SKIP_RAW_HEIC, skipRawHeicMotion)
                    .putBoolean(PREF_KEY_SKIP_VIDEOS, skipVideos)
                    .apply();
        }
    }

    public static void applyConfig(Context context, boolean enabled, int keepRecentDays,
                                   boolean skipRawHeicMotion, boolean skipVideos) {
        if (context != null) {
            prefs(context).edit()
                    .putBoolean(PREF_KEY_ENABLED, enabled)
                    .putInt(PREF_KEY_KEEP_RECENT_DAYS, keepRecentDays)
                    .putBoolean(PREF_KEY_SKIP_RAW_HEIC, skipRawHeicMotion)
                    .putBoolean(PREF_KEY_SKIP_VIDEOS, skipVideos)
                    .apply();
        }
    }

    public static String formatKeepDays(int keepRecentDays) {
        return StorageRescuePlanner.formatKeepDays(keepRecentDays);
    }

    public static String getSummary(Context context) {
        return !isEnabled(context) ? "Off — stock Google Photos storage"
                : "Dry-run ready • Keep " + formatKeepDays(getKeepRecentDays(context));
    }

    public static String getLastScannedDbName() {
        return sLastScannedDbName;
    }

    public static StorageRescuePlanner.Plan analyzeDeviceDryRun(Context context) {
        return analyzeDeviceDryRunDetailed(context, getPolicy(context)).plan;
    }

    public static StorageRescuePlanner.Plan analyzeDeviceDryRun(Context context, StorageRescuePlanner.Policy policy) {
        return analyzeDeviceDryRunDetailed(context, policy).plan;
    }

    @SuppressWarnings("deprecation")
    public static DeviceScanResult analyzeDeviceDryRunDetailed(Context context, StorageRescuePlanner.Policy policy) {
        StorageRescuePlanner.Policy active = policy != null ? policy : StorageRescuePlanner.Policy.defaults();
        long nowMs = System.currentTimeMillis();
        if (context == null) {
            sLastScannedDbName = "None detected";
            return new DeviceScanResult(StorageRescuePlanner.buildDryRunPlan(null, active, nowMs), "None detected");
        }

        List<LocalLibraryIndex.LocalMediaRow> scanned = LocalLibraryIndex.scanMediaStore(
                context, MediaStore.Files.FileColumns.SIZE + " DESC", true, true, false, MAX_SCAN_ITEMS).items;
        if (scanned.isEmpty()) {
            String dbName = LocalLibraryIndex.detectFirstPhotosDb(context, "None detected");
            sLastScannedDbName = dbName;
            return new DeviceScanResult(StorageRescuePlanner.buildDryRunPlan(null, active, nowMs), dbName);
        }

        LocalLibraryIndex.CloudIndex cloudIndex = LocalLibraryIndex.queryReadOnlyCloudIndex(
                context, scanned, false, -1, "None detected");
        sLastScannedDbName = cloudIndex.primaryDb;
        List<StorageRescuePlanner.MediaItem> items = new ArrayList<>(scanned.size());
        for (LocalLibraryIndex.LocalMediaRow raw : scanned) {
            items.add(new StorageRescuePlanner.MediaItem(
                    raw.filename, raw.mimeType, raw.sizeBytes, raw.captureTimeMs,
                    cloudIndex.isMatched(raw, true, false), raw.bucketName));
        }
        return new DeviceScanResult(StorageRescuePlanner.buildDryRunPlan(items, active, nowMs), cloudIndex.primaryDb);
    }
}
