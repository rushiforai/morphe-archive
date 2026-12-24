package fr.josselinonduty.snapchat.vault;

import fr.josselinonduty.snapchat.Loc;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.tools.Net;

/**
 * Best-effort Snap saver. Watches Snapchat's own cache/files directories for newly written, valid
 * JPEG/PNG/WebP/GIF/MP4/WebM files and copies them into Pictures|Movies/SnapVault through
 * MediaStore. Everything runs inside Snapchat's own process, so no root or storage permission is
 * needed on Android 10+.
 */
public final class MediaVault {
    private static final String TAG = "SnapTweaksVault";
    private static final long MIN_SIZE = 80L * 1024L;
    private static final long MAX_SIZE = 320L * 1024L * 1024L;
    private static final String HASH_KEY = "vault_hashes";
    private static final int MAX_HASHES = 300;
    private static final long RESOLVED_MIN_SIZE = 12L * 1024L;
    private static final long RESOLVED_MAX_BYTES = 64L * 1024L * 1024L;

    private static ScheduledExecutorService executor;
    private static volatile boolean running;
    private static volatile boolean autoSaveSuspended;
    private static Context appContext;
    private static final Map<String, Long> seen = new HashMap<>();
    private static final Set<String> handled = new HashSet<>();
    private static final Map<String, MediaInfo> candidates = new HashMap<>();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Object RESOLVED_LOCK = new Object();
    private static final ArrayDeque<String> recentResolvedPaths = new ArrayDeque<>();
    private static final Set<String> resolvedHandled = new HashSet<>();
    private static final AtomicInteger resolvedLogCount = new AtomicInteger();
    private static ExecutorService resolvedExecutor;

    private MediaVault() {}

    public static synchronized void init(Context context) {
        appContext = context.getApplicationContext();
        Prefs.addListener(key -> {
            if (Prefs.AUTO_SAVE_MEDIA.equals(key)) sync();
        });
        sync();
    }

    /** While true, SnapVault skips copying newly cached media (used during Auto Spotlight runs so
     * the Camera Roll picker only sees the video Auto Spotlight just inserted). */
    public static void setAutoSaveSuspended(boolean suspended) {
        autoSaveSuspended = suspended;
        if (suspended) candidates.clear();
    }

    public static synchronized void sync() {
        if (appContext == null) return;
        boolean wanted = Prefs.getBool(Prefs.AUTO_SAVE_MEDIA, false);
        if (wanted && !running) start();
        else if (!wanted && running) stop();
    }

    private static final class MediaInfo {
        final String mime;
        final String ext;
        final String kind; // image / video / audio

        MediaInfo(String mime, String ext, String kind) {
            this.mime = mime;
            this.ext = ext;
            this.kind = kind;
        }
    }

