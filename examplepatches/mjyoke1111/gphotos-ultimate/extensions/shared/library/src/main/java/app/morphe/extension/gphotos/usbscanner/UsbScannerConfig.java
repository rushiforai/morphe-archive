package app.morphe.extension.gphotos.usbscanner;

import android.annotation.SuppressLint;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.os.Process;
import android.os.storage.*;
import android.provider.*;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.lang.reflect.Method;
import java.util.*;
import java.util.regex.*;

import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;

/** Configuration, permissions, volume discovery, clean SAF path mapping, and filename date parser. */
public final class UsbScannerConfig {
    public static final String TAG = "MorpheUsbScanner", PREFS_NAME = "morphe_usb_media_scanner_prefs",
            KEY_CUSTOM_ROOTS = "custom_scan_roots", KEY_CUSTOM_SAF_URIS = "custom_saf_tree_uris",
            KEY_ALWAYS_MIRROR = "always_mirror_mediastore", KEY_EXIF_ENRICHMENT = "exif_enrichment_enabled",
            KEY_TAG_USB_FOLDERS = "tag_usb_folder_names", KEY_USE_USB_VOLUME_NAME = "use_usb_volume_name",
            KEY_SAF_CACHE_LIMIT_MB = "saf_cache_limit_mb", KEY_RESPECT_NOMEDIA_NON_DCIM = "respect_nomedia_non_dcim",
            KEY_COOL_MODE_HASHING = "cool_mode_usb_hashing", KEY_HASHING_SPEED_MODE = "usb_hashing_speed_mode",
            KEY_HASH_ONLY_BACKED_UP = "hash_only_backed_up_folders",
            ACTION_RESCAN = "app.morphe.gphotos.ACTION_USB_RESCAN", LEGACY_ACTION_RESCAN = "app.morphe.gphotos.ACTION_RESCAN";
    public static final int HASHING_MODE_COOL = 0, HASHING_MODE_BALANCED = 1, HASHING_MODE_FAST = 2,
            MEDIA_TYPE_IMAGE = MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE,
            MEDIA_TYPE_VIDEO = MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO,
            MAX_SCAN_DEPTH = 16, MAX_FILES_PER_SCAN = 250000;
    public static final long MIN_VALID_FILE_SIZE_BYTES = 32L, LEGACY_BACKUP_SIZE_LIMIT_BYTES = 209_715_200L,
            RAISED_BACKUP_SIZE_LIMIT_BYTES = 10_737_418_240L, DEFAULT_SAF_CACHE_LIMIT_MB = 256L,
            MAX_SAF_MATERIALIZE_BYTES = 150L * 1024L * 1024L, DEFAULT_SCAN_INTERVAL_SEC = 900L,
            PERMISSION_CACHE_TTL_MS = 2000L, SYNTHETIC_ID_BASE = 900_000_000L;

    public static boolean isPatchIncluded() { return false; }
    public static boolean isBypass200MbLimitDefault() { return true; }
    public static String getPatchConfiguredRoots() { return ""; }
    public static boolean isAlwaysMirrorDefault() { return false; }

    private static final Map<String, String> IMAGE_EXT_TO_MIME = new HashMap<>(), VIDEO_EXT_TO_MIME = new HashMap<>();
    private static final Set<String> IGNORED_DIR_NAMES = new LinkedHashSet<>(Arrays.asList(
            ".thumbnails", ".trash", ".trashed", ".cache", ".git", ".svn",
            "lost+found", "$recycle.bin", "system volume information"));
    private static final Pattern PATTERN_COMPACT_DT = Pattern.compile(
            "(?:^|[^0-9])(20[0-3][0-9])(0[1-9]|1[0-2])(0[1-9]|[12][0-9]|3[01])[_\\-T]?([01][0-9]|2[0-3])([0-5][0-9])([0-5][0-9])(?:[0-9]{3})?(?:$|[^0-9])");
    private static final Pattern PATTERN_DASHED_DT = Pattern.compile(
            "(?:^|[^0-9])(20[0-3][0-9])-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])[_\\-T\\s]([01][0-9]|2[0-3])[-_:]([0-5][0-9])[-_:]([0-5][0-9])(?:$|[^0-9])");
    private static final Pattern PATTERN_DATE_ONLY = Pattern.compile(
            "(?:^|[^0-9])(20[0-3][0-9])[-_]?(0[1-9]|1[0-2])[-_]?(0[1-9]|[12][0-9]|3[01])(?:$|[^0-9])");

