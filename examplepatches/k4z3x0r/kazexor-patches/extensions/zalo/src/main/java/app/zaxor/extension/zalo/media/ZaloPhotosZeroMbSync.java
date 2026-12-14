/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Zero-MB Google Photos Mod Media Sync Bridge for Zalo Aurora.
 *
 * <p>Zalo's built-in "Backup photos to Google Drive" uploads directly to Google Drive's
 * {@code drive.appdata} quota (always counted toward 15 GB storage). This bridge instead exports
 * Zalo's locally cached chat photos and videos into the shared {@code Pictures/Zalo} and
 * {@code Movies/Zalo} MediaStore folders (SHA-256 deduplicated, filtering out stickers, avatars,
 * thumbnails, and databases) so a Pixel XL-spoofed Google Photos app can back up all Zalo photos
 * and videos at Original Quality using 0 MB of Google Drive storage.
 *
 * <p>100% Non-Root, Android API 26–37 compile-clean, strictly opt-in ({@code default = false}).
 */
public final class ZaloPhotosZeroMbSync {
    private static final String TAG = "ZaloPhotosZeroMbSync";
    private static final String GOOGLE_PHOTOS_PKG = "com.google.android.apps.photos";
    private static final String MANIFEST_FILE = "zaxor_photos_zero_mb_synced.txt";
    private static final String PREF_LAST_AUTO_SYNC_MS = "zaxor_photos_zero_mb_last_auto_ms";
    private static final String PREF_TOTAL_PHOTOS = "zaxor_photos_zero_mb_total_photos";
    private static final String PREF_TOTAL_VIDEOS = "zaxor_photos_zero_mb_total_videos";
    private static final long AUTO_SYNC_INTERVAL_MS = 30L * 60L * 1000L; // 30 minutes
    private static final long INSTANT_PAUSE_DEBOUNCE_MS = 15_000L;       // 15 seconds on background
    private static final int MAX_DEPTH = 6;
    private static final int MAX_SCAN_FILES = 12_000;
    private static final int MAX_EXPORT_PER_RUN = 250;
    private static final int MAX_HASH_HISTORY = 10_000;

    static final long MIN_IMAGE_BYTES = 24L * 1024L;         // 24 KB (excludes tiny thumbs/stickers)
    static final long MAX_IMAGE_BYTES = 50L * 1024L * 1024L; // 50 MB
    static final long MIN_WEBP_IMAGE_BYTES = 64L * 1024L;    // 64 KB (excludes animated/static WebP stickers)
    static final long MIN_VIDEO_BYTES = 100L * 1024L;        // 100 KB
    static final long MAX_VIDEO_BYTES = 500L * 1024L * 1024L; // 500 MB

    private static final String[] EXCLUDED_PATH_TOKENS = {
        "sticker", "emoticon", "emoji", "avatar", "thumb", "icon",
        "shared_prefs", "databases", "zaxor_", "recalled", "webview",
        "code_cache", "lib", "oat", "dex", "tmp", "temp", "log", "crash",
        "font", "theme", "voice", "audio", "ringtone", "sound"
    };

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-photos-zero-mb-sync");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY + 1);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    private ZaloPhotosZeroMbSync() { }

    public enum MediaKind {
        NONE,
        JPEG,
        PNG,
        WEBP,
        MP4
    }

    public static final class SyncResult {
        public final int scannedFiles;
        public final int exportedPhotos;
        public final int exportedVideos;
        public final int skippedDuplicates;
        public final int failedFiles;

        public SyncResult(int scannedFiles, int exportedPhotos, int exportedVideos,
                          int skippedDuplicates, int failedFiles) {
            this.scannedFiles = scannedFiles;
            this.exportedPhotos = exportedPhotos;
            this.exportedVideos = exportedVideos;
            this.skippedDuplicates = skippedDuplicates;
            this.failedFiles = failedFiles;
        }
    }

