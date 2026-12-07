package app.morphe.extension.gphotos.mediascanner;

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
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Configuration and format/permission rules for the Independent Media Scanner.
 * Supports Android 10 (FYT UIS7862 head units) through Android 15+, including
 * primary external storage, removable SD/USB volumes, app-accessible external media dirs,
 * custom user directories, and Storage Access Framework (SAF) persisted document trees.
 */
public final class MediaScannerConfig {
    public static final String TAG = "MorpheMediaScanner";
    public static final String PREFS_NAME = "morphe_gphotos_media_scanner_prefs";
    public static final String KEY_CUSTOM_ROOTS = "custom_scan_roots";
    public static final String KEY_CUSTOM_SAF_URIS = "custom_saf_tree_uris";
    public static final String KEY_RESPECT_NOMEDIA_NON_DCIM = "respect_nomedia_non_dcim";
    public static final String KEY_SCAN_INTERVAL_SEC = "scan_interval_sec";
    public static final String KEY_SIMULATE_PERMISSION_LOSS = "simulate_permission_loss";

    public static final String ACTION_RESCAN = "app.morphe.gphotos.ACTION_RESCAN";

    public static final int MEDIA_TYPE_IMAGE = MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE; // 1
    public static final int MEDIA_TYPE_VIDEO = MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO; // 3

