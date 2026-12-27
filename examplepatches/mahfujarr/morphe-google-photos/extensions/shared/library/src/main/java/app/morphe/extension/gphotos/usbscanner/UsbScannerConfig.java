package app.morphe.extension.gphotos.usbscanner;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.UriPermission;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Looper;
import android.os.Process;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Configuration, permissions, volume discovery, clean SAF path mapping,
 * and zero-I/O filename date parsing for the External Storage & USB Media Scanner.
 */
public final class UsbScannerConfig {
    public static final String TAG = "MorpheUsbScanner";
    public static final String PREFS_NAME = "morphe_usb_media_scanner_prefs";

    public static final String KEY_CUSTOM_ROOTS = "custom_scan_roots";
    public static final String KEY_CUSTOM_SAF_URIS = "custom_saf_tree_uris";
    public static final String KEY_ALWAYS_MIRROR = "always_mirror_mediastore";
    public static final String KEY_EXIF_ENRICHMENT = "exif_enrichment_enabled";
    public static final String KEY_TAG_USB_FOLDERS = "tag_usb_folder_names";
    public static final String KEY_USE_USB_VOLUME_NAME = "use_usb_volume_name";
    public static final String KEY_SAF_CACHE_LIMIT_MB = "saf_cache_limit_mb";
    public static final String KEY_RESPECT_NOMEDIA_NON_DCIM = "respect_nomedia_non_dcim";
    public static final String KEY_COOL_MODE_HASHING = "cool_mode_usb_hashing";
    public static final String KEY_HASHING_SPEED_MODE = "usb_hashing_speed_mode";
    public static final String KEY_HASH_ONLY_BACKED_UP = "hash_only_backed_up_folders";

    public static final int HASHING_MODE_COOL = 0;      // 20 MB/s single-stream + thermal backoff
    public static final int HASHING_MODE_BALANCED = 1;  // 35 MB/s single-stream + thermal backoff (default)
    public static final int HASHING_MODE_FAST = 2;      // Uncapped full speed

    public static boolean isPatchIncluded() {
        return false;
    }

    public static final String ACTION_RESCAN = "app.morphe.gphotos.ACTION_USB_RESCAN";
    public static final String LEGACY_ACTION_RESCAN = "app.morphe.gphotos.ACTION_RESCAN";

    public static final int MEDIA_TYPE_IMAGE = MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE; // 1
    public static final int MEDIA_TYPE_VIDEO = MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO; // 3

    public static final int MAX_SCAN_DEPTH = 16;
    public static final int MAX_FILES_PER_SCAN = 250000;
    public static final long MIN_VALID_FILE_SIZE_BYTES = 32L;
    public static final long LEGACY_BACKUP_SIZE_LIMIT_BYTES = 209_715_200L;     // 200 MiB
    public static final long RAISED_BACKUP_SIZE_LIMIT_BYTES = 10_737_418_240L;  // 10 GiB
    public static final long DEFAULT_SAF_CACHE_LIMIT_MB = 256L;
    public static final long MAX_SAF_MATERIALIZE_BYTES = 150L * 1024L * 1024L;  // 150 MiB guard
    public static final long DEFAULT_SCAN_INTERVAL_SEC = 900L;                  // 15 min fallback (events handle plug/unplug)
    public static final long PERMISSION_CACHE_TTL_MS = 2000L;

    public static final long SYNTHETIC_ID_BASE = 900_000_000L;

    private static final Map<String, String> IMAGE_EXT_TO_MIME = new HashMap<>();
    private static final Map<String, String> VIDEO_EXT_TO_MIME = new HashMap<>();
    private static final Set<String> IGNORED_DIR_NAMES = new LinkedHashSet<>(Arrays.asList(
            ".thumbnails",
            ".trash",
            ".trashed",
            ".cache",
            ".git",
            ".svn",
            "lost+found",
            "$recycle.bin",
            "system volume information"
    ));

    // Zero-I/O filename date patterns for instant Phase 1 chronological timeline sorting:
    // Matches IMG_20260409_090233, IMG20260409090233, VID_20260409_090233, PXL_20260409_090233,
    // Screenshot_2026-08-08-11-56-25, 2026-04-09_09-02-33, etc.
    private static final Pattern PATTERN_COMPACT_DT = Pattern.compile(
            "(?:^|[^0-9])(20[0-3][0-9])(0[1-9]|1[0-2])(0[1-9]|[12][0-9]|3[01])[_\\-T]?([01][0-9]|2[0-3])([0-5][0-9])([0-5][0-9])(?:[0-9]{3})?(?:$|[^0-9])"
    );
    private static final Pattern PATTERN_DASHED_DT = Pattern.compile(
            "(?:^|[^0-9])(20[0-3][0-9])-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])[_\\-T\\s]([01][0-9]|2[0-3])[-_:]([0-5][0-9])[-_:]([0-5][0-9])(?:$|[^0-9])"
    );
    private static final Pattern PATTERN_DATE_ONLY = Pattern.compile(
            "(?:^|[^0-9])(20[0-3][0-9])[-_]?(0[1-9]|1[0-2])[-_]?(0[1-9]|[12][0-9]|3[01])(?:$|[^0-9])"
    );

