// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketVipStore.java
// Java / Android API 26+ / Persistent VIP Friends list & automatic incoming moment archiver

package io.github.ryuuseiakira.locket.extension;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Process;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Manages the user's VIP / Crush friend UID list and automatically archives incoming Moments
 * from those friends to {@code DCIM/Locket/VIP} (or {@code DCIM/Locket}) using a persistent
 * deduplication ledger so each moment is saved exactly once.
 *
 * <p>100% non-root, triggered directly whenever {@link LocketBridgeDispatcher} indexes new
 * moments from Locket's own History stream.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketVipStore {

    private static final String VIP_FILE_NAME = "locket_vip_friends.json";
    private static final String LEDGER_FILE_NAME = "locket_vip_saved_ledger.txt";
    private static final String COL_DATE_TAKEN = "datetaken";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 20_000;
    private static final long MAX_MEDIA_BYTES = 80L * 1024L * 1024L;
    private static final int MAX_VIP_UIDS = 2000;
    private static final int MAX_UID_LENGTH = 128;
    private static final long MAX_STORE_FILE_BYTES = 2L * 1024L * 1024L;
    private static final int MAX_LEDGER_ENTRIES = 10_000;
    private static final int LEDGER_EVICT_BATCH = 1_000;

    private static final Object LOCK = new Object();
    private static final Object IO_LOCK = new Object();
    private static final AtomicLong VIP_PERSIST_GEN = new AtomicLong(0L);
    private static final AtomicLong LEDGER_PERSIST_GEN = new AtomicLong(0L);
    private static final LinkedHashSet<String> VIP_UIDS = new LinkedHashSet<>();
    private static final LinkedHashSet<String> SAVED_MOMENT_IDS = new LinkedHashSet<>();
    private static final Set<String> IN_FLIGHT_MOMENT_IDS = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger SESSION_SAVED_COUNT = new AtomicInteger(0);

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketVipStoreIO");
        t.setDaemon(true);
        return t;
    });

    private static final ExecutorService DOWNLOAD_EXECUTOR = Executors.newFixedThreadPool(2, new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "LocketVipAutoSave");
            t.setDaemon(true);
            return t;
        }
    });

    private static volatile File storageDir;
    private static volatile boolean loaded;

    private LocketVipStore() {
    }

    public static void init(Context context) {
        if (context == null || isIsolatedProcessSafe()) {
            return;
        }
        Context app = context.getApplicationContext();
        File filesDir = (app != null ? app : context).getFilesDir();
        if (filesDir != null) {
            initDir(filesDir);
        }
    }

    /** Records the app files directory without triggering synchronous UI-thread disk reads. */
    static void setStorageDirOnly(Context context) {
        if (context == null || isIsolatedProcessSafe()) {
            return;
        }
        Context app = context.getApplicationContext();
        File filesDir = (app != null ? app : context).getFilesDir();
        if (filesDir == null) {
            return;
        }
        synchronized (LOCK) {
            if (storageDir == null) {
                storageDir = filesDir;
            }
        }
    }

    static void initDir(File dir) {
        synchronized (LOCK) {
            if (dir != null && !dir.equals(storageDir)) {
                storageDir = dir;
                loaded = false;
            }
            ensureLoadedLocked();
        }
    }

    public static boolean isVip(String uid) {
        if (uid == null || uid.trim().isEmpty()) {
            return false;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            return VIP_UIDS.contains(uid.trim());
        }
    }

    public static void setVip(Context context, String uid, boolean vip) {
        if (uid == null || uid.trim().isEmpty()) {
            return;
        }
        if (context != null) {
            setStorageDirOnly(context);
        }
        String clean = sanitizeVipUid(uid);
        if (clean == null) {
            return;
        }
        final File target;
        final byte[] snapshotBytes;
        final long gen;
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (vip) {
                if (!VIP_UIDS.contains(clean) && VIP_UIDS.size() >= MAX_VIP_UIDS) {
                    LocketPatchesLogger.warn("VipAutoSave", "VIP list reached cap (" + MAX_VIP_UIDS + ")");
                    return;
                }
                VIP_UIDS.add(clean);
            } else {
                VIP_UIDS.remove(clean);
            }
            target = vipFile();
            snapshotBytes = buildVipListBytesLocked();
            gen = VIP_PERSIST_GEN.incrementAndGet();
        }
        schedulePersistVipAsync(target, snapshotBytes, gen);
    }

    public static Set<String> getVipUidsSnapshot() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return Collections.unmodifiableSet(new LinkedHashSet<>(VIP_UIDS));
        }
    }

    public static int getVipCount() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return VIP_UIDS.size();
        }
    }

    /** Serializes the current VIP friend UID list into a JSON array string (e.g. {@code ["uid1","uid2"]}). */
    public static String exportVipUidsJson() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            JSONArray arr = new JSONArray();
            for (String uid : VIP_UIDS) {
                if (uid != null && !uid.trim().isEmpty()) {
                    arr.put(uid.trim());
                }
            }
            return arr.toString();
        }
    }

    /** Replaces and persists the VIP friend UID list from a backup JSON array string. */
    public static void importVipUidsJson(Context context, String rawJson) {
        if (context != null) {
            init(context);
        }
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return;
        }
        JSONArray arr;
        try {
            arr = new JSONArray(rawJson.trim());
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("VipAutoSave", "Invalid VIP friends JSON during import: " + ex.getMessage());
            return;
        }
        LinkedHashSet<String> imported = new LinkedHashSet<>();
        for (int i = 0; i < arr.length() && imported.size() < MAX_VIP_UIDS; i++) {
            Object item = arr.opt(i);
            if (item instanceof String) {
                String clean = sanitizeVipUid((String) item);
                if (clean != null) {
                    imported.add(clean);
                }
            }
        }
        final File target;
        final byte[] snapshotBytes;
        synchronized (LOCK) {
            ensureLoadedLocked();
            VIP_UIDS.clear();
            VIP_UIDS.addAll(imported);
            VIP_PERSIST_GEN.incrementAndGet();
            target = vipFile();
            snapshotBytes = buildVipListBytesLocked();
        }
        if (target != null) {
            synchronized (IO_LOCK) {
                writeBytesAtomicallyLocked(target, VIP_FILE_NAME + ".tmp", snapshotBytes, "Persist VIP list");
            }
        }
    }

    public static int getSavedVipCount() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return SAVED_MOMENT_IDS.size();
        }
    }

    public static void clearVipSavedLedger(Context context) {
        if (context != null) {
            setStorageDirOnly(context);
        }
        final File lf;
        synchronized (LOCK) {
            SAVED_MOMENT_IDS.clear();
            LEDGER_PERSIST_GEN.incrementAndGet();
            lf = ledgerFile();
        }
        if (lf != null) {
            synchronized (IO_LOCK) {
                if (lf.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    lf.delete();
                }
            }
        }
    }

    /** Called by {@link LocketBridgeDispatcher} whenever a fresh batch of moments is indexed. */
    public static void onMomentsSnapshot(List<LocketBulkSaveManager.MomentItem> items) {
        onMomentsIndexed(items);
    }

    /** Evaluates an indexed batch of moments and queues downloads for unseen VIP entries. */
    public static void onMomentsIndexed(List<LocketBulkSaveManager.MomentItem> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        if (!LocketPatchesSettings.isVipAutoSaveActive()) {
            return;
        }
        final Context ctx = LocketLifecycle.getAppContext();
        if (ctx != null) {
            init(ctx);
        }
        List<LocketBulkSaveManager.MomentItem> toSave = selectPendingVipMoments(items);
        if (toSave.isEmpty()) {
            return;
        }
        final boolean useSubfolder = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIP_AUTO_SAVE_SUBFOLDER);
        for (final LocketBulkSaveManager.MomentItem item : toSave) {
            if (!IN_FLIGHT_MOMENT_IDS.add(item.uid)) {
                continue;
            }
            DOWNLOAD_EXECUTOR.execute(() -> {
                try {
                    if (!LocketPatchesSettings.isVipAutoSaveActive()) {
                        return;
                    }
                    if (downloadAndSaveVipMoment(ctx, item, useSubfolder)) {
                        markSaved(item.uid);
                        SESSION_SAVED_COUNT.incrementAndGet();
                    }
                } catch (Throwable t) {
                    LocketPatchesLogger.warn("VipAutoSave", "Save failed for " + item.uid + ": " + t.getMessage());
                } finally {
                    IN_FLIGHT_MOMENT_IDS.remove(item.uid);
                }
            });
        }
    }

    /** Pure filter helper returning unseen moments authored by VIP friends (unit-testable). */
    public static List<LocketBulkSaveManager.MomentItem> selectPendingVipMoments(
            List<LocketBulkSaveManager.MomentItem> items
    ) {
        List<LocketBulkSaveManager.MomentItem> pending = new ArrayList<>();
        if (items == null || items.isEmpty()) {
            return pending;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (VIP_UIDS.isEmpty()) {
                return pending;
            }
            for (LocketBulkSaveManager.MomentItem item : items) {
                if (item == null || item.uid == null || item.uid.isEmpty()) {
                    continue;
                }
                if (item.authorUid == null || !VIP_UIDS.contains(item.authorUid)) {
                    continue;
                }
                if (SAVED_MOMENT_IDS.contains(item.uid) || IN_FLIGHT_MOMENT_IDS.contains(item.uid)) {
                    continue;
                }
                String url = item.downloadUrl();
                if (isAllowedMediaUrl(url)) {
                    pending.add(item);
                }
            }
        }
        return pending;
    }

    /**
     * Pure-JVM URL validator enforcing {@code https://} and a strict Locket / Firebase Storage /
     * Google Cloud Storage host allowlist to prevent SSRF or canary-token IP leaks.
     */
    public static boolean isAllowedMediaUrl(String url) {
        if (url == null) {
            return false;
        }
        String trimmed = url.trim();
        if (trimmed.length() <= 8 || !trimmed.regionMatches(true, 0, "https://", 0, 8)) {
            return false;
        }
        String afterScheme = trimmed.substring(8);
        int authEnd = afterScheme.length();
        for (int i = 0; i < afterScheme.length(); i++) {
            char c = afterScheme.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                authEnd = i;
                break;
            }
            if (c == '@' || c == '\\' || Character.isWhitespace(c)) {
                return false;
            }
        }
        if (authEnd <= 0) {
            return false;
        }
        final URL parsed;
        try {
            parsed = new URL(trimmed);
        } catch (MalformedURLException ex) {
            return false;
        }
        if (!"https".equalsIgnoreCase(parsed.getProtocol()) || parsed.getUserInfo() != null) {
            return false;
        }
        int port = parsed.getPort();
        if (port != -1 && port != 443) {
            return false;
        }
        return isAllowedMediaHost(parsed.getHost());
    }

    private static boolean isAllowedMediaHost(String rawHost) {
        if (rawHost == null || rawHost.isEmpty()) {
            return false;
        }
        String host = rawHost.toLowerCase(Locale.US);
        if (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        if (host.isEmpty() || host.startsWith(".") || host.contains("..")) {
            return false;
        }
        if ("firebasestorage.googleapis.com".equals(host)
                || "storage.googleapis.com".equals(host)
                || "locketcamera.com".equals(host)
                || "lh3.googleusercontent.com".equals(host)) {
            return true;
        }
        return hasSubdomainSuffix(host, ".firebasestorage.app")
                || hasSubdomainSuffix(host, ".storage.googleapis.com")
                || hasSubdomainSuffix(host, ".locketcamera.com")
                || hasSubdomainSuffix(host, ".googleusercontent.com");
    }

    private static boolean hasSubdomainSuffix(String host, String dotSuffix) {
        return host.length() > dotSuffix.length() && host.endsWith(dotSuffix);
    }

    private static boolean downloadAndSaveVipMoment(
            Context ctx,
            LocketBulkSaveManager.MomentItem item,
            boolean useSubfolder
    ) throws IOException {
        if (ctx == null) {
            return false;
        }
        String mediaUrl = item.downloadUrl();
        if (!isAllowedMediaUrl(mediaUrl)) {
            return false;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ctx.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                LocketPatchesLogger.warn("VipAutoSave",
                        "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
                return false;
            }
        }
        boolean isVideo = item.isVideo();
        long dateMs = item.timestampMs > 0L ? item.timestampMs : System.currentTimeMillis();
        String authorTag = sanitizeFileTag(LocketFriendMuteStore.resolveDisplayName(ctx, item.authorUid));
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(dateMs));

        HttpURLConnection conn = LocketBulkSaveManager.openValidatedMediaConnection(
                mediaUrl, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS, false
        );
        if (conn == null) {
            return false;
        }
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return false;
            }
            String contentType = conn.getContentType();
            String finalUrl = conn.getURL() != null ? conn.getURL().toString() : mediaUrl;
            String[] extAndMime = LocketBulkSaveManager.resolveExtensionAndMime(isVideo, finalUrl, contentType);
            String fileName = "Locket_VIP_" + authorTag + "_" + ts + "_" + shortHash(item.uid) + extAndMime[0];
            try (InputStream in = conn.getInputStream()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    return saveViaMediaStore(ctx, in, fileName, extAndMime[1], isVideo, dateMs, useSubfolder);
                }
                return saveViaLegacyDir(ctx, in, fileName, extAndMime[1], dateMs, useSubfolder);
            }
        } finally {
            conn.disconnect();
        }
    }

    private static boolean saveViaMediaStore(
            Context ctx,
            InputStream in,
            String fileName,
            String mime,
            boolean isVideo,
            long dateMs,
            boolean useSubfolder
    ) throws IOException {
        ContentResolver cr = ctx.getContentResolver();
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        String relPath = useSubfolder
                ? (Environment.DIRECTORY_DCIM + "/Locket/VIP")
                : (Environment.DIRECTORY_DCIM + "/Locket");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath);
            cv.put(COL_DATE_TAKEN, dateMs);
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
        }

        Uri collection = isVideo
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        Uri uri = cr.insert(collection, cv);
        if (uri == null) {
            return false;
        }
        boolean committed = false;
        try {
            try (OutputStream out = cr.openOutputStream(uri)) {
                if (out == null) {
                    return false;
                }
                copyBounded(in, out);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
            }
            committed = true;
            LocketPatchesLogger.info("VipAutoSave", "Archived VIP moment -> " + relPath + "/" + fileName);
            return true;
        } finally {
            if (!committed) {
                try {
                    cr.delete(uri, null, null);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean saveViaLegacyDir(
            Context ctx,
            InputStream in,
            String fileName,
            String mime,
            long dateMs,
            boolean useSubfolder
    ) throws IOException {
        File dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File dir = useSubfolder ? new File(new File(dcim, "Locket"), "VIP") : new File(dcim, "Locket");
        if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) {
            return false;
        }
        File outFile = new File(dir, fileName);
        File partFile = new File(dir, fileName + ".part");
        boolean committed = false;
        try {
            try (FileOutputStream fos = new FileOutputStream(partFile, false)) {
                copyBounded(in, fos);
                fos.getFD().sync();
            }
            if (!partFile.renameTo(outFile)) {
                if (outFile.exists() && !outFile.delete()) {
                    return false;
                }
                if (!partFile.renameTo(outFile)) {
                    return false;
                }
            }
            committed = true;
            if (dateMs > 0L) {
                //noinspection ResultOfMethodCallIgnored
                outFile.setLastModified(dateMs);
            }
            MediaScannerConnection.scanFile(ctx, new String[]{outFile.getAbsolutePath()}, new String[]{mime}, null);
            LocketPatchesLogger.info("VipAutoSave", "Archived VIP moment -> " + outFile.getAbsolutePath());
            return true;
        } finally {
            if (!committed) {
                if (partFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    partFile.delete();
                }
                if (outFile.exists() && outFile.length() == 0L) {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.delete();
                }
            }
        }
    }

    private static long copyBounded(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[32 * 1024];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > MAX_MEDIA_BYTES) {
                throw new IOException("VIP media exceeded 80 MB safety limit");
            }
            out.write(buf, 0, n);
        }
        if (total <= 0L) {
            throw new IOException("VIP media stream was empty (0 bytes)");
        }
        out.flush();
        return total;
    }

    public static String sanitizeFileTag(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "friend";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < name.length() && sb.length() < 18; i++) {
            char c = name.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) {
                sb.append(c);
            } else if (c == ' ' || c == '-' || c == '_') {
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '_') {
                    sb.append('_');
                }
            }
        }
        String res = sb.toString();
        return res.isEmpty() ? "friend" : res;
    }

    private static String shortHash(String s) {
        if (s == null) {
            return "0000";
        }
        return String.format(Locale.US, "%06x", s.hashCode() & 0x00FFFFFF);
    }

    private static boolean isIsolatedProcessSafe() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return false;
        }
        try {
            return Process.isIsolated();
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void markSaved(String momentUid) {
        if (momentUid == null || momentUid.trim().isEmpty()) {
            return;
        }
        final String clean = momentUid.trim();
        final File target;
        final boolean fullRewrite;
        final byte[] fullData;
        final long gen;
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (SAVED_MOMENT_IDS.contains(clean)) {
                return;
            }
            if (SAVED_MOMENT_IDS.size() >= MAX_LEDGER_ENTRIES) {
                Iterator<String> it = SAVED_MOMENT_IDS.iterator();
                int removed = 0;
                while (it.hasNext() && removed < LEDGER_EVICT_BATCH) {
                    it.next();
                    it.remove();
                    removed++;
                }
                SAVED_MOMENT_IDS.add(clean);
                target = ledgerFile();
                fullRewrite = true;
                fullData = buildLedgerBytesLocked();
                gen = LEDGER_PERSIST_GEN.incrementAndGet();
            } else {
                SAVED_MOMENT_IDS.add(clean);
                target = ledgerFile();
                fullRewrite = false;
                fullData = null;
                gen = LEDGER_PERSIST_GEN.get();
            }
        }
        if (target == null) {
            return;
        }
        if (fullRewrite) {
            IO_EXECUTOR.execute(() -> {
                synchronized (IO_LOCK) {
                    if (gen != LEDGER_PERSIST_GEN.get()) {
                        return;
                    }
                    writeBytesAtomicallyLocked(target, LEDGER_FILE_NAME + ".tmp", fullData, "Rewrite VIP ledger");
                }
            });
        } else {
            IO_EXECUTOR.execute(() -> {
                synchronized (IO_LOCK) {
                    if (gen != LEDGER_PERSIST_GEN.get()) {
                        return;
                    }
                    appendLedgerLineLocked(target, clean);
                }
            });
        }
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        if (storageDir == null && !isIsolatedProcessSafe()) {
            Context ctx = LocketPatchesSettings.getAppContext();
            if (ctx != null) {
                Context app = ctx.getApplicationContext();
                File filesDir = (app != null ? app : ctx).getFilesDir();
                if (filesDir != null) {
                    storageDir = filesDir;
                }
            }
        }
        if (storageDir == null) {
            return;
        }
        loaded = true;
        VIP_UIDS.clear();
        SAVED_MOMENT_IDS.clear();
        File vf = vipFile();
        File lf = ledgerFile();
        List<String> vipLines = Collections.emptyList();
        List<String> ledgerLines = Collections.emptyList();
        synchronized (IO_LOCK) {
            if (vf != null && vf.isFile()) {
                vipLines = readLinesBoundedLocked(vf, MAX_STORE_FILE_BYTES);
            }
            if (lf != null && lf.isFile()) {
                ledgerLines = readLinesBoundedLocked(lf, MAX_STORE_FILE_BYTES);
            }
        }
        for (String line : vipLines) {
            if (VIP_UIDS.size() >= MAX_VIP_UIDS) {
                break;
            }
            String clean = sanitizeVipUid(line);
            if (clean != null) {
                VIP_UIDS.add(clean);
            }
        }
        for (String line : ledgerLines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.length() > MAX_UID_LENGTH) {
                continue;
            }
            if (SAVED_MOMENT_IDS.contains(trimmed)) {
                SAVED_MOMENT_IDS.remove(trimmed);
            } else if (SAVED_MOMENT_IDS.size() >= MAX_LEDGER_ENTRIES) {
                Iterator<String> it = SAVED_MOMENT_IDS.iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            SAVED_MOMENT_IDS.add(trimmed);
        }
    }

    static String sanitizeVipUid(String raw) {
        if (raw == null) {
            return null;
        }
        String clean = raw.trim();
        if (clean.isEmpty()
                || clean.length() > MAX_UID_LENGTH
                || clean.indexOf('\n') >= 0
                || clean.indexOf('\r') >= 0
                || clean.startsWith("{")
                || clean.startsWith("}")) {
            return null;
        }
        return clean;
    }

    private static List<String> readLinesBoundedLocked(File file, long maxBytes) {
        if (file == null || !file.isFile() || file.length() > maxBytes) {
            if (file != null && file.length() > maxBytes) {
                LocketPatchesLogger.warn("VipAutoSave", "Store file exceeded 2 MiB safety cap: " + file.getName());
            }
            return Collections.emptyList();
        }
        List<String> lines = new ArrayList<>();
        try (InputStream fis = new FileInputStream(file)) {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            long total = 0L;
            int n;
            while ((n = fis.read(buf)) != -1) {
                if (n == 0) {
                    continue;
                }
                total += n;
                if (total > maxBytes) {
                    LocketPatchesLogger.warn("VipAutoSave", "Store stream exceeded 2 MiB safety cap: " + file.getName());
                    return Collections.emptyList();
                }
                baos.write(buf, 0, n);
            }
            String text = new String(baos.toByteArray(), StandardCharsets.UTF_8);
            int start = 0;
            int len = text.length();
            while (start < len) {
                int nl = text.indexOf('\n', start);
                if (nl < 0) {
                    lines.add(text.substring(start));
                    break;
                }
                lines.add(text.substring(start, nl));
                start = nl + 1;
            }
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
        return lines;
    }

    private static byte[] buildVipListBytesLocked() {
        StringBuilder sb = new StringBuilder();
        for (String uid : VIP_UIDS) {
            sb.append(uid).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] buildLedgerBytesLocked() {
        StringBuilder sb = new StringBuilder(SAVED_MOMENT_IDS.size() * 24);
        for (String id : SAVED_MOMENT_IDS) {
            sb.append(id).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void schedulePersistVipAsync(final File target, final byte[] data, final long gen) {
        if (target == null || data == null) {
            return;
        }
        IO_EXECUTOR.execute(() -> {
            synchronized (IO_LOCK) {
                if (gen != VIP_PERSIST_GEN.get()) {
                    return;
                }
                writeBytesAtomicallyLocked(target, VIP_FILE_NAME + ".tmp", data, "Persist VIP list");
            }
        });
    }

    private static void appendLedgerLineLocked(File lf, String momentUid) {
        if (lf == null) {
            return;
        }
        try {
            File parent = lf.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
                return;
            }
            try (FileOutputStream fos = new FileOutputStream(lf, true)) {
                fos.write((momentUid + "\n").getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void writeBytesAtomicallyLocked(File target, String tmpName, byte[] data, String opLabel) {
        if (target == null || data == null) {
            return;
        }
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
                return;
            }
            File tmp = new File(parent, tmpName);
            try (FileOutputStream fos = new FileOutputStream(tmp, false)) {
                fos.write(data);
                fos.flush();
                fos.getFD().sync();
            }
            if (!tmp.renameTo(target)) {
                if (target.exists() && target.delete() && tmp.renameTo(target)) {
                    return;
                }
                try (FileOutputStream fos = new FileOutputStream(target, false)) {
                    fos.write(data);
                    fos.flush();
                    fos.getFD().sync();
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("VipAutoSave", opLabel + " failed: " + t.getMessage());
        }
    }

    private static File vipFile() {
        return storageDir == null ? null : new File(storageDir, VIP_FILE_NAME);
    }

    private static File ledgerFile() {
        return storageDir == null ? null : new File(storageDir, LEDGER_FILE_NAME);
    }

    /** Test helper resetting in-memory VIP state. */
    static void resetForTesting() {
        synchronized (LOCK) {
            VIP_PERSIST_GEN.incrementAndGet();
            LEDGER_PERSIST_GEN.incrementAndGet();
            VIP_UIDS.clear();
            SAVED_MOMENT_IDS.clear();
            IN_FLIGHT_MOMENT_IDS.clear();
            storageDir = null;
            loaded = false;
        }
    }
}