    public static boolean isAutoSyncEnabled(Context context) {
        if (context == null) return false;
        return ZaxorPrefs.bool(context, ZaxorPrefs.PHOTOS_ZERO_MB_AUTO_SYNC, false);
    }

    public static boolean isIncludeVideosEnabled(Context context) {
        if (context == null) return true;
        return ZaxorPrefs.bool(context, ZaxorPrefs.PHOTOS_ZERO_MB_INCLUDE_VIDEOS, true);
    }

    /** Pure-JVM path filter excluding stickers, avatars, thumbs, databases, and private extension files. */
    public static boolean isExcludedPath(String relativeOrAbsPath) {
        if (relativeOrAbsPath == null || relativeOrAbsPath.isEmpty()) return true;
        String lower = relativeOrAbsPath.toLowerCase(Locale.ROOT);
        for (String token : EXCLUDED_PATH_TOKENS) {
            if (lower.contains(token)) return true;
        }
        return lower.endsWith(".db") || lower.endsWith(".sqlite") || lower.endsWith(".json")
            || lower.endsWith(".xml") || lower.endsWith(".txt") || lower.endsWith(".tmp")
            || lower.endsWith(".nomedia") || lower.endsWith(".kxv") || lower.endsWith(".kxbackup");
    }

    /** Pure-JVM magic-byte sniffer recognizing JPEG, PNG, WebP, and ISO BMFF MP4/MOV containers. */
    public static MediaKind sniffMediaKind(byte[] header, int len, long fileBytes, boolean includeVideos) {
        if (header == null || len < 12) return MediaKind.NONE;
        // JPEG: FF D8 FF
        if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
            return (fileBytes >= MIN_IMAGE_BYTES && fileBytes <= MAX_IMAGE_BYTES) ? MediaKind.JPEG : MediaKind.NONE;
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if ((header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47
                && header[4] == 0x0D && header[5] == 0x0A && header[6] == 0x1A && header[7] == 0x0A) {
            return (fileBytes >= MIN_IMAGE_BYTES && fileBytes <= MAX_IMAGE_BYTES) ? MediaKind.PNG : MediaKind.NONE;
        }
        // WEBP: RIFF....WEBP (require larger minimum to skip stickers)
        if (header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return (fileBytes >= MIN_WEBP_IMAGE_BYTES && fileBytes <= MAX_IMAGE_BYTES) ? MediaKind.WEBP : MediaKind.NONE;
        }
        // MP4 / MOV: ....ftyp
        if (includeVideos && header[4] == 'f' && header[5] == 't' && header[6] == 'y' && header[7] == 'p') {
            return (fileBytes >= MIN_VIDEO_BYTES && fileBytes <= MAX_VIDEO_BYTES) ? MediaKind.MP4 : MediaKind.NONE;
        }
        return MediaKind.NONE;
    }

    static MediaKind inspectFileKind(File file, boolean includeVideos) {
        if (file == null || !file.isFile() || !file.canRead()) return MediaKind.NONE;
        long len = file.length();
        if (len < MIN_IMAGE_BYTES || len > MAX_VIDEO_BYTES) return MediaKind.NONE;
        byte[] header = new byte[16];
        try (InputStream in = new FileInputStream(file)) {
            int read = in.read(header);
            return sniffMediaKind(header, read, len, includeVideos);
        } catch (IOException ignored) {
            return MediaKind.NONE;
        }
    }

    static String sha256Hex(File file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[16 * 1024];
            try (InputStream in = new FileInputStream(file)) {
                int n;
                while ((n = in.read(buf)) > 0) {
                    md.update(buf, 0, n);
                }
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IOException("SHA-256 unavailable", impossible);
        }
    }

    static String extensionFor(MediaKind kind) {
        switch (kind) {
            case JPEG: return ".jpg";
            case PNG: return ".png";
            case WEBP: return ".webp";
            case MP4: return ".mp4";
            default: return "";
        }
    }

    static String mimeFor(MediaKind kind) {
        switch (kind) {
            case JPEG: return "image/jpeg";
            case PNG: return "image/png";
            case WEBP: return "image/webp";
            case MP4: return "video/mp4";
            default: return "application/octet-stream";
        }
    }

    /** Pure-JVM candidate collector over app-private cache/media directories. */
    static List<File> collectMediaCandidates(boolean includeVideos, File... roots) {
        List<File> out = new ArrayList<>();
        int[] visited = { 0 };
        for (File root : roots) {
            if (root == null || !root.isDirectory()) continue;
            scanDir(root, 0, includeVideos, visited, out);
            if (visited[0] >= MAX_SCAN_FILES) break;
        }
        return out;
    }

    private static void scanDir(File dir, int depth, boolean includeVideos, int[] visited, List<File> out) {
        if (depth > MAX_DEPTH || visited[0] >= MAX_SCAN_FILES) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (visited[0] >= MAX_SCAN_FILES) return;
            if (child == null) continue;
            if (isExcludedPath(child.getName())) continue;
            if (child.isDirectory()) {
                scanDir(child, depth + 1, includeVideos, visited, out);
            } else if (child.isFile()) {
                visited[0]++;
                if (inspectFileKind(child, includeVideos) != MediaKind.NONE) {
                    out.add(child);
                }
            }
        }
    }