    static {
        putPairs(IMAGE_EXT_TO_MIME, "jpg", "image/jpeg", "jpeg", "image/jpeg", "jpe", "image/jpeg",
                "png", "image/png", "webp", "image/webp", "heic", "image/heic", "heif", "image/heif",
                "hif", "image/heif", "gif", "image/gif", "bmp", "image/bmp", "dng", "image/x-adobe-dng", "avif", "image/avif");
        putPairs(VIDEO_EXT_TO_MIME, "mp4", "video/mp4", "m4v", "video/mp4", "mov", "video/quicktime",
                "qt", "video/quicktime", "3gp", "video/3gpp", "3gpp", "video/3gpp",
                "mkv", "video/x-matroska", "webm", "video/webm", "avi", "video/x-msvideo");
    }

    private static void putPairs(Map<String, String> map, String... kv) {
        for (int i = 0; i + 1 < kv.length; i += 2) map.put(kv[i], kv[i + 1]);
    }

    public static final class SafPathInfo {
        public final String volumeId, relativePath, syntheticParentDir, syntheticDataPath, bucketDisplayName;
        public final int bucketId;

        public SafPathInfo(String volumeId, String relativePath, String syntheticParentDir,
                           String syntheticDataPath, String bucketDisplayName, int bucketId) {
            this.volumeId = volumeId; this.relativePath = relativePath; this.syntheticParentDir = syntheticParentDir;
            this.syntheticDataPath = syntheticDataPath; this.bucketDisplayName = bucketDisplayName; this.bucketId = bucketId;
        }
    }

    private static volatile boolean cachedStoragePermValue, cachedSafPermValue, cachedActiveValue;
    private static volatile long cachedStoragePermTimestampMs, cachedSafPermTimestampMs, cachedActiveTimestampMs;

    private UsbScannerConfig() {}

    public static void invalidateCache() { cachedStoragePermTimestampMs = cachedSafPermTimestampMs = cachedActiveTimestampMs = 0L; }

    public static boolean isMainThread() {
        try { Looper main = Looper.getMainLooper(); return main != null && main.getThread() == Thread.currentThread(); }
        catch (Throwable ignored) { return false; }
    }