    public static final int MAX_SCAN_DEPTH = 16;
    public static final int MAX_FILES_PER_SCAN = 50000;
    public static final long MIN_VALID_FILE_SIZE_BYTES = 32L;
    public static final long LEGACY_BACKUP_SIZE_LIMIT_BYTES = 209_715_200L; // 200 MiB (0xC800000L)
    public static final long RAISED_BACKUP_SIZE_LIMIT_BYTES = 10_737_418_240L; // 10 GiB
    public static final long PARTIAL_WRITE_GRACE_MS = 1200L;
    public static final long DEFAULT_SCAN_INTERVAL_SEC = 45L;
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
            "lost+found"
    ));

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

    private static volatile List<File> testOverrideRoots = null;
    private static volatile Boolean testOverridePermissionGranted = null;
    private static volatile Boolean testOverrideBypass200MbLimit = null;

    // Lightweight permission cache to avoid repeated SharedPreferences/Binder IPC on the UI thread
    private static volatile boolean cachedStoragePermValue = false;
    private static volatile long cachedStoragePermTimestampMs = 0L;
    private static volatile boolean cachedSafPermValue = false;
    private static volatile long cachedSafPermTimestampMs = 0L;

    private MediaScannerConfig() {
    }

    /**
     * Overridden at patch time via the 'bypass200MbLimit' Patch Option when disabled.
     */
    public static boolean isBypass200MbLimitDefault() {
        return true;
    }

    /**
     * Overridden at patch time via the 'customScanRoots' Patch Option when configured.
     */
    public static String getPatchConfiguredRoots() {
        return "";
    }

    public static void setTestOverrideRoots(List<File> roots) {
        testOverrideRoots = roots;
    }

    public static void setTestOverridePermissionGranted(Boolean granted) {
        testOverridePermissionGranted = granted;
        invalidatePermissionCache();
    }

    public static void setTestOverrideBypass200MbLimit(Boolean enabled) {
        testOverrideBypass200MbLimit = enabled;
    }

    public static void invalidatePermissionCache() {
        cachedStoragePermTimestampMs = 0L;
        cachedSafPermTimestampMs = 0L;
    }

    public static boolean isBypass200MbLimitEnabled() {
        Boolean override = testOverrideBypass200MbLimit;
        return override != null ? override.booleanValue() : isBypass200MbLimitDefault();
    }

    public static boolean isWithinBackupSizeLimit(long sizeBytes) {
        if (sizeBytes < MIN_VALID_FILE_SIZE_BYTES) {
            return false;
        }
        long maxLimit = isBypass200MbLimitEnabled()
                ? RAISED_BACKUP_SIZE_LIMIT_BYTES
                : LEGACY_BACKUP_SIZE_LIMIT_BYTES;
        return sizeBytes <= maxLimit;
    }

    /**
     * Parses semicolon- or newline-separated absolute directory paths while ignoring comments.
     */
    public static List<String> parseConfiguredRoots(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return Collections.emptyList();
        }
        Set<String> result = new LinkedHashSet<>();
        String[] tokens = raw.split("[;\r\n]+");
        for (String token : tokens) {
            if (token == null) continue;
            String trimmed = token.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                result.add(trimmed);
            }
        }
        return new ArrayList<>(result);
    }

    /**
     * Returns true when invoked on Android's Main (UI) thread.
     */
    public static boolean isMainThread() {
        try {
            Looper mainLooper = Looper.getMainLooper();
            return mainLooper != null && mainLooper.getThread() == Thread.currentThread();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String getExtensionLower(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot == fileName.length() - 1) {
            return "";
        }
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

    public static boolean isIgnoredDirectoryName(String dirName) {
        if (TextUtils.isEmpty(dirName)) return true;
        String lower = dirName.toLowerCase(Locale.US);
        if (IGNORED_DIR_NAMES.contains(lower)) return true;
        return dirName.startsWith(".");
    }

    public static int resolveMediaType(String fileName, String fallbackMimeType) {
        String ext = getExtensionLower(fileName);
        if (IMAGE_EXT_TO_MIME.containsKey(ext)) {
            return MEDIA_TYPE_IMAGE;
        }
        if (VIDEO_EXT_TO_MIME.containsKey(ext)) {
            return MEDIA_TYPE_VIDEO;
        }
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
     * Computes Android MediaStore-compatible bucket_id:
     * lower-case parent directory path hashCode (identical to Google Photos ccja.h(File)).
     */
    public static int computeBucketId(String parentDirPath) {
        if (TextUtils.isEmpty(parentDirPath)) {
            return 0;
        }
        String normalized = parentDirPath.replace('\\', '/');
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized.toLowerCase(Locale.US).hashCode();
    }

    public static String computeBucketDisplayName(String parentDirPath) {
        if (TextUtils.isEmpty(parentDirPath)) {
            return "0";
        }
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
     * Computes Android 10+ MediaStore relative_path (always ending with '/').
     * For example: "/storage/emulated/0/DCIM/Camera/IMG_1.jpg" -> "DCIM/Camera/".
     */
    public static String computeRelativePath(String fullFilePath) {
        if (TextUtils.isEmpty(fullFilePath)) {
            return "DCIM/Camera/";
        }
        String normalized = fullFilePath.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        if (lastSlash <= 0) {
            return "DCIM/";
        }
        String parentPath = normalized.substring(0, lastSlash);
        String[] volumePrefixes = new String[]{
                "/storage/emulated/0/",
                "/storage/self/primary/",
                "/sdcard/",
                "/mnt/sdcard/"
        };
        for (String prefix : volumePrefixes) {
            String prefixNoSlash = prefix.substring(0, prefix.length() - 1);
            if (parentPath.equalsIgnoreCase(prefixNoSlash)) {
                return "";
            }
            if (parentPath.regionMatches(true, 0, prefix, 0, prefix.length())) {
                String rel = parentPath.substring(prefix.length());
                return rel.endsWith("/") ? rel : (rel + "/");
            }
        }
        // Check "/storage/<volume-id>/<rel>"
        if (parentPath.startsWith("/storage/")) {
            int thirdSlash = parentPath.indexOf('/', "/storage/".length());
            if (thirdSlash > 0 && thirdSlash < parentPath.length() - 1) {
                String rel = parentPath.substring(thirdSlash + 1);
                return rel.endsWith("/") ? rel : (rel + "/");
            }
        }
        // Check well-known top-level media folders
        String lower = parentPath.toLowerCase(Locale.US);
        for (String marker : new String[]{"/dcim", "/pictures", "/movies", "/download"}) {
            int idx = lower.indexOf(marker);
            if (idx >= 0) {
                String rel = parentPath.substring(idx + 1);
                return rel.endsWith("/") ? rel : (rel + "/");
            }
        }
        String bucket = computeBucketDisplayName(parentPath);
        return bucket + "/";
    }

    /**
     * Checks whether the app currently has standard runtime storage permissions
     * (READ_EXTERNAL_STORAGE on API <= 32, READ_MEDIA_IMAGES / READ_MEDIA_VIDEO on API >= 33,
     * or MANAGE_EXTERNAL_STORAGE on API >= 30).
     */
    public static boolean hasStorageRuntimePermission(Context context) {
        Boolean override = testOverridePermissionGranted;
        if (override != null) {
            return override.booleanValue();
        }
        if (context == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (cachedStoragePermTimestampMs > 0L
                && (now - cachedStoragePermTimestampMs) < PERMISSION_CACHE_TTL_MS) {
            return cachedStoragePermValue;
        }
        boolean granted = computeStorageRuntimePermission(context);
        cachedStoragePermValue = granted;
        cachedStoragePermTimestampMs = now;
        return granted;
    }

    private static boolean computeStorageRuntimePermission(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs.getBoolean(KEY_SIMULATE_PERMISSION_LOSS, false)) {
                return false;
            }
        } catch (Throwable ignored) {
        }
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
                if (hasImages || hasVideo) {
                    return true;
                }
            }
            return context.checkPermission("android.permission.READ_EXTERNAL_STORAGE", pid, uid)
                    == PackageManager.PERMISSION_GRANTED
                    || context.checkPermission("android.permission.WRITE_EXTERNAL_STORAGE", pid, uid)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Checks whether any SAF DocumentTree URI permissions are currently persisted/active.
     */
    public static boolean hasSafPersistedPermissions(Context context) {
        Boolean override = testOverridePermissionGranted;
        if (override != null && !override.booleanValue()) {
            return false;
        }
        if (context == null) return false;
        long now = System.currentTimeMillis();
        if (cachedSafPermTimestampMs > 0L
                && (now - cachedSafPermTimestampMs) < PERMISSION_CACHE_TTL_MS) {
            return cachedSafPermValue;
        }
        boolean granted = computeSafPersistedPermissions(context);
        cachedSafPermValue = granted;
        cachedSafPermTimestampMs = now;
        return granted;
    }

    private static boolean computeSafPersistedPermissions(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs.getBoolean(KEY_SIMULATE_PERMISSION_LOSS, false)) {
                return false;
            }
        } catch (Throwable ignored) {
        }
        return !getAuthorizedSafTreeUris(context).isEmpty();
    }

    /**
     * Returns true if the app has either standard runtime storage permission or valid SAF document trees.
     */
    public static boolean hasAnyMediaAccess(Context context) {
        return hasStorageRuntimePermission(context) || hasSafPersistedPermissions(context);
    }

    /**
     * Returns all user-authorized SAF tree URIs from ContentResolver.getPersistedUriPermissions()
     * and SharedPreferences.
     */
    public static List<Uri> getAuthorizedSafTreeUris(Context context) {
        if (context == null) return Collections.emptyList();
        Set<Uri> uris = new LinkedHashSet<>();
        try {
            ContentResolver resolver = context.getContentResolver();
            if (resolver != null) {
                List<UriPermission> perms = resolver.getPersistedUriPermissions();
                if (perms != null) {
                    for (UriPermission perm : perms) {
                        if (perm != null && perm.isReadPermission() && perm.getUri() != null) {
                            uris.add(perm.getUri());
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed reading persisted URI permissions", t);
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_CUSTOM_SAF_URIS, "");
            if (!TextUtils.isEmpty(raw)) {
                for (String part : raw.split("\n")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) {
                        uris.add(Uri.parse(trimmed));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new ArrayList<>(uris);
    }

    public static void addCustomScanRoot(Context context, String path) {
        if (context == null || TextUtils.isEmpty(path)) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> roots = new LinkedHashSet<>(getCustomRootStrings(prefs));
        roots.add(path.trim());
        prefs.edit().putString(KEY_CUSTOM_ROOTS, TextUtils.join("\n", roots)).apply();
    }

    public static void removeCustomScanRoot(Context context, String path) {
        if (context == null || TextUtils.isEmpty(path)) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> roots = new LinkedHashSet<>(getCustomRootStrings(prefs));
        roots.remove(path.trim());
        prefs.edit().putString(KEY_CUSTOM_ROOTS, TextUtils.join("\n", roots)).apply();
    }

    public static void addCustomSafTreeUri(Context context, Uri treeUri) {
        if (context == null || treeUri == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> uris = new LinkedHashSet<>();
        String existing = prefs.getString(KEY_CUSTOM_SAF_URIS, "");
        if (!TextUtils.isEmpty(existing)) {
            for (String s : existing.split("\n")) {
                if (!s.trim().isEmpty()) uris.add(s.trim());
            }
        }
        uris.add(treeUri.toString());
        prefs.edit().putString(KEY_CUSTOM_SAF_URIS, TextUtils.join("\n", uris)).apply();
        invalidatePermissionCache();
    }

    private static List<String> getCustomRootStrings(SharedPreferences prefs) {
        List<String> list = new ArrayList<>();
        if (prefs == null) return list;
        String raw = prefs.getString(KEY_CUSTOM_ROOTS, "");
        if (!TextUtils.isEmpty(raw)) {
            for (String line : raw.split("\n")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    list.add(trimmed);
                }
            }
        }
        return list;
    }

    /**
     * Resolves all active filesystem directories to scan when storage access is available.
     * Isolated strictly from the Main (UI) thread so Backup Settings / UI components never trigger
     * blocking volume probes or custom directory I/O.
     */
    public static List<File> getActiveFilesystemScanRoots(Context context) {
        List<File> override = testOverrideRoots;
        if (override != null) {
            if (!hasStorageRuntimePermission(context)) {
                return Collections.emptyList();
            }
            return new ArrayList<>(override);
        }

        if (isMainThread()) {
            return Collections.emptyList();
        }

        if (!hasStorageRuntimePermission(context)) {
            return Collections.emptyList();
        }

        Set<String> seenPaths = new LinkedHashSet<>();
        List<File> roots = new ArrayList<>();

        // 1. Primary external storage standard media roots: DCIM, Pictures, Movies
        List<File> volumeRoots = discoverStorageVolumeRoots(context);
        for (File volumeRoot : volumeRoots) {
            addIfDirectory(roots, seenPaths, new File(volumeRoot, "DCIM"));
            addIfDirectory(roots, seenPaths, new File(volumeRoot, "Pictures"));
            addIfDirectory(roots, seenPaths, new File(volumeRoot, "Movies"));
        }

        // 2. Standard Environment public directories
        try {
            addIfDirectory(roots, seenPaths, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM));
            addIfDirectory(roots, seenPaths, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES));
            addIfDirectory(roots, seenPaths, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES));
        } catch (Throwable ignored) {
        }

        // 3. Patch-configured custom scan roots (Patch Option: customScanRoots)
        for (String customPath : parseConfiguredRoots(getPatchConfiguredRoots())) {
            addIfDirectory(roots, seenPaths, new File(customPath));
        }

        // 4. App-specific external media directories (accessible even under scoped storage)
        if (context != null) {
            try {
                File[] mediaDirs = context.getExternalMediaDirs();
                if (mediaDirs != null) {
                    for (File dir : mediaDirs) {
                        addIfDirectory(roots, seenPaths, dir);
                    }
                }
            } catch (Throwable ignored) {
            }

            // 5. Custom user-configured roots from SharedPreferences and optional config file
            try {
                SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                for (String customPath : getCustomRootStrings(prefs)) {
                    addIfDirectory(roots, seenPaths, new File(customPath));
                }
            } catch (Throwable ignored) {
            }
            loadExternalConfigRoots(context, roots, seenPaths);
        }

        return roots;
    }

    private static List<File> discoverStorageVolumeRoots(Context context) {
        List<File> volumes = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();

        try {
            File primary = Environment.getExternalStorageDirectory();
            if (primary != null) {
                seen.add(primary.getAbsolutePath());
                volumes.add(primary);
            }
        } catch (Throwable ignored) {
        }

        // Query StorageManager for secondary/USB/SD volumes (especially on FYT UIS7862 head units)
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
                    Method getPathMethod = null;
                    if (getDirMethod == null) {
                        try {
                            getPathMethod = StorageVolume.class.getDeclaredMethod("getPath");
                            getPathMethod.setAccessible(true);
                        } catch (Throwable ignored) {
                        }
                    }
                    for (StorageVolume sv : svList) {
                        File volDir = null;
                        if (getDirMethod != null) {
                            volDir = (File) getDirMethod.invoke(sv);
                        } else if (getPathMethod != null) {
                            Object p = getPathMethod.invoke(sv);
                            if (p instanceof String) {
                                volDir = new File((String) p);
                            }
                        }
                        if (volDir != null && seen.add(volDir.getAbsolutePath())) {
                            volumes.add(volDir);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // Fallback well-known Android 10 / FYT UIS7862 paths
        String[] candidates = new String[]{
                "/storage/emulated/0",
                "/sdcard",
                "/storage/sdcard1",
                "/storage/usb0",
                "/storage/usb1",
                "/storage/usbotg"
        };
        for (String c : candidates) {
            File f = new File(c);
            if (f.isDirectory() && f.canRead() && seen.add(f.getAbsolutePath())) {
                volumes.add(f);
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
            String canonical;
            try {
                canonical = dir.getCanonicalPath();
            } catch (Throwable t) {
                canonical = dir.getAbsolutePath();
            }
            if (seen.add(canonical)) {
                list.add(dir);
            }
        } catch (Throwable ignored) {
        }
    }
}