    static {
        IMAGE_EXT_TO_MIME.put("jpg", "image/jpeg");
        IMAGE_EXT_TO_MIME.put("jpeg", "image/jpeg");
        IMAGE_EXT_TO_MIME.put("jpe", "image/jpeg");
        IMAGE_EXT_TO_MIME.put("png", "image/png");
        IMAGE_EXT_TO_MIME.put("webp", "image/webp");
        IMAGE_EXT_TO_MIME.put("heic", "image/heic");
        IMAGE_EXT_TO_MIME.put("heif", "image/heif");
        IMAGE_EXT_TO_MIME.put("hif", "image/heif");
        IMAGE_EXT_TO_MIME.put("gif", "image/gif");
        IMAGE_EXT_TO_MIME.put("bmp", "image/bmp");
        IMAGE_EXT_TO_MIME.put("dng", "image/x-adobe-dng");
        IMAGE_EXT_TO_MIME.put("avif", "image/avif");

        VIDEO_EXT_TO_MIME.put("mp4", "video/mp4");
        VIDEO_EXT_TO_MIME.put("m4v", "video/mp4");
        VIDEO_EXT_TO_MIME.put("mov", "video/quicktime");
        VIDEO_EXT_TO_MIME.put("qt", "video/quicktime");
        VIDEO_EXT_TO_MIME.put("3gp", "video/3gpp");
        VIDEO_EXT_TO_MIME.put("3gpp", "video/3gpp");
        VIDEO_EXT_TO_MIME.put("mkv", "video/x-matroska");
        VIDEO_EXT_TO_MIME.put("webm", "video/webm");
        VIDEO_EXT_TO_MIME.put("avi", "video/x-msvideo");
    }

    public static final class SafPathInfo {
        public final String volumeId;
        public final String relativePath;       // e.g. "USB/FB76-DFF0/Photos/"
        public final String syntheticParentDir; // e.g. "/storage/FB76-DFF0/Photos"
        public final String syntheticDataPath;  // e.g. "/storage/FB76-DFF0/Photos/IMG.jpg"
        public final String bucketDisplayName;  // e.g. "Photos (USB)" or "Photos"
        public final int bucketId;

        public SafPathInfo(
                String volumeId,
                String relativePath,
                String syntheticParentDir,
                String syntheticDataPath,
                String bucketDisplayName,
                int bucketId
        ) {
            this.volumeId = volumeId;
            this.relativePath = relativePath;
            this.syntheticParentDir = syntheticParentDir;
            this.syntheticDataPath = syntheticDataPath;
            this.bucketDisplayName = bucketDisplayName;
            this.bucketId = bucketId;
        }
    }

    // Lightweight permission & active-mode cache to avoid repeated IPC on UI threads
    private static volatile boolean cachedStoragePermValue = false;
    private static volatile long cachedStoragePermTimestampMs = 0L;
    private static volatile boolean cachedSafPermValue = false;
    private static volatile long cachedSafPermTimestampMs = 0L;
    private static volatile boolean cachedActiveValue = false;
    private static volatile long cachedActiveTimestampMs = 0L;

    private UsbScannerConfig() {
    }

    /**
     * Overridden at patch time when bypass200MbLimit patch option is disabled.
     */
    public static boolean isBypass200MbLimitDefault() {
        return true;
    }

    /**
     * Overridden at patch time when customScanRoots patch option is configured.
     */
    public static String getPatchConfiguredRoots() {
        return "";
    }

    /**
     * Overridden at patch time when alwaysMirrorDefault patch option is enabled.
     */
    public static boolean isAlwaysMirrorDefault() {
        return false;
    }

    public static void invalidateCache() {
        cachedStoragePermTimestampMs = 0L;
        cachedSafPermTimestampMs = 0L;
        cachedActiveTimestampMs = 0L;
    }

    public static boolean isMainThread() {
        try {
            Looper main = Looper.getMainLooper();
            return main != null && main.getThread() == Thread.currentThread();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isAlwaysMirrorEnabled(Context context) {
        if (context == null) return isAlwaysMirrorDefault();
        try {
            return getPrefs(context).getBoolean(KEY_ALWAYS_MIRROR, isAlwaysMirrorDefault());
        } catch (Throwable ignored) {
            return isAlwaysMirrorDefault();
        }
    }

    public static void setAlwaysMirrorEnabled(Context context, boolean enabled) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_ALWAYS_MIRROR, enabled).apply();
        invalidateCache();
    }