    public static SharedPreferences getPrefs(Context context) { return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE); }

    private static boolean getBool(Context ctx, String key, boolean def) {
        if (ctx == null) return def;
        try { return getPrefs(ctx).getBoolean(key, def); } catch (Throwable ignored) { return def; }
    }

    private static void setBool(Context ctx, String key, boolean val, boolean resetCache) {
        if (ctx == null) return;
        getPrefs(ctx).edit().putBoolean(key, val).apply();
        if (resetCache) invalidateCache();
    }

    public static boolean isAlwaysMirrorEnabled(Context c) { return getBool(c, KEY_ALWAYS_MIRROR, isAlwaysMirrorDefault()); }
    public static void setAlwaysMirrorEnabled(Context c, boolean v) { setBool(c, KEY_ALWAYS_MIRROR, v, true); }
    public static boolean isExifEnrichmentEnabled(Context c) { return getBool(c, KEY_EXIF_ENRICHMENT, true); }
    public static void setExifEnrichmentEnabled(Context c, boolean v) { setBool(c, KEY_EXIF_ENRICHMENT, v, false); }
    public static boolean isTagUsbFoldersEnabled(Context c) { return getBool(c, KEY_TAG_USB_FOLDERS, true); }
    public static void setTagUsbFoldersEnabled(Context c, boolean v) { setBool(c, KEY_TAG_USB_FOLDERS, v, false); }
    public static boolean isUseUsbVolumeNameEnabled(Context c) { return getBool(c, KEY_USE_USB_VOLUME_NAME, false); }
    public static void setUseUsbVolumeNameEnabled(Context c, boolean v) { setBool(c, KEY_USE_USB_VOLUME_NAME, v, false); }
    public static boolean isHashOnlyBackedUpFoldersEnabled(Context c) { return getBool(c, KEY_HASH_ONLY_BACKED_UP, true); }
    public static void setHashOnlyBackedUpFoldersEnabled(Context c, boolean v) { setBool(c, KEY_HASH_ONLY_BACKED_UP, v, false); }
    public static boolean isRespectNomediaNonDcim(Context c) { return getBool(c, KEY_RESPECT_NOMEDIA_NON_DCIM, true); }
    public static boolean isCoolModeHashingEnabled(Context c) { return getHashingSpeedMode(c) != HASHING_MODE_FAST; }
    public static void setCoolModeHashingEnabled(Context c, boolean v) { setHashingSpeedMode(c, v ? HASHING_MODE_BALANCED : HASHING_MODE_FAST); }

    public static int getHashingSpeedMode(Context context) {
        if (context == null) return HASHING_MODE_BALANCED;
        try {
            SharedPreferences p = getPrefs(context);
            if (p.contains(KEY_HASHING_SPEED_MODE)) return Math.max(HASHING_MODE_COOL, Math.min(HASHING_MODE_FAST, p.getInt(KEY_HASHING_SPEED_MODE, HASHING_MODE_BALANCED)));
            if (p.contains(KEY_COOL_MODE_HASHING) && !p.getBoolean(KEY_COOL_MODE_HASHING, true)) return HASHING_MODE_FAST;
        } catch (Throwable ignored) {}
        return HASHING_MODE_BALANCED;
    }

    public static void setHashingSpeedMode(Context context, int mode) {
        if (context == null) return;
        int clamped = Math.max(HASHING_MODE_COOL, Math.min(HASHING_MODE_FAST, mode));
        getPrefs(context).edit().putInt(KEY_HASHING_SPEED_MODE, clamped).putBoolean(KEY_COOL_MODE_HASHING, clamped != HASHING_MODE_FAST).apply();
    }

    public static String getHashingSpeedLabel(int mode) {
        return mode == HASHING_MODE_COOL ? "Cool (20 MB/s)" : (mode == HASHING_MODE_FAST ? "Fast (Uncapped)" : "Balanced (35 MB/s)");
    }

    public static String computeVolumeNameForSaf(String volumeId, boolean useRealVolumeName) {
        return (!useRealVolumeName || TextUtils.isEmpty(volumeId) || "primary".equalsIgnoreCase(volumeId)) ? "external_primary" : volumeId.toLowerCase(Locale.US);
    }

    public static long getSafCacheLimitBytes(Context context) {
        long mb = DEFAULT_SAF_CACHE_LIMIT_MB;
        if (context != null) try { mb = Math.max(64L, getPrefs(context).getLong(KEY_SAF_CACHE_LIMIT_MB, DEFAULT_SAF_CACHE_LIMIT_MB)); } catch (Throwable ignored) {}
        return mb * 1024L * 1024L;
    }

    public static boolean isScannerActive(Context context) {
        if (context == null) return false;
        long now = System.currentTimeMillis();
        if (cachedActiveTimestampMs > 0L && (now - cachedActiveTimestampMs) < PERMISSION_CACHE_TTL_MS) return cachedActiveValue;
        boolean active = isAlwaysMirrorEnabled(context) || hasSafPersistedPermissions(context) || !parseConfiguredRoots(getPatchConfiguredRoots()).isEmpty();
        if (!active) try { active = !getCustomRootStrings(getPrefs(context)).isEmpty(); } catch (Throwable ignored) {}
        if (!active) { File extCfg = new File("/storage/emulated/0/DCIM/.morphe_scanner_roots.txt"); active = extCfg.isFile() && extCfg.length() > 0L; }
        cachedActiveTimestampMs = now;
        return cachedActiveValue = active;
    }

    public static boolean isWithinBackupSizeLimit(long sizeBytes) {
        return sizeBytes >= MIN_VALID_FILE_SIZE_BYTES
                && sizeBytes <= (isBypass200MbLimitDefault() ? RAISED_BACKUP_SIZE_LIMIT_BYTES : LEGACY_BACKUP_SIZE_LIMIT_BYTES);
    }

    private static List<String> parseTokens(String raw, String splitRe, boolean skipComments) {
        if (TextUtils.isEmpty(raw)) return Collections.emptyList();
        Set<String> out = new LinkedHashSet<>();
        for (String tok : raw.split(splitRe)) if (tok != null) {
            String t = tok.trim();
            if (!t.isEmpty() && (!skipComments || !t.startsWith("#"))) out.add(t);
        }
        return new ArrayList<>(out);
    }

    public static List<String> parseConfiguredRoots(String raw) { return parseTokens(raw, "[;\r\n]+", true); }

    public static String getExtensionLower(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        return (dot <= 0 || dot == fileName.length() - 1) ? "" : fileName.substring(dot + 1).toLowerCase(Locale.US);
    }

    public static String getTitleFromFileName(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    public static boolean isTemporaryOrHiddenFile(String fileName) {
        if (TextUtils.isEmpty(fileName) || fileName.startsWith(".")) return true;
        String lower = fileName.toLowerCase(Locale.US);
        return lower.endsWith(".tmp") || lower.endsWith(".part") || lower.endsWith(".crdownload") || lower.endsWith(".temp") || lower.startsWith(".pending-");
    }

    public static boolean isIgnoredDirectoryName(String dirName, boolean isRootOfRemovableVolume) {
        if (TextUtils.isEmpty(dirName) || dirName.startsWith(".")) return true;
        String lower = dirName.toLowerCase(Locale.US);
        return IGNORED_DIR_NAMES.contains(lower) || (isRootOfRemovableVolume && "android".equals(lower));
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
        String ext = getExtensionLower(fileName), mapped = IMAGE_EXT_TO_MIME.get(ext);
        if (mapped == null) mapped = VIDEO_EXT_TO_MIME.get(ext);
        if (mapped != null) return mapped;
        return (!TextUtils.isEmpty(providedMimeType) && (providedMimeType.startsWith("image/") || providedMimeType.startsWith("video/"))) ? providedMimeType : null;
    }

    public static long parseDateFromFileName(String fileName) {
        if (TextUtils.isEmpty(fileName)) return 0L;
        try {
            for (Pattern p : new Pattern[]{PATTERN_DASHED_DT, PATTERN_COMPACT_DT}) {
                Matcher m = p.matcher(fileName);
                if (m.find()) return buildTimestampMs(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
                        Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4)), Integer.parseInt(m.group(5)), Integer.parseInt(m.group(6)));
            }
            Matcher m = PATTERN_DATE_ONLY.matcher(fileName);
            if (m.find()) return buildTimestampMs(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), 12, 0, 0);
        } catch (Throwable ignored) {}
        return 0L;
    }

    private static long buildTimestampMs(int y, int mo, int d, int h, int mi, int s) {
        if (y < 2000 || y > 2039 || mo < 1 || mo > 12 || d < 1 || d > 31) return 0L;
        Calendar cal = Calendar.getInstance();
        cal.set(y, mo - 1, d, h, mi, s); cal.set(Calendar.MILLISECOND, 0);
        long ts = cal.getTimeInMillis();
        return (ts > 946_684_800_000L && ts <= System.currentTimeMillis() + 86_400_000L) ? ts : 0L;
    }

    private static String normalizeDir(String path) {
        String n = path.replace('\\', '/');
        return (n.length() > 1 && n.endsWith("/")) ? n.substring(0, n.length() - 1) : n;
    }

    public static int computeBucketId(String parentDirPath) { return TextUtils.isEmpty(parentDirPath) ? 0 : normalizeDir(parentDirPath).toLowerCase(Locale.US).hashCode(); }

    public static String computeBucketDisplayName(String parentDirPath) {
        if (TextUtils.isEmpty(parentDirPath)) return "0";
        String n = normalizeDir(parentDirPath);
        int slash = n.lastIndexOf('/');
        return (slash >= 0 && slash < n.length() - 1) ? n.substring(slash + 1) : n;
    }

    public static SafPathInfo buildCleanSafPathInfo(String volumeIdRaw, String folderWithinVolume, String displayName, boolean tagUsbFolder) {
        String vol = sanitizeSegment(volumeIdRaw);
        if (TextUtils.isEmpty(vol)) vol = "USB";
        boolean isPrimary = "primary".equalsIgnoreCase(vol);
        String cleanSub = folderWithinVolume == null ? "" : folderWithinVolume.replace('\\', '/').trim();
        int colonIdx = cleanSub.indexOf(':');
        if (colonIdx >= 0) cleanSub = cleanSub.substring(colonIdx + 1);
        cleanSub = trimSlashes(cleanSub);

        String syntheticParent, relativePath, baseFolderName;
        if (isPrimary) {
            syntheticParent = cleanSub.isEmpty() ? "/storage/emulated/0" : ("/storage/emulated/0/" + cleanSub);
            relativePath = cleanSub.isEmpty() ? "" : (cleanSub + "/");
            baseFolderName = cleanSub.isEmpty() ? "Internal" : computeBucketDisplayName(syntheticParent);
        } else {
            syntheticParent = cleanSub.isEmpty() ? ("/storage/" + vol) : ("/storage/" + vol + "/" + cleanSub);
            relativePath = cleanSub.isEmpty() ? ("USB/" + vol + "/") : ("USB/" + vol + "/" + cleanSub + "/");
            baseFolderName = cleanSub.isEmpty() ? vol : computeBucketDisplayName(syntheticParent);
        }
        String bucketName = (!isPrimary && tagUsbFolder) ? (baseFolderName + " (USB)") : baseFolderName;
        return new SafPathInfo(vol, relativePath, syntheticParent, syntheticParent + "/" + displayName, bucketName, computeBucketId(syntheticParent));
    }

    private static String trimSlashes(String s) {
        while (s.startsWith("/")) s = s.substring(1);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    public static String extractVolumeIdFromDocId(String docId) {
        if (TextUtils.isEmpty(docId)) return "USB";
        int colon = docId.indexOf(':');
        return sanitizeSegment(colon > 0 ? docId.substring(0, colon) : docId);
    }

    public static String extractSubPathFromDocId(String docId) {
        if (TextUtils.isEmpty(docId)) return "";
        int colon = docId.indexOf(':');
        return (colon < 0 || colon >= docId.length() - 1) ? "" : trimSlashes(docId.substring(colon + 1).replace('\\', '/').trim());
    }

    public static String formatFriendlySafLabel(Uri treeUri) {
        if (treeUri == null) return "Unknown Folder";
        try {
            String docId = DocumentsContract.getTreeDocumentId(treeUri), vol = extractVolumeIdFromDocId(docId), sub = extractSubPathFromDocId(docId);
            if ("primary".equalsIgnoreCase(vol)) return sub.isEmpty() ? "Internal Storage (Root)" : ("Internal / " + sub);
            return sub.isEmpty() ? ("USB " + vol + " (Entire Drive)") : ("USB " + vol + " / " + sub);
        } catch (Throwable ignored) { return treeUri.toString(); }
    }

    private static String sanitizeSegment(String s) { return s == null ? "" : s.replace(":", "").replace("/", "").replace("\\", "").trim(); }

    public static String computeRelativePath(String fullFilePath) {
        if (TextUtils.isEmpty(fullFilePath)) return "DCIM/Camera/";
        String normalized = fullFilePath.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        if (lastSlash <= 0) return "DCIM/";
        String parentPath = normalized.substring(0, lastSlash);
        for (String prefix : new String[]{"/storage/emulated/0/", "/storage/self/primary/", "/sdcard/", "/mnt/sdcard/"}) {
            if (parentPath.equalsIgnoreCase(prefix.substring(0, prefix.length() - 1))) return "";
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

    private static boolean hasPerm(Context ctx, int pid, int uid, String... perms) {
        for (String p : perms) if (ctx.checkPermission(p, pid, uid) == PackageManager.PERMISSION_GRANTED) return true;
        return false;
    }

    public static boolean hasStorageRuntimePermission(Context context) {
        if (context == null) return false;
        long now = System.currentTimeMillis();
        if (cachedStoragePermTimestampMs > 0L && (now - cachedStoragePermTimestampMs) < PERMISSION_CACHE_TTL_MS) return cachedStoragePermValue;
        boolean granted = false;
        try { if (Build.VERSION.SDK_INT >= 30 && Environment.isExternalStorageManager()) granted = true; } catch (Throwable ignored) {}
        if (!granted) try {
            int pid = Process.myPid(), uid = Process.myUid();
            if (Build.VERSION.SDK_INT >= 33) granted = hasPerm(context, pid, uid, "android.permission.READ_MEDIA_IMAGES", "android.permission.READ_MEDIA_VIDEO");
            if (!granted && Build.VERSION.SDK_INT >= 34) granted = hasPerm(context, pid, uid, "android.permission.READ_MEDIA_VISUAL_USER_SELECTED");
            if (!granted) granted = hasPerm(context, pid, uid, "android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE");
        } catch (Throwable ignored) {}
        cachedStoragePermTimestampMs = now;
        return cachedStoragePermValue = granted;
    }

    public static boolean hasSafPersistedPermissions(Context context) {
        if (context == null) return false;
        long now = System.currentTimeMillis();
        if (cachedSafPermTimestampMs > 0L && (now - cachedSafPermTimestampMs) < PERMISSION_CACHE_TTL_MS) return cachedSafPermValue;
        cachedSafPermTimestampMs = now;
        return cachedSafPermValue = !getAuthorizedSafTreeUris(context).isEmpty();
    }

    public static boolean hasAnyMediaAccess(Context context) { return hasStorageRuntimePermission(context) || hasSafPersistedPermissions(context); }

    public static List<Uri> getAuthorizedSafTreeUris(Context context) {
        if (context == null) return Collections.emptyList();
        Set<Uri> validPersisted = new LinkedHashSet<>();
        try {
            ContentResolver resolver = context.getContentResolver();
            List<UriPermission> perms = resolver != null ? resolver.getPersistedUriPermissions() : null;
            if (perms != null) for (UriPermission perm : perms) if (perm != null && perm.isReadPermission() && perm.getUri() != null) validPersisted.add(perm.getUri());
        } catch (Throwable t) { Log.w(TAG, "Failed reading persisted URI permissions", t); }
        try {
            SharedPreferences prefs = getPrefs(context);
            String raw = prefs.getString(KEY_CUSTOM_SAF_URIS, "");
            if (!TextUtils.isEmpty(raw)) {
                Set<String> validStrs = new LinkedHashSet<>(), kept = new LinkedHashSet<>();
                for (Uri u : validPersisted) validStrs.add(u.toString());
                boolean pruned = false;
                for (String t : parseTokens(raw, "\n", false)) { if (validStrs.contains(t)) kept.add(t); else pruned = true; }
                if (pruned) prefs.edit().putString(KEY_CUSTOM_SAF_URIS, TextUtils.join("\n", kept)).apply();
            }
        } catch (Throwable ignored) {}
        return new ArrayList<>(validPersisted);
    }

    private static void editLinePref(Context context, String key, String entry, boolean add) {
        if (context == null || TextUtils.isEmpty(entry)) return;
        SharedPreferences prefs = getPrefs(context);
        Set<String> lines = new LinkedHashSet<>(parseTokens(prefs.getString(key, ""), "\n", false));
        if (add) lines.add(entry.trim()); else lines.remove(entry.trim());
        prefs.edit().putString(key, TextUtils.join("\n", lines)).apply();
        invalidateCache();
    }

    public static void addCustomSafTreeUri(Context c, Uri u) { if (u != null) editLinePref(c, KEY_CUSTOM_SAF_URIS, u.toString(), true); }

    public static void removeSafTreeUri(Context c, Uri u) {
        if (c == null || u == null) return;
        try { c.getContentResolver().releasePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Throwable ignored) {}
        editLinePref(c, KEY_CUSTOM_SAF_URIS, u.toString(), false);
    }

    public static void addCustomScanRoot(Context c, String path) { editLinePref(c, KEY_CUSTOM_ROOTS, path, true); }
    public static void removeCustomScanRoot(Context c, String path) { editLinePref(c, KEY_CUSTOM_ROOTS, path, false); }
    public static List<String> getCustomRootStrings(SharedPreferences prefs) { return prefs == null ? Collections.emptyList() : parseTokens(prefs.getString(KEY_CUSTOM_ROOTS, ""), "\n", false); }

    public static List<File> getActiveFilesystemScanRoots(Context context) {
        if (isMainThread() || !hasStorageRuntimePermission(context)) return Collections.emptyList();
        Set<String> seen = new LinkedHashSet<>();
        List<File> roots = new ArrayList<>();
        File primary = null;
        try { primary = Environment.getExternalStorageDirectory(); } catch (Throwable ignored) {}
        if (primary != null) for (String sub : new String[]{"DCIM", "Pictures", "Movies"}) addIfDirectory(roots, seen, new File(primary, sub));
        for (File vol : discoverRemovableVolumes(context, canonicalOrAbsolute(primary))) addIfDirectory(roots, seen, vol);
        for (String p : parseConfiguredRoots(getPatchConfiguredRoots())) addIfDirectory(roots, seen, new File(p));
        if (context != null) {
            try { for (String p : getCustomRootStrings(getPrefs(context))) addIfDirectory(roots, seen, new File(p)); } catch (Throwable ignored) {}
            for (File cfg : new File[]{new File(context.getFilesDir(), "morphe_scanner_roots.txt"), new File("/storage/emulated/0/DCIM/.morphe_scanner_roots.txt")}) {
                for (String t : parseTokens(LocalLibraryIndex.readUtf8File(cfg), "\n", true)) addIfDirectory(roots, seen, new File(t));
            }
        }
        return roots;
    }

    @SuppressLint({"DiscouragedPrivateApi", "SoonBlockedPrivateApi"})
    private static List<File> discoverRemovableVolumes(Context context, String primaryCanonical) {
        List<File> volumes = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (primaryCanonical != null) seen.add(primaryCanonical);
        if (context != null && Build.VERSION.SDK_INT >= 24) {
            try {
                StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
                Method getDir = null, getPath = null;
                try { getDir = StorageVolume.class.getMethod("getDirectory"); } catch (NoSuchMethodException ignored) {}
                if (getDir == null && Build.VERSION.SDK_INT < 30) try { getPath = StorageVolume.class.getDeclaredMethod("getPath"); getPath.setAccessible(true); } catch (Throwable ignored) {}
                List<StorageVolume> svList = sm != null ? sm.getStorageVolumes() : null;
                if (svList != null) for (StorageVolume sv : svList) {
                    if (sv == null || sv.isPrimary()) continue;
                    addIfDirectory(volumes, seen, getDir != null ? (File) getDir.invoke(sv) : (getPath != null && getPath.invoke(sv) instanceof String ? new File((String) getPath.invoke(sv)) : null));
                }
            } catch (Throwable ignored) {}
        }
        for (String path : new String[]{"/storage/sdcard1", "/storage/usb0", "/storage/usb1", "/storage/usbotg"}) addIfDirectory(volumes, seen, new File(path));
        return volumes;
    }

    private static void addIfDirectory(List<File> list, Set<String> seen, File dir) {
        if (dir == null) return;
        try { if (dir.isDirectory() && dir.canRead()) { String c = canonicalOrAbsolute(dir); if (c != null && seen.add(c)) list.add(dir); } }
        catch (Throwable ignored) {}
    }

    public static List<StorageVolume> getMountedRemovableVolumes(Context context) {
        List<StorageVolume> result = new ArrayList<>();
        if (context == null || Build.VERSION.SDK_INT < 24) return result;
        try {
            StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
            List<StorageVolume> all = sm != null ? sm.getStorageVolumes() : null;
            if (all != null) for (StorageVolume sv : all) {
                if (sv != null && !sv.isPrimary() && sv.isRemovable() && (Environment.MEDIA_MOUNTED.equals(sv.getState()) || Environment.MEDIA_MOUNTED_READ_ONLY.equals(sv.getState()))) result.add(sv);
            }
        } catch (Throwable ignored) {}
        return result;
    }

    public static boolean isVolumeAlreadyAuthorized(Context context, String uuid) {
        if (context == null || TextUtils.isEmpty(uuid)) return false;
        String needle = uuid.toLowerCase(Locale.US);
        for (Uri uri : getAuthorizedSafTreeUris(context)) if (uri != null) try {
            if (needle.equals(extractVolumeIdFromDocId(DocumentsContract.getTreeDocumentId(uri)).toLowerCase(Locale.US))) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private static String canonicalOrAbsolute(File f) {
        if (f == null) return null;
        try { return f.getCanonicalPath(); } catch (Throwable t) { return f.getAbsolutePath(); }
    }
}