    private static synchronized void start() {
        if (running) return;
        running = true;
        seen.clear();
        handled.clear();
        candidates.clear();
        seedExisting();
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "SnapTweaksVault");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleWithFixedDelay(() -> {
            try {
                scan();
            } catch (Throwable t) {
                Log.w(TAG, "scan failed", t);
            }
        }, 2500L, 2500L, TimeUnit.MILLISECONDS);
        Log.i(TAG, "MediaVault started");
    }

    private static synchronized void stop() {
        running = false;
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        candidates.clear();
        Log.i(TAG, "MediaVault stopped");
    }

    private static List<File> roots() {
        List<File> roots = new ArrayList<>();
        addRoot(roots, appContext.getCacheDir());
        addRoot(roots, appContext.getExternalCacheDir());
        addRoot(roots, appContext.getFilesDir());
        addRoot(roots, appContext.getExternalFilesDir(null));
        return roots;
    }

    private static void addRoot(List<File> roots, File dir) {
        if (dir != null && dir.isDirectory() && !roots.contains(dir)) roots.add(dir);
    }

    private static void seedExisting() {
        for (File root : roots()) walk(root, 0, file -> {
            if (shouldSkip(file)) return;
            handled.add(key(file));
            MediaInfo info = probe(file);
            if (info != null) seen.put(file.getAbsolutePath(), file.length());
        });
    }

    private static void scan() {
        if (!running || appContext == null || autoSaveSuspended) return;
        Set<String> savedHashes = new HashSet<>(Prefs.getPrefsStrings(HASH_KEY));
        int savedImages = 0, savedVideos = 0, savedAudio = 0;
        List<File> files = new ArrayList<>();
        for (File root : roots()) walk(root, 0, file -> {
            if (!shouldSkip(file)) files.add(file);
        });
        Set<String> present = new HashSet<>();
        for (File file : files) {
            String path = file.getAbsolutePath();
            present.add(path);
            long size = file.length();
            if (size < MIN_SIZE || size > MAX_SIZE) {
                candidates.remove(path);
                continue;
            }
            String k = key(file);
            if (handled.contains(k)) continue;
            MediaInfo info = probe(file);
            if (info == null || !kindWanted(info.kind)) {
                handled.add(k);
                continue;
            }
            MediaInfo pending = candidates.get(path);
            if (pending == null || pending.mime != info.mime) {
                candidates.put(path, info);
                continue;
            }
            // Stable file size for one full scan interval: attempt save.
            candidates.remove(path);
            handled.add(k);
            try {
                String resultKind = save(file, info, savedHashes);
                if ("image".equals(resultKind)) savedImages++;
                else if ("video".equals(resultKind)) savedVideos++;
                else if ("audio".equals(resultKind)) savedAudio++;
            } catch (Throwable t) {
                Log.w(TAG, "save failed for " + path, t);
            }
        }
        candidates.keySet().retainAll(present);
        if (savedImages + savedVideos + savedAudio > 0) {
            Prefs.setPrefsStrings(HASH_KEY, savedHashes);
            final String msg;
            if (savedImages > 0 && savedVideos == 0 && savedAudio == 0) {
                msg = "SnapVault saved " + savedImages + " photo" + (savedImages == 1 ? "" : "s");
            } else if (savedVideos > 0 && savedImages == 0 && savedAudio == 0) {
                msg = "SnapVault saved " + savedVideos + " video" + (savedVideos == 1 ? "" : "s");
            } else {
                int total = savedImages + savedVideos + savedAudio;
                msg = "SnapVault saved " + total + " item" + (total == 1 ? "" : "s");
            }
            Log.i(TAG, msg);
        }
    }

    /** On-demand cache scan: save every valid, stable cached media file right now (manual button). */
    public static void saveNowAsync(final Context context) {
        final Context app = context != null ? context.getApplicationContext() : appContext;
        if (app == null) return;
        if (appContext == null) appContext = app;
        Prefs.setString("vault_last_ondemand_status", "Scanning cache...");
        Thread t = new Thread(() -> {
            int images = 0, videos = 0, audio = 0, failed = 0;
            try {
                Set<String> savedHashes = new HashSet<>(Prefs.getPrefsStrings(HASH_KEY));
                List<File> files = new ArrayList<>();
                for (File root : roots()) walk(root, 0, file -> {
                    if (!shouldSkip(file)) files.add(file);
                });
                synchronized (RESOLVED_LOCK) {
                    for (String p : recentResolvedPaths) {
                        try {
                            File rf = new File(p);
                            if (rf.isFile()) files.add(rf);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                long now = System.currentTimeMillis();
                for (File file : files) {
                    try {
                        long size = file.length();
                        if (size < MIN_SIZE || size > MAX_SIZE) continue;
                        if (now - file.lastModified() < 1500L) continue;
                        MediaInfo info = probe(file);
                        if (info == null || !kindWanted(info.kind)) continue;
                        String resultKind = save(file, info, savedHashes);
                        if ("image".equals(resultKind)) images++;
                        else if ("video".equals(resultKind)) videos++;
                        else if ("audio".equals(resultKind)) audio++;
                    } catch (Throwable t1) {
                        failed++;
                        Log.w(TAG, "on-demand save failed for " + file, t1);
                    }
                }
                Prefs.setPrefsStrings(HASH_KEY, savedHashes);
            } catch (Throwable t2) {
                Log.w(TAG, "on-demand scan failed", t2);
            }
            int total = images + videos + audio;
            String msg = "On-demand save: " + total + " item(s) (" + images + " photo, " + videos + " video, " + audio + " audio)";
            Prefs.setString("vault_last_ondemand_status", msg + (failed > 0 ? ", " + failed + " failed" : ""));
            Log.i(TAG, msg);
            if (Prefs.getBool(Prefs.VAULT_TOASTS, true)) {
                main.post(() -> {
                    try {
                        Toast.makeText(app, Loc.t(msg), Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {
                    }
                });
            }
        }, "SnapTweaksVaultNow");
        t.setDaemon(true);
        t.start();
    }

    private static synchronized ExecutorService resolvedExecutor() {
        if (resolvedExecutor == null) {
            resolvedExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "SnapTweaksVaultResolved");
                t.setDaemon(true);
                return t;
            });
        }
        return resolvedExecutor;
    }

    /**
     * ContentResult$CppProxy.getFilePath / getZipEntryFilePath tail hook. Remembers resolved paths for
     * manual scans and, when SnapVault auto-save is on, copies valid decrypted/resolved media now.
     */
    public static void onResolvedPath(String path, String origin) {
        if (path == null) return;
        try {
            String p = path.trim();
            if (p.startsWith("file://")) {
                try {
                    p = new File(new java.net.URI(p)).getAbsolutePath();
                } catch (Throwable ignored) {
                    p = p.substring(7);
                }
            }
            if (p.isEmpty() || p.length() > 1024) return;
            File file = new File(p);
            if (!file.isAbsolute()) return;
            synchronized (RESOLVED_LOCK) {
                recentResolvedPaths.remove(p);
                recentResolvedPaths.addLast(p);
                while (recentResolvedPaths.size() > 64) recentResolvedPaths.removeFirst();
            }
            if (resolvedLogCount.getAndIncrement() < 12) {
                Log.i(TAG, "resolved path seen (" + origin + "): " + p);
            }
            if (autoSaveSuspended || appContext == null || !Prefs.getBool(Prefs.AUTO_SAVE_MEDIA, false)) return;
            saveResolvedFileAsync(file, origin);
        } catch (Throwable t) {
            Log.w(TAG, "onResolvedPath failed: " + t);
        }
    }

    /** ContentResult$CppProxy.retrieveIfSingleFile tail hook: save in-memory single-file media bytes. */
    public static void onResolvedBuffer(ByteBuffer buffer, String origin) {
        if (buffer == null || appContext == null) return;
        try {
            if (autoSaveSuspended || !Prefs.getBool(Prefs.AUTO_SAVE_MEDIA, false)) return;
            ByteBuffer dup = buffer.duplicate();
            dup.rewind();
            int size = dup.remaining();
            if (size < RESOLVED_MIN_SIZE || size > RESOLVED_MAX_BYTES) return;
            if (resolvedLogCount.getAndIncrement() < 12) {
                Log.i(TAG, "resolved buffer seen (" + origin + "): " + size + " bytes");
            }
            byte[] head = new byte[16];
            int n = Math.min(16, size);
            dup.get(head, 0, n);
            MediaInfo info = probeHead(head, n);
            if (info == null || !kindWanted(info.kind)) return;
            byte[] data = new byte[size];
            dup.get(data);
            saveResolvedBytesAsync(data, info, origin);
        } catch (Throwable t) {
            Log.w(TAG, "onResolvedBuffer failed: " + t);
        }
    }

    private static void saveResolvedFileAsync(final File file, final String origin) {
        resolvedExecutor().execute(() -> {
            try {
                if (autoSaveSuspended) return;
                long size = file.length();
                if (size < RESOLVED_MIN_SIZE || size > MAX_SIZE) return;
                String k = file.getAbsolutePath() + "|" + size + "|" + file.lastModified();
                synchronized (RESOLVED_LOCK) {
                    if (!resolvedHandled.add(k)) return;
                    if (resolvedHandled.size() > 1000) resolvedHandled.remove(resolvedHandled.iterator().next());
                }
                MediaInfo info = probe(file);
                if (info == null || !kindWanted(info.kind)) return;
                Set<String> hashes = new HashSet<>(Prefs.getPrefsStrings(HASH_KEY));
                String kind = save(file, info, hashes);
                if (kind != null) {
                    Prefs.setPrefsStrings(HASH_KEY, hashes);
                    String msg = "Saved resolved " + kind + " (" + size + " B) from " + origin + ": " + file.getName();
                    Prefs.setString("vault_last_resolved_status", msg);
                    Log.i(TAG, "resolved media saved (" + origin + "): " + kind + " bytes=" + size + " file=" + file.getAbsolutePath());
                }
            } catch (Throwable t) {
                Log.w(TAG, "resolved file save failed for " + file, t);
            }
        });
    }

    private static void saveResolvedBytesAsync(final byte[] data, final MediaInfo info, final String origin) {
        resolvedExecutor().execute(() -> {
            try {
                Set<String> hashes = new HashSet<>(Prefs.getPrefsStrings(HASH_KEY));
                String kind = saveBytes(data, info, hashes);
                if (kind != null) {
                    Prefs.setPrefsStrings(HASH_KEY, hashes);
                    String msg = "Saved resolved " + kind + " (" + data.length + " B) from " + origin;
                    Prefs.setString("vault_last_resolved_status", msg);
                    Log.i(TAG, "resolved media saved (" + origin + "): " + kind + " bytes=" + data.length);
                }
            } catch (Throwable t) {
                Log.w(TAG, "resolved buffer save failed", t);
            }
        });
    }

    private static boolean kindWanted(String kind) {
        if ("image".equals(kind)) return Prefs.getBool(Prefs.VAULT_SAVE_IMAGES, true);
        if ("video".equals(kind)) return Prefs.getBool(Prefs.VAULT_SAVE_VIDEOS, true);
        if ("audio".equals(kind)) return Prefs.getBool(Prefs.VAULT_SAVE_AUDIO, true);
        return true;
    }

    private static String key(File file) {
        return file.getAbsolutePath() + "|" + file.length() + "|" + file.lastModified();
    }

    private static boolean shouldSkip(File file) {
        String path = file.getAbsolutePath();
        String lower = path.toLowerCase(Locale.ROOT);
        if (lower.contains("traveller_tiles") || lower.contains("snaptweaks") || lower.contains("code_cache")) return true;
        String name = file.getName().toLowerCase(Locale.ROOT);
        return name.endsWith(".dex") || name.endsWith(".apk") || name.endsWith(".so") || name.endsWith(".oat")
                || name.endsWith(".vdex") || name.endsWith(".art") || name.endsWith(".xml") || name.endsWith(".json")
                || name.endsWith(".db") || name.endsWith(".db-wal") || name.endsWith(".db-shm");
    }

    private interface FileConsumer {
        void accept(File file);
    }

    private static void walk(File dir, int depth, FileConsumer consumer) {
        if (dir == null || depth > 5) return;
        File[] list = null;
        try {
            list = dir.listFiles();
        } catch (Throwable ignored) {
        }
        if (list == null) return;
        int n = 0;
        for (File f : list) {
            if (++n > 3000) break;
            try {
                if (f.isDirectory()) walk(f, depth + 1, consumer);
                else if (f.isFile()) consumer.accept(f);
            } catch (Throwable ignored) {
            }
        }
    }

    private static MediaInfo probe(File file) {
        byte[] head = new byte[16];
        int n;
        try (FileInputStream in = new FileInputStream(file)) {
            n = in.read(head);
        } catch (Throwable t) {
            return null;
        }
        return probeHead(head, n);
    }

    private static MediaInfo probeHead(byte[] head, int n) {
        if (n < 12) return null;
        if ((head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF) {
            return new MediaInfo("image/jpeg", ".jpg", "image");
        }
        if ((head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G') {
            return new MediaInfo("image/png", ".png", "image");
        }
        if (head[0] == 'G' && head[1] == 'I' && head[2] == 'F' && head[3] == '8') {
            return new MediaInfo("image/gif", ".gif", "image");
        }
        if (head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
            return new MediaInfo("image/webp", ".webp", "image");
        }
        if (head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p') {
            String brand = new String(head, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).toLowerCase(Locale.ROOT);
            if (brand.startsWith("heic") || brand.startsWith("heix") || brand.startsWith("mif1") || brand.startsWith("msf1")) {
                return new MediaInfo("image/heic", ".heic", "image");
            }
            if (brand.startsWith("m4a")) return new MediaInfo("audio/mp4", ".m4a", "audio");
            if (brand.startsWith("qt")) return new MediaInfo("video/quicktime", ".mov", "video");
            return new MediaInfo("video/mp4", ".mp4", "video");
        }
        if ((head[0] & 0xFF) == 0x1A && (head[1] & 0xFF) == 0x45 && (head[2] & 0xFF) == 0xDF && (head[3] & 0xFF) == 0xA3) {
            return new MediaInfo("video/webm", ".webm", "video");
        }
        if ((head[0] == 'I' && head[1] == 'D' && head[2] == '3') || ((head[0] & 0xFF) == 0xFF && (head[1] & 0xE0) == 0xE0)) {
            return new MediaInfo("audio/mpeg", ".mp3", "audio");
        }
        if (head[0] == 'O' && head[1] == 'g' && head[2] == 'g' && head[3] == 'S') {
            return new MediaInfo("audio/ogg", ".ogg", "audio");
        }
        return null;
    }

    private static String save(File source, MediaInfo info, Set<String> savedHashes) throws Exception {
        String name = "SnapVault_" + new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date()) + info.ext;
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = appContext.getContentResolver();
            Uri collection = "image".equals(info.kind) ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    : "video".equals(info.kind) ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            String relative = "image".equals(info.kind) ? Environment.DIRECTORY_PICTURES + "/SnapVault"
                    : "video".equals(info.kind) ? Environment.DIRECTORY_MOVIES + "/SnapVault"
                    : Environment.DIRECTORY_MUSIC + "/SnapVault";
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, info.mime);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, relative);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri item = resolver.insert(collection, values);
            if (item == null) throw new java.io.IOException("MediaStore insert failed");
            boolean keep = false;
            try (InputStream in = new FileInputStream(source);
                 OutputStream out = resolver.openOutputStream(item)) {
                if (out == null) throw new java.io.IOException("No output stream");
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    digest.update(buf, 0, n);
                }
                out.flush();
            }
            String hash = hex(digest.digest());
            if (savedHashes.contains(hash)) {
                resolver.delete(item, null, null);
                return null;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(item, done, null, null);
            rememberHash(savedHashes, hash);
            keep = true;
            if ("image".equals(info.kind)) {
                Prefs.setString("vault_last_image_uri", item.toString());
                Prefs.setString("vault_last_image_time", String.valueOf(System.currentTimeMillis()));
            }
            return keep ? info.kind : null;
        } else {
            File base = Environment.getExternalStoragePublicDirectory(
                    "image".equals(info.kind) ? Environment.DIRECTORY_PICTURES
                            : "video".equals(info.kind) ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_MUSIC);
            File dir = new File(base, "SnapVault");
            if (!dir.exists() && !dir.mkdirs()) throw new java.io.IOException("Cannot create SnapVault dir");
            File target = new File(dir, name);
            try (InputStream in = new FileInputStream(source); OutputStream out = new FileOutputStream(target)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    digest.update(buf, 0, n);
                }
            }
            String hash = hex(digest.digest());
            if (savedHashes.contains(hash)) {
                //noinspection ResultOfMethodCallIgnored
                target.delete();
                return null;
            }
            rememberHash(savedHashes, hash);
            if ("image".equals(info.kind)) {
                Prefs.setString("vault_last_image_uri", Uri.fromFile(target).toString());
                Prefs.setString("vault_last_image_time", String.valueOf(System.currentTimeMillis()));
            }
            MediaScannerConnection.scanFile(appContext, new String[]{target.getAbsolutePath()}, new String[]{info.mime}, null);
            return info.kind;
        }
    }

    /// Saves in-memory media bytes from ContentResult.retrieveIfSingleFile with the same MediaStore layout/dedupe.
    private static String saveBytes(byte[] data, MediaInfo info, Set<String> savedHashes) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        String hash = hex(digest.digest(data));
        if (savedHashes.contains(hash)) return null;
        String name = "SnapVault_" + new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date()) + info.ext;
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = appContext.getContentResolver();
            Uri collection = "image".equals(info.kind) ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    : "video".equals(info.kind) ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            String relative = "image".equals(info.kind) ? Environment.DIRECTORY_PICTURES + "/SnapVault"
                    : "video".equals(info.kind) ? Environment.DIRECTORY_MOVIES + "/SnapVault"
                    : Environment.DIRECTORY_MUSIC + "/SnapVault";
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, info.mime);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, relative);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri item = resolver.insert(collection, values);
            if (item == null) throw new java.io.IOException("MediaStore insert failed");
            try {
                try (OutputStream out = resolver.openOutputStream(item)) {
                    if (out == null) throw new java.io.IOException("No output stream");
                    out.write(data);
                    out.flush();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(item, done, null, null);
            } catch (Throwable t) {
                try { resolver.delete(item, null, null); } catch (Throwable ignored) {}
                throw t;
            }
            rememberHash(savedHashes, hash);
            if ("image".equals(info.kind)) {
                Prefs.setString("vault_last_image_uri", item.toString());
                Prefs.setString("vault_last_image_time", String.valueOf(System.currentTimeMillis()));
            }
            return info.kind;
        } else {
            File base = Environment.getExternalStoragePublicDirectory(
                    "image".equals(info.kind) ? Environment.DIRECTORY_PICTURES
                            : "video".equals(info.kind) ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_MUSIC);
            File dir = new File(base, "SnapVault");
            if (!dir.exists() && !dir.mkdirs()) throw new java.io.IOException("Cannot create SnapVault dir");
            File target = new File(dir, name);
            try (OutputStream out = new FileOutputStream(target)) {
                out.write(data);
            }
            rememberHash(savedHashes, hash);
            if ("image".equals(info.kind)) {
                Prefs.setString("vault_last_image_uri", Uri.fromFile(target).toString());
                Prefs.setString("vault_last_image_time", String.valueOf(System.currentTimeMillis()));
            }
            MediaScannerConnection.scanFile(appContext, new String[]{target.getAbsolutePath()}, new String[]{info.mime}, null);
            return info.kind;
        }
    }

    private static void rememberHash(Set<String> hashes, String hash) {
        hashes.add(hash);
        while (hashes.size() > MAX_HASHES) {
            String first = hashes.iterator().next();
            hashes.remove(first);
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format(Locale.US, "%02x", b));
        return sb.toString();
    }
}