    public static boolean isExifEnrichmentEnabled(Context context) {
        if (context == null) return true;
        try {
            return getPrefs(context).getBoolean(KEY_EXIF_ENRICHMENT, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setExifEnrichmentEnabled(Context context, boolean enabled) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_EXIF_ENRICHMENT, enabled).apply();
    }

    public static boolean isTagUsbFoldersEnabled(Context context) {
        if (context == null) return true;
        try {
            return getPrefs(context).getBoolean(KEY_TAG_USB_FOLDERS, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setTagUsbFoldersEnabled(Context context, boolean enabled) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_TAG_USB_FOLDERS, enabled).apply();
    }

    public static boolean isUseUsbVolumeNameEnabled(Context context) {
        if (context == null) return false;
        try {
            return getPrefs(context).getBoolean(KEY_USE_USB_VOLUME_NAME, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setUseUsbVolumeNameEnabled(Context context, boolean enabled) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_USE_USB_VOLUME_NAME, enabled).apply();
    }

    public static int getHashingSpeedMode(Context context) {
        if (context == null) return HASHING_MODE_BALANCED;
        try {
            SharedPreferences prefs = getPrefs(context);
            if (prefs.contains(KEY_HASHING_SPEED_MODE)) {
                int mode = prefs.getInt(KEY_HASHING_SPEED_MODE, HASHING_MODE_BALANCED);
                return Math.max(HASHING_MODE_COOL, Math.min(HASHING_MODE_FAST, mode));
            }
            if (prefs.contains(KEY_COOL_MODE_HASHING) && !prefs.getBoolean(KEY_COOL_MODE_HASHING, true)) {
                return HASHING_MODE_FAST;
            }
            return HASHING_MODE_BALANCED;
        } catch (Throwable ignored) {
            return HASHING_MODE_BALANCED;
        }
    }

    public static void setHashingSpeedMode(Context context, int mode) {
        if (context == null) return;
        int clamped = Math.max(HASHING_MODE_COOL, Math.min(HASHING_MODE_FAST, mode));
        getPrefs(context).edit()
                .putInt(KEY_HASHING_SPEED_MODE, clamped)
                .putBoolean(KEY_COOL_MODE_HASHING, clamped != HASHING_MODE_FAST)
                .apply();
    }

    public static String getHashingSpeedLabel(int mode) {
        switch (mode) {
            case HASHING_MODE_COOL:
                return "Cool (20 MB/s)";
            case HASHING_MODE_FAST:
                return "Fast (Uncapped)";
            case HASHING_MODE_BALANCED:
            default:
                return "Balanced (35 MB/s)";
        }
    }

    public static boolean isCoolModeHashingEnabled(Context context) {
        return getHashingSpeedMode(context) != HASHING_MODE_FAST;
    }

    public static void setCoolModeHashingEnabled(Context context, boolean enabled) {
        setHashingSpeedMode(context, enabled ? HASHING_MODE_BALANCED : HASHING_MODE_FAST);
    }

    public static boolean isHashOnlyBackedUpFoldersEnabled(Context context) {
        if (context == null) return true;
        try {
            return getPrefs(context).getBoolean(KEY_HASH_ONLY_BACKED_UP, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setHashOnlyBackedUpFoldersEnabled(Context context, boolean enabled) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_HASH_ONLY_BACKED_UP, enabled).apply();
    }

    public static String computeVolumeNameForSaf(String volumeId, boolean useRealVolumeName) {
        if (!useRealVolumeName || TextUtils.isEmpty(volumeId) || "primary".equalsIgnoreCase(volumeId)) {
            return "external_primary";
        }
        return volumeId.toLowerCase(Locale.US);
    }

    public static long getSafCacheLimitBytes(Context context) {
        long mb = DEFAULT_SAF_CACHE_LIMIT_MB;
        if (context != null) {
            try {
                mb = Math.max(64L, getPrefs(context).getLong(KEY_SAF_CACHE_LIMIT_MB, DEFAULT_SAF_CACHE_LIMIT_MB));
            } catch (Throwable ignored) {
            }
        }
        return mb * 1024L * 1024L;
    }

    public static boolean isRespectNomediaNonDcim(Context context) {
        if (context == null) return true;
        try {
            return getPrefs(context).getBoolean(KEY_RESPECT_NOMEDIA_NON_DCIM, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * Passthrough gate: returns false (zero SQLite overhead) until the user configures at least
     * one SAF USB/folder grant, custom scan root, or turns on "Always mirror MediaStore".
     */
    public static boolean isScannerActive(Context context) {
        if (context == null) return false;
        long now = System.currentTimeMillis();
        if (cachedActiveTimestampMs > 0L && (now - cachedActiveTimestampMs) < PERMISSION_CACHE_TTL_MS) {
            return cachedActiveValue;
        }
        boolean active = computeScannerActive(context);
        cachedActiveValue = active;
        cachedActiveTimestampMs = now;
        return active;
    }

    private static boolean computeScannerActive(Context context) {
        if (isAlwaysMirrorEnabled(context)) {
            return true;
        }
        if (hasSafPersistedPermissions(context)) {
            return true;
        }
        if (!parseConfiguredRoots(getPatchConfiguredRoots()).isEmpty()) {
            return true;
        }
        try {
            if (!getCustomRootStrings(getPrefs(context)).isEmpty()) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        File extCfg = new File("/storage/emulated/0/DCIM/.morphe_scanner_roots.txt");
        if (extCfg.isFile() && extCfg.length() > 0L) {
            return true;
        }
        return false;
    }

    public static boolean isWithinBackupSizeLimit(long sizeBytes) {
        if (sizeBytes < MIN_VALID_FILE_SIZE_BYTES) {
            return false;
        }
        long maxLimit = isBypass200MbLimitDefault()
                ? RAISED_BACKUP_SIZE_LIMIT_BYTES
                : LEGACY_BACKUP_SIZE_LIMIT_BYTES;
        return sizeBytes <= maxLimit;
    }

    public static List<String> parseConfiguredRoots(String raw) {
        if (TextUtils.isEmpty(raw)) return Collections.emptyList();
        Set<String> result = new LinkedHashSet<>();
        for (String token : raw.split("[;\r\n]+")) {
            if (token == null) continue;
            String trimmed = token.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                result.add(trimmed);
            }
        }
        return new ArrayList<>(result);
    }

    public static String getExtensionLower(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot == fileName.length() - 1) return "";
        return fileName.substring(dot + 1).toLowerCase(Locale.US);
    }

    public static String getTitleFromFileName(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    public static boolean isTemporaryOrHiddenFile(String fileName) {
        if (TextUtils.isEmpty(fileName)) return true;
        if (fileName.startsWith(".")) return true;
        String lower = fileName.toLowerCase(Locale.US);
        return lower.endsWith(".tmp")
                || lower.endsWith(".part")
                || lower.endsWith(".crdownload")
                || lower.endsWith(".temp")
                || lower.startsWith(".pending-");
    }

    public static boolean isIgnoredDirectoryName(String dirName, boolean isRootOfRemovableVolume) {
        if (TextUtils.isEmpty(dirName)) return true;
        String lower = dirName.toLowerCase(Locale.US);
        if (IGNORED_DIR_NAMES.contains(lower)) return true;
        if (dirName.startsWith(".")) return true;
        if (isRootOfRemovableVolume && "android".equals(lower)) return true;
        return false;
    }

    public static int resolveMediaType(String fileName, String fallbackMimeType) {
        String ext = getExtensionLower(fileName);
        if (IMAGE_EXT_TO_MIME.containsKey(ext)) return MEDIA_TYPE_IMAGE;
        if (VIDEO_EXT_TO_MIME.containsKey(ext)) return MEDIA_TYPE_VIDEO;
        if (fallbackMimeType != null) {
            if (fallbackMimeType.startsWith("image/")) return MEDIA_TYPE_IMAGE;
            if (fallbackMimeType.startsWith("video/")) return MEDIA_TYPE_VIDEO;
        }
        return 0;
    }

    public static String resolveMimeType(String fileName, String providedMimeType) {
        String ext = getExtensionLower(fileName);
        String mapped = IMAGE_EXT_TO_MIME.get(ext);
        if (mapped != null) return mapped;
        mapped = VIDEO_EXT_TO_MIME.get(ext);
        if (mapped != null) return mapped;
        if (!TextUtils.isEmpty(providedMimeType)
                && (providedMimeType.startsWith("image/") || providedMimeType.startsWith("video/"))) {
            return providedMimeType;
        }
        return null;
    }

    /**
     * Zero-I/O date-taken parser from common camera/screenshot filenames so Phase 1
     * displays accurate chronological ordering in Google Photos before EXIF runs.
     * Returns 0 if no recognizable timestamp pattern is present.
     */
    public static long parseDateFromFileName(String fileName) {
        if (TextUtils.isEmpty(fileName)) return 0L;
        try {
            Matcher m = PATTERN_DASHED_DT.matcher(fileName);
            if (m.find()) {
                return buildTimestampMs(
                        Integer.parseInt(m.group(1)),
                        Integer.parseInt(m.group(2)),
                        Integer.parseInt(m.group(3)),
                        Integer.parseInt(m.group(4)),
                        Integer.parseInt(m.group(5)),
                        Integer.parseInt(m.group(6))
                );
            }
            m = PATTERN_COMPACT_DT.matcher(fileName);
            if (m.find()) {
                return buildTimestampMs(
                        Integer.parseInt(m.group(1)),
                        Integer.parseInt(m.group(2)),
                        Integer.parseInt(m.group(3)),
                        Integer.parseInt(m.group(4)),
                        Integer.parseInt(m.group(5)),
                        Integer.parseInt(m.group(6))
                );
            }
            m = PATTERN_DATE_ONLY.matcher(fileName);
            if (m.find()) {
                return buildTimestampMs(
                        Integer.parseInt(m.group(1)),
                        Integer.parseInt(m.group(2)),
                        Integer.parseInt(m.group(3)),
                        12, 0, 0
                );
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static long buildTimestampMs(int year, int month, int day, int hour, int min, int sec) {
        if (year < 2000 || year > 2039 || month < 1 || month > 12 || day < 1 || day > 31) {
            return 0L;
        }
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month - 1);
        cal.set(Calendar.DAY_OF_MONTH, day);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, min);
        cal.set(Calendar.SECOND, sec);
        cal.set(Calendar.MILLISECOND, 0);
        long ts = cal.getTimeInMillis();
        // Reject wildly future timestamps (> 1 day ahead)
        long maxReasonable = System.currentTimeMillis() + 86_400_000L;
        return (ts > 946_684_800_000L && ts <= maxReasonable) ? ts : 0L;
    }

    public static int computeBucketId(String parentDirPath) {
        if (TextUtils.isEmpty(parentDirPath)) return 0;
        String normalized = parentDirPath.replace('\\', '/');
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized.toLowerCase(Locale.US).hashCode();
    }

    public static String computeBucketDisplayName(String parentDirPath) {
        if (TextUtils.isEmpty(parentDirPath)) return "0";
        String normalized = parentDirPath.replace('\\', '/');
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        int slash = normalized.lastIndexOf('/');
        if (slash >= 0 && slash < normalized.length() - 1) {
            return normalized.substring(slash + 1);
        }
        return normalized;
    }

    /**
     * Clean SAF path builder that fixes the "FB76-DFF0:" colon bug:
     * Given tree root "FB76-DFF0:" and child folder "Photos", produces:
     *   volumeId          = "FB76-DFF0"
     *   relativePath      = "USB/FB76-DFF0/Photos/"
     *   syntheticParent   = "/storage/FB76-DFF0/Photos"
     *   syntheticDataPath = "/storage/FB76-DFF0/Photos/<displayName>"
     *   bucketDisplayName = "Photos (USB)" (or "Photos" when tagging disabled)
     */
    public static SafPathInfo buildCleanSafPathInfo(
            String volumeIdRaw,
            String folderWithinVolume,
            String displayName,
            boolean tagUsbFolder
    ) {
        String vol = sanitizeSegment(volumeIdRaw);
        if (TextUtils.isEmpty(vol)) {
            vol = "USB";
        }
        boolean isPrimary = "primary".equalsIgnoreCase(vol);

        String cleanSub = folderWithinVolume == null ? "" : folderWithinVolume.replace('\\', '/').trim();
        while (cleanSub.startsWith("/")) cleanSub = cleanSub.substring(1);
        while (cleanSub.endsWith("/")) cleanSub = cleanSub.substring(0, cleanSub.length() - 1);
        // Strip any stray volume prefix with colon if present
        int colonIdx = cleanSub.indexOf(':');
        if (colonIdx >= 0) {
            cleanSub = cleanSub.substring(colonIdx + 1);
            while (cleanSub.startsWith("/")) cleanSub = cleanSub.substring(1);
        }

        String syntheticParent;
        String relativePath;
        String baseFolderName;

        if (isPrimary) {
            syntheticParent = cleanSub.isEmpty()
                    ? "/storage/emulated/0"
                    : ("/storage/emulated/0/" + cleanSub);
            relativePath = cleanSub.isEmpty() ? "" : (cleanSub + "/");
            baseFolderName = cleanSub.isEmpty() ? "Internal" : computeBucketDisplayName(syntheticParent);
        } else {
            syntheticParent = cleanSub.isEmpty()
                    ? ("/storage/" + vol)
                    : ("/storage/" + vol + "/" + cleanSub);
            relativePath = cleanSub.isEmpty()
                    ? ("USB/" + vol + "/")
                    : ("USB/" + vol + "/" + cleanSub + "/");
            baseFolderName = cleanSub.isEmpty() ? vol : computeBucketDisplayName(syntheticParent);
        }

        String bucketName = (!isPrimary && tagUsbFolder)
                ? (baseFolderName + " (USB)")
                : baseFolderName;

        String syntheticData = syntheticParent + "/" + displayName;
        int bucketId = computeBucketId(syntheticParent);
        return new SafPathInfo(vol, relativePath, syntheticParent, syntheticData, bucketName, bucketId);
    }

    public static String extractVolumeIdFromDocId(String docId) {
        if (TextUtils.isEmpty(docId)) return "USB";
        int colon = docId.indexOf(':');
        String vol = colon > 0 ? docId.substring(0, colon) : docId;
        return sanitizeSegment(vol);
    }

    public static String extractSubPathFromDocId(String docId) {
        if (TextUtils.isEmpty(docId)) return "";
        int colon = docId.indexOf(':');
        if (colon < 0 || colon >= docId.length() - 1) {
            return "";
        }
        String sub = docId.substring(colon + 1).replace('\\', '/').trim();
        while (sub.startsWith("/")) sub = sub.substring(1);
        while (sub.endsWith("/")) sub = sub.substring(0, sub.length() - 1);
        return sub;
    }

    public static String formatFriendlySafLabel(Uri treeUri) {
        if (treeUri == null) return "Unknown Folder";
        try {
            String docId = DocumentsContract.getTreeDocumentId(treeUri);
            String vol = extractVolumeIdFromDocId(docId);
            String sub = extractSubPathFromDocId(docId);
            if ("primary".equalsIgnoreCase(vol)) {
                return sub.isEmpty() ? "Internal Storage (Root)" : ("Internal / " + sub);
            }
            return sub.isEmpty() ? ("USB " + vol + " (Entire Drive)") : ("USB " + vol + " / " + sub);
        } catch (Throwable ignored) {
            return treeUri.toString();
        }
    }

    private static String sanitizeSegment(String s) {
        if (s == null) return "";
        return s.replace(":", "").replace("/", "").replace("\\", "").trim();
    }

    public static String computeRelativePath(String fullFilePath) {
        if (TextUtils.isEmpty(fullFilePath)) return "DCIM/Camera/";
        String normalized = fullFilePath.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        if (lastSlash <= 0) return "DCIM/";
        String parentPath = normalized.substring(0, lastSlash);
        String[] prefixes = new String[]{
                "/storage/emulated/0/",
                "/storage/self/primary/",
                "/sdcard/",
                "/mnt/sdcard/"
        };
        for (String prefix : prefixes) {
            String noSlash = prefix.substring(0, prefix.length() - 1);
            if (parentPath.equalsIgnoreCase(noSlash)) return "";
            if (parentPath.regionMatches(true, 0, prefix, 0, prefix.length())) {
                String rel = parentPath.substring(prefix.length());
                return rel.endsWith("/") ? rel : (rel + "/");
            }
        }
        if (parentPath.startsWith("/storage/")) {
            int thirdSlash = parentPath.indexOf('/', "/storage/".length());
            if (thirdSlash > 0 && thirdSlash < parentPath.length() - 1) {
                String rel = parentPath.substring(thirdSlash + 1);
                return rel.endsWith("/") ? rel : (rel + "/");
            }
        }
        return computeBucketDisplayName(parentPath) + "/";
    }

    public static boolean hasStorageRuntimePermission(Context context) {
        if (context == null) return false;
        long now = System.currentTimeMillis();
        if (cachedStoragePermTimestampMs > 0L && (now - cachedStoragePermTimestampMs) < PERMISSION_CACHE_TTL_MS) {
            return cachedStoragePermValue;
        }
        boolean granted = computeStorageRuntimePermission(context);
        cachedStoragePermValue = granted;
        cachedStoragePermTimestampMs = now;
        return granted;
    }

    private static boolean computeStorageRuntimePermission(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= 30 && Environment.isExternalStorageManager()) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            int pid = Process.myPid();
            int uid = Process.myUid();
            if (Build.VERSION.SDK_INT >= 33) {
                boolean hasImages = context.checkPermission("android.permission.READ_MEDIA_IMAGES", pid, uid)
                        == PackageManager.PERMISSION_GRANTED;
                boolean hasVideo = context.checkPermission("android.permission.READ_MEDIA_VIDEO", pid, uid)
                        == PackageManager.PERMISSION_GRANTED;
                if (hasImages || hasVideo) return true;
            }
            if (Build.VERSION.SDK_INT >= 34) {
                boolean hasPartial = context.checkPermission("android.permission.READ_MEDIA_VISUAL_USER_SELECTED", pid, uid)
                        == PackageManager.PERMISSION_GRANTED;
                if (hasPartial) return true;
            }
            return context.checkPermission("android.permission.READ_EXTERNAL_STORAGE", pid, uid)
                    == PackageManager.PERMISSION_GRANTED
                    || context.checkPermission("android.permission.WRITE_EXTERNAL_STORAGE", pid, uid)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean hasSafPersistedPermissions(Context context) {
        if (context == null) return false;
        long now = System.currentTimeMillis();
        if (cachedSafPermTimestampMs > 0L && (now - cachedSafPermTimestampMs) < PERMISSION_CACHE_TTL_MS) {
            return cachedSafPermValue;
        }
        boolean granted = !getAuthorizedSafTreeUris(context).isEmpty();
        cachedSafPermValue = granted;
        cachedSafPermTimestampMs = now;
        return granted;
    }

    public static boolean hasAnyMediaAccess(Context context) {
        return hasStorageRuntimePermission(context) || hasSafPersistedPermissions(context);
    }

    /**
     * Returns ONLY currently valid persisted SAF tree URIs actually held by the OS
     * (ContentResolver.getPersistedUriPermissions()). Automatically prunes stale/revoked URIs
     * from SharedPreferences so an unplugged/revoked USB drive never gets stuck in a zombie
     * "ACTIVE + Unplugged" UI state.
     */
    public static List<Uri> getAuthorizedSafTreeUris(Context context) {
        if (context == null) return Collections.emptyList();
        Set<Uri> validPersisted = new LinkedHashSet<>();
        try {
            ContentResolver resolver = context.getContentResolver();
            if (resolver != null) {
                List<UriPermission> perms = resolver.getPersistedUriPermissions();
                if (perms != null) {
                    for (UriPermission perm : perms) {
                        if (perm != null && perm.isReadPermission() && perm.getUri() != null) {
                            validPersisted.add(perm.getUri());
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed reading persisted URI permissions", t);
        }

        // Keep SharedPreferences in sync by pruning any stale URIs the OS no longer grants
        try {
            SharedPreferences prefs = getPrefs(context);
            String raw = prefs.getString(KEY_CUSTOM_SAF_URIS, "");
            if (!TextUtils.isEmpty(raw)) {
                Set<String> validStrs = new LinkedHashSet<>();
                for (Uri u : validPersisted) validStrs.add(u.toString());
                Set<String> kept = new LinkedHashSet<>();
                boolean pruned = false;
                for (String part : raw.split("\n")) {
                    String trimmed = part.trim();
                    if (trimmed.isEmpty()) continue;
                    if (validStrs.contains(trimmed)) {
                        kept.add(trimmed);
                    } else {
                        pruned = true;
                    }
                }
                if (pruned) {
                    prefs.edit().putString(KEY_CUSTOM_SAF_URIS, TextUtils.join("\n", kept)).apply();
                }
            }
        } catch (Throwable ignored) {
        }

        return new ArrayList<>(validPersisted);
    }

    public static void addCustomSafTreeUri(Context context, Uri treeUri) {
        if (context == null || treeUri == null) return;
        SharedPreferences prefs = getPrefs(context);
        Set<String> uris = new LinkedHashSet<>();
        String existing = prefs.getString(KEY_CUSTOM_SAF_URIS, "");
        if (!TextUtils.isEmpty(existing)) {
            for (String s : existing.split("\n")) {
                if (!s.trim().isEmpty()) uris.add(s.trim());
            }
        }
        uris.add(treeUri.toString());
        prefs.edit().putString(KEY_CUSTOM_SAF_URIS, TextUtils.join("\n", uris)).apply();
        invalidateCache();
    }

    public static void removeSafTreeUri(Context context, Uri treeUri) {
        if (context == null || treeUri == null) return;
        try {
            context.getContentResolver().releasePersistableUriPermission(
                    treeUri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (Throwable ignored) {
        }
        try {
            SharedPreferences prefs = getPrefs(context);
            Set<String> uris = new LinkedHashSet<>();
            String existing = prefs.getString(KEY_CUSTOM_SAF_URIS, "");
            if (!TextUtils.isEmpty(existing)) {
                for (String s : existing.split("\n")) {
                    String t = s.trim();
                    if (!t.isEmpty() && !t.equals(treeUri.toString())) {
                        uris.add(t);
                    }
                }
            }
            prefs.edit().putString(KEY_CUSTOM_SAF_URIS, TextUtils.join("\n", uris)).apply();
        } catch (Throwable ignored) {
        }
        invalidateCache();
    }

    public static void addCustomScanRoot(Context context, String path) {
        if (context == null || TextUtils.isEmpty(path)) return;
        SharedPreferences prefs = getPrefs(context);
        Set<String> roots = new LinkedHashSet<>(getCustomRootStrings(prefs));
        roots.add(path.trim());
        prefs.edit().putString(KEY_CUSTOM_ROOTS, TextUtils.join("\n", roots)).apply();
        invalidateCache();
    }

    public static void removeCustomScanRoot(Context context, String path) {
        if (context == null || TextUtils.isEmpty(path)) return;
        SharedPreferences prefs = getPrefs(context);
        Set<String> roots = new LinkedHashSet<>(getCustomRootStrings(prefs));
        roots.remove(path.trim());
        prefs.edit().putString(KEY_CUSTOM_ROOTS, TextUtils.join("\n", roots)).apply();
        invalidateCache();
    }

    public static List<String> getCustomRootStrings(SharedPreferences prefs) {
        List<String> list = new ArrayList<>();
        if (prefs == null) return list;
        String raw = prefs.getString(KEY_CUSTOM_ROOTS, "");
        if (!TextUtils.isEmpty(raw)) {
            for (String line : raw.split("\n")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) list.add(trimmed);
            }
        }
        return list;
    }

    /**
     * Resolves active direct filesystem roots:
     * - Primary internal storage: DCIM, Pictures, Movies (only when alwaysMirror is on or direct scan needed)
     * - Secondary/removable volumes (SD cards / Android 10 USB): ENTIRE volume root (skipping Android/ & hidden dirs)
     * - Patch-configured & user-configured custom roots
     */
    public static List<File> getActiveFilesystemScanRoots(Context context) {
        if (isMainThread() || !hasStorageRuntimePermission(context)) {
            return Collections.emptyList();
        }

        Set<String> seenPaths = new LinkedHashSet<>();
        List<File> roots = new ArrayList<>();

        File primary = null;
        try {
            primary = Environment.getExternalStorageDirectory();
        } catch (Throwable ignored) {
        }
        String primaryCanonical = canonicalOrAbsolute(primary);

        // 1. Primary standard media folders
        if (primary != null) {
            addIfDirectory(roots, seenPaths, new File(primary, "DCIM"));
            addIfDirectory(roots, seenPaths, new File(primary, "Pictures"));
            addIfDirectory(roots, seenPaths, new File(primary, "Movies"));
        }

        // 2. Removable / secondary volumes: scan entire volume root (not just DCIM/Pictures/Movies!)
        List<File> volumes = discoverRemovableVolumes(context, primaryCanonical);
        for (File vol : volumes) {
            addIfDirectory(roots, seenPaths, vol);
        }

        // 3. Patch-configured custom roots
        for (String customPath : parseConfiguredRoots(getPatchConfiguredRoots())) {
            addIfDirectory(roots, seenPaths, new File(customPath));
        }

        // 4. User-configured roots from prefs & config file
        if (context != null) {
            try {
                for (String customPath : getCustomRootStrings(getPrefs(context))) {
                    addIfDirectory(roots, seenPaths, new File(customPath));
                }
            } catch (Throwable ignored) {
            }
            loadExternalConfigRoots(context, roots, seenPaths);
        }

        return roots;
    }

    private static List<File> discoverRemovableVolumes(Context context, String primaryCanonical) {
        List<File> volumes = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (primaryCanonical != null) {
            seen.add(primaryCanonical);
        }

        if (context != null && Build.VERSION.SDK_INT >= 24) {
            try {
                StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
                if (sm != null) {
                    List<StorageVolume> svList = sm.getStorageVolumes();
                    Method getDirMethod = null;
                    try {
                        getDirMethod = StorageVolume.class.getMethod("getDirectory");
                    } catch (NoSuchMethodException ignored) {
                    }
                    Method getPathMethod = (getDirMethod == null && Build.VERSION.SDK_INT < 30)
                            ? resolveLegacyStorageVolumeGetPath()
                            : null;
                    for (StorageVolume sv : svList) {
                        if (sv == null || sv.isPrimary()) continue;
                        File volDir = null;
                        if (getDirMethod != null) {
                            volDir = (File) getDirMethod.invoke(sv);
                        } else if (getPathMethod != null) {
                            Object p = getPathMethod.invoke(sv);
                            if (p instanceof String) volDir = new File((String) p);
                        }
                        if (volDir != null && volDir.isDirectory() && volDir.canRead()) {
                            String c = canonicalOrAbsolute(volDir);
                            if (c != null && seen.add(c)) {
                                volumes.add(volDir);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // Well-known Android 10 / head-unit fallback paths
        String[] candidates = new String[]{
                "/storage/sdcard1",
                "/storage/usb0",
                "/storage/usb1",
                "/storage/usbotg"
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.isDirectory() && f.canRead()) {
                String c = canonicalOrAbsolute(f);
                if (c != null && seen.add(c)) {
                    volumes.add(f);
                }
            }
        }
        return volumes;
    }

    private static void loadExternalConfigRoots(Context context, List<File> roots, Set<String> seenPaths) {
        File[] configCandidates = new File[]{
                new File(context.getFilesDir(), "morphe_scanner_roots.txt"),
                new File("/storage/emulated/0/DCIM/.morphe_scanner_roots.txt")
        };
        for (File cfg : configCandidates) {
            if (!cfg.isFile() || !cfg.canRead()) continue;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(cfg), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                    addIfDirectory(roots, seenPaths, new File(trimmed));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void addIfDirectory(List<File> list, Set<String> seen, File dir) {
        if (dir == null) return;
        try {
            if (!dir.exists() || !dir.isDirectory() || !dir.canRead()) return;
            String canonical = canonicalOrAbsolute(dir);
            if (canonical != null && seen.add(canonical)) {
                list.add(dir);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressLint({"DiscouragedPrivateApi", "SoonBlockedPrivateApi"})
    private static Method resolveLegacyStorageVolumeGetPath() {
        try {
            Method m = StorageVolume.class.getDeclaredMethod("getPath");
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Returns currently mounted removable StorageVolumes (USB OTG / SD cards) for one-tap SAF grant UI.
     */
    public static List<StorageVolume> getMountedRemovableVolumes(Context context) {
        List<StorageVolume> result = new ArrayList<>();
        if (context == null || Build.VERSION.SDK_INT < 24) return result;
        try {
            StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
            if (sm == null) return result;
            List<StorageVolume> all = sm.getStorageVolumes();
            if (all == null) return result;
            for (StorageVolume sv : all) {
                if (sv == null || sv.isPrimary()) continue;
                if (!sv.isRemovable()) continue;
                if (Environment.MEDIA_MOUNTED.equals(sv.getState())
                        || Environment.MEDIA_MOUNTED_READ_ONLY.equals(sv.getState())) {
                    result.add(sv);
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    public static boolean isVolumeAlreadyAuthorized(Context context, String uuid) {
        if (context == null || TextUtils.isEmpty(uuid)) return false;
        String needle = uuid.toLowerCase(Locale.US);
        for (Uri uri : getAuthorizedSafTreeUris(context)) {
            if (uri == null) continue;
            try {
                String docId = DocumentsContract.getTreeDocumentId(uri);
                String vol = extractVolumeIdFromDocId(docId);
                if (needle.equals(vol.toLowerCase(Locale.US))) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static String canonicalOrAbsolute(File f) {
        if (f == null) return null;
        try {
            return f.getCanonicalPath();
        } catch (Throwable t) {
            return f.getAbsolutePath();
        }
    }
}