    static LinkedHashSet<String> loadSyncedHashes(File manifestFile) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        if (manifestFile == null || !manifestFile.isFile()) return set;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(manifestFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null && set.size() < MAX_HASH_HISTORY) {
                String trimmed = line.trim();
                if (trimmed.length() == 64) {
                    set.add(trimmed);
                }
            }
        } catch (Throwable ignored) { }
        return set;
    }

    static void saveSyncedHashes(File manifestFile, LinkedHashSet<String> hashes) {
        if (manifestFile == null) return;
        try {
            while (hashes.size() > MAX_HASH_HISTORY) {
                String first = hashes.iterator().next();
                hashes.remove(first);
            }
            StringBuilder sb = new StringBuilder(hashes.size() * 65);
            for (String h : hashes) {
                if (h != null && h.length() == 64) {
                    sb.append(h).append('\n');
                }
            }
            File tmp = new File(manifestFile.getParentFile(), manifestFile.getName() + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
            if (manifestFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                manifestFile.delete();
            }
            if (!tmp.renameTo(manifestFile)) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (Throwable ignored) { }
    }

    /** Pure-JVM check for whether an auto-sync cycle is due. */
    public static boolean isAutoSyncDue(boolean enabled, boolean masterPaused, long nowMs, long lastSyncMs) {
        return enabled && !masterPaused && (nowMs - lastSyncMs >= AUTO_SYNC_INTERVAL_MS);
    }

    /** Pure-JVM check for instant background-pause sync (15s debounce) when Auto-Sync is enabled. */
    public static boolean isInstantPauseSyncDue(boolean enabled, boolean masterPaused, long nowMs, long lastSyncMs) {
        return enabled && !masterPaused && (nowMs - lastSyncMs >= INSTANT_PAUSE_DEBOUNCE_MS);
    }

    /** Non-blocking startup hook invoked from {@code WaveVZaloSuite}. */
    public static void runStartupSyncIfDue(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!isAutoSyncDue(
                isAutoSyncEnabled(app),
                ZaxorPrefs.isMasterPaused(app),
                System.currentTimeMillis(),
                ZaxorPrefs.of(app).getLong(PREF_LAST_AUTO_SYNC_MS, 0L))) {
            return;
        }
        runSyncAsync(app, false, null);
    }

    /** Instant debounced background sync invoked when leaving a Zalo screen so Google Photos Mod gets new media immediately. */
    public static void onAppBackgrounded(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!isInstantPauseSyncDue(
                isAutoSyncEnabled(app),
                ZaxorPrefs.isMasterPaused(app),
                System.currentTimeMillis(),
                ZaxorPrefs.of(app).getLong(PREF_LAST_AUTO_SYNC_MS, 0L))) {
            return;
        }
        runSyncAsync(app, false, null);
    }

    /** Runs a deduplicated export pass off the main thread. */
    public static void runSyncAsync(Context context, boolean manual, SyncCallback callback) {
        if (context == null) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!RUNNING.compareAndSet(false, true)) {
            if (manual && callback != null) {
                MAIN.post(() -> callback.onFinished(null, true));
            }
            return;
        }
        IO.submit(() -> {
            SyncResult res = null;
            try {
                boolean includeVideos = isIncludeVideosEnabled(app);
                res = syncBlocking(app, includeVideos);
                long now = System.currentTimeMillis();
                ZaxorPrefs.of(app).edit()
                    .putLong(PREF_LAST_AUTO_SYNC_MS, now)
                    .putInt(PREF_TOTAL_PHOTOS, ZaxorPrefs.of(app).getInt(PREF_TOTAL_PHOTOS, 0) + res.exportedPhotos)
                    .putInt(PREF_TOTAL_VIDEOS, ZaxorPrefs.of(app).getInt(PREF_TOTAL_VIDEOS, 0) + res.exportedVideos)
                    .apply();
                if (res.exportedPhotos > 0 || res.exportedVideos > 0) {
                    ZaxorLog.i(Patch.CORE, TAG,
                        "Synced " + res.exportedPhotos + " photos, " + res.exportedVideos
                            + " videos to Pictures/Zalo & Movies/Zalo (skippedDup=" + res.skippedDuplicates + ")");
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.CORE, TAG, "Zero-MB Photos sync failed", failure);
            } finally {
                RUNNING.set(false);
                final SyncResult finalRes = res;
                if (callback != null) {
                    MAIN.post(() -> callback.onFinished(finalRes, false));
                }
            }
        });
    }

    public interface SyncCallback {
        void onFinished(SyncResult result, boolean alreadyRunning);
    }

    private static SyncResult syncBlocking(Context app, boolean includeVideos) {
        File manifestFile = new File(app.getFilesDir(), MANIFEST_FILE);
        LinkedHashSet<String> knownHashes = loadSyncedHashes(manifestFile);
        List<File> candidates = collectMediaCandidates(
            includeVideos,
            app.getExternalFilesDir(null),
            app.getExternalCacheDir(),
            app.getCacheDir(),
            app.getFilesDir()
        );
        int exportedPhotos = 0;
        int exportedVideos = 0;
        int skippedDup = 0;
        int failed = 0;
        boolean manifestDirty = false;
        SimpleDateFormat stampFmt = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);

        for (File file : candidates) {
            if (exportedPhotos + exportedVideos >= MAX_EXPORT_PER_RUN) break;
            try {
                MediaKind kind = inspectFileKind(file, includeVideos);
                if (kind == MediaKind.NONE) continue;
                String hash = sha256Hex(file);
                if (knownHashes.contains(hash)) {
                    skippedDup++;
                    continue;
                }
                String stamp = stampFmt.format(new Date(file.lastModified() > 0L ? file.lastModified() : System.currentTimeMillis()));
                String displayName = "Zalo_PhotosSync_" + stamp + "_" + hash.substring(0, 8) + extensionFor(kind);
                MediaStoreWriter.Source source = out -> {
                    byte[] buf = new byte[32 * 1024];
                    try (InputStream in = new FileInputStream(file)) {
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                        }
                    }
                };
                if (kind == MediaKind.MP4) {
                    MediaStoreWriter.saveVideo(app, displayName, source);
                    exportedVideos++;
                } else {
                    MediaStoreWriter.saveImage(app, displayName, mimeFor(kind), source);
                    exportedPhotos++;
                }
                knownHashes.add(hash);
                manifestDirty = true;
            } catch (Throwable ignored) {
                failed++;
            }
        }
        if (manifestDirty) {
            saveSyncedHashes(manifestFile, knownHashes);
        }
        return new SyncResult(candidates.size(), exportedPhotos, exportedVideos, skippedDup, failed);
    }

    /** Detects installed Google Photos (official or Pixel XL mod package). */
    public static String detectGooglePhotosPackage(Context context) {
        if (context == null) return null;
        PackageManager pm = context.getPackageManager();
        if (pm == null) return null;
        String[] candidates = {
            GOOGLE_PHOTOS_PKG,
            "com.google.android.apps.photos.x0r",
            "com.google.android.apps.photos.aurora"
        };
        for (String pkg : candidates) {
            try {
                pm.getPackageInfo(pkg, 0);
                return pkg;
            } catch (PackageManager.NameNotFoundException ignored) { }
        }
        return null;
    }

    public static boolean openGooglePhotosApp(Context context) {
        if (context == null) return false;
        String pkg = detectGooglePhotosPackage(context);
        if (pkg == null) return false;
        try {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch == null) return false;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(launch);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String summaryLine(Context context, boolean vietnamese) {
        if (context == null) return "";
        int photos = ZaxorPrefs.of(context).getInt(PREF_TOTAL_PHOTOS, 0);
        int videos = ZaxorPrefs.of(context).getInt(PREF_TOTAL_VIDEOS, 0);
        boolean autoOn = isAutoSyncEnabled(context);
        String photosPkg = detectGooglePhotosPackage(context);
        if (vietnamese) {
            String autoStr = autoOn ? "Tự động: BẬT" : "Tự động: TẮT";
            String appStr = photosPkg != null ? "Đã phát hiện Google Photos" : "Chưa thấy Google Photos";
            return autoStr + " • Đã đẩy " + photos + " ảnh, " + videos + " video • " + appStr;
        }
        String autoStr = autoOn ? "Auto: ON" : "Auto: OFF";
        String appStr = photosPkg != null ? "Google Photos detected" : "Google Photos not installed";
        return autoStr + " • Synced " + photos + " photos, " + videos + " videos • " + appStr;
    }

    /** Presents a clean native dialog to configure Zero-MB Google Photos sync & trigger 1-tap sync. */
    public static void showSyncDialog(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        if (context == null) return;
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(context, 20);
        root.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 20));
        bg.setColor(darkMode ? 0xFF151922 : 0xFFFFFFFF);
        root.setBackground(bg);

        TextView title = new TextView(context);
        title.setText(vietnamese
            ? "Sao lưu Ảnh & Video 0 MB (Google Photos Mod)"
            : "0 MB Photo & Video Sync (Google Photos Mod)");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(darkMode ? 0xFFF3F6FC : 0xFF111827);
        root.addView(title);

        TextView desc = new TextView(context);
        desc.setText(vietnamese
            ? "Tự động xuất ảnh & video Zalo (chống trùng SHA-256, bỏ qua sticker/avatar) vào Pictures/Zalo và Movies/Zalo.\n\nSau đó mở Google Photos Mod (Pixel XL) → Sao lưu → Thư mục thiết bị → bật thư mục 'Zalo' để sao lưu chất lượng gốc không tốn 1 MB nào của Google Drive."
            : "Exports Zalo chat photos & videos (SHA-256 deduplicated, skipping stickers/avatars) into Pictures/Zalo and Movies/Zalo.\n\nThen open Google Photos Mod (Pixel XL) → Backup → Device folders → enable 'Zalo' for unlimited 0 MB Original Quality backup.");
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        desc.setTextColor(darkMode ? 0xFFB0BAC9 : 0xFF4B5563);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.topMargin = ZaloUi.px(context, 10);
        root.addView(desc, descLp);

        TextView statusTv = new TextView(context);
        statusTv.setText(summaryLine(context, vietnamese));
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statusTv.setTypeface(Typeface.DEFAULT_BOLD);
        statusTv.setTextColor(darkMode ? 0xFF7DD3FC : 0xFF0284C7);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = ZaloUi.px(context, 12);
        root.addView(statusTv, statusLp);

        LinearLayout toggles = ZaloUi.linkedRows(root, context, darkMode);
        LinearLayout.LayoutParams tLp = (LinearLayout.LayoutParams) toggles.getLayoutParams();
        if (tLp != null) tLp.topMargin = ZaloUi.px(context, 14);

        ZaloUi.toggleRow(toggles, context,
            vietnamese ? "Tự động đồng bộ nền (mỗi 30 phút)" : "Auto-sync in background (every 30 min)",
            "auto_clockwise",
            isAutoSyncEnabled(context), darkMode, (b, checked) -> {
                ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.PHOTOS_ZERO_MB_AUTO_SYNC, checked).apply();
                statusTv.setText(summaryLine(context, vietnamese));
                if (onChanged != null) onChanged.run();
            });

        ZaloUi.toggleRow(toggles, context,
            vietnamese ? "Đồng bộ cả Video (Movies/Zalo)" : "Include Videos (Movies/Zalo)",
            "video",
            isIncludeVideosEnabled(context), darkMode, (b, checked) -> {
                ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.PHOTOS_ZERO_MB_INCLUDE_VIDEOS, checked).apply();
                if (onChanged != null) onChanged.run();
            });

        TextView syncBtn = buildActionButton(context,
            vietnamese ? "Đồng bộ ảnh & video ngay" : "Sync Photos & Videos Now",
            0xFF0068FF, 0xFFFFFFFF);
        syncBtn.setOnClickListener(v -> {
            syncBtn.setEnabled(false);
            syncBtn.setText(vietnamese ? "Đang quét & đồng bộ..." : "Scanning & syncing...");
            runSyncAsync(context, true, (result, alreadyRunning) -> {
                syncBtn.setEnabled(true);
                syncBtn.setText(vietnamese ? "Đồng bộ ảnh & video ngay" : "Sync Photos & Videos Now");
                statusTv.setText(summaryLine(context, vietnamese));
                if (onChanged != null) onChanged.run();
                if (alreadyRunning) {
                    Toast.makeText(context,
                        vietnamese ? "Đang có tiến trình đồng bộ chạy..." : "Sync already in progress...",
                        Toast.LENGTH_SHORT).show();
                } else if (result != null) {
                    String msg = vietnamese
                        ? "Xong! Đã đẩy " + result.exportedPhotos + " ảnh, " + result.exportedVideos
                            + " video (bỏ qua " + result.skippedDuplicates + " trùng)"
                        : "Done! Exported " + result.exportedPhotos + " photos, " + result.exportedVideos
                            + " videos (" + result.skippedDuplicates + " duplicates skipped)";
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
                }
            });
        });
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = ZaloUi.px(context, 14);
        root.addView(syncBtn, btnLp);

        String photosPkg = detectGooglePhotosPackage(context);
        if (photosPkg != null) {
            TextView openPhotosBtn = buildActionButton(context,
                vietnamese ? "Mở Google Photos để bật thư mục Zalo" : "Open Google Photos to Enable 'Zalo' Folder",
                darkMode ? 0xFF1F2937 : 0xFFEFF6FF,
                darkMode ? 0xFFE5E7EB : 0xFF1D4ED8);
            openPhotosBtn.setOnClickListener(v -> openGooglePhotosApp(context));
            LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            openLp.topMargin = ZaloUi.px(context, 8);
            root.addView(openPhotosBtn, openLp);
        }

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                (int) (context.getResources().getDisplayMetrics().widthPixels * 0.90f),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static TextView buildActionButton(Context context, String text, int bgColor, int textColor) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(ZaloUi.px(context, 14));
        gd.setColor(bgColor);
        btn.setBackground(gd);
        int vPad = ZaloUi.px(context, 12);
        btn.setPadding(vPad, vPad, vPad, vPad);
        return btn;
    }
}
