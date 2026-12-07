// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVipStore.java
// Java / Android API 26+ / Persistent VIP Friends list & automatic incoming moment archiver

package app.zaxor.extension.locket;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the user's VIP / Crush friend UID list and automatically archives incoming Moments
 * from those friends to {@code DCIM/Locket/VIP} (or {@code DCIM/Locket}) using a persistent
 * deduplication ledger so each moment is saved exactly once.
 *
 * <p>100% non-root, triggered directly whenever {@link LocketBulkSaveManager} indexes new
 * moments from Locket's own History stream.
 */
@SuppressWarnings("unused")
public final class LocketVipStore {

    private static final String VIP_FILE_NAME = "locket_vip_friends.json";
    private static final String LEDGER_FILE_NAME = "locket_vip_saved_ledger.txt";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 20_000;
    private static final long MAX_MEDIA_BYTES = 80L * 1024L * 1024L;
    private static final int MAX_LEDGER_ENTRIES = 10_000;
    public static final int MAX_VIP_UIDS = 200;
    private static final int MAX_VIP_UID_LEN = 128;

    /** Strictly validates a single VIP UID (1..128 safe chars, zero newlines/whitespace/control chars). */
    public static String sanitizeVipUid(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty() || s.length() > MAX_VIP_UID_LEN) return null;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '.' || c == '_' || c == ':' || c == '@' || c == '-';
            if (!ok) return null;
        }
        return s;
    }

    private static final Object LOCK = new Object();
    private static final LinkedHashSet<String> VIP_UIDS = new LinkedHashSet<>();
    private static final LinkedHashSet<String> SAVED_MOMENT_IDS = new LinkedHashSet<>();
    private static final int LEDGER_EVICT_BATCH = 1_000;
    private static final Set<String> IN_FLIGHT_MOMENT_IDS = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger SESSION_SAVED_COUNT = new AtomicInteger(0);

    private static final ExecutorService DOWNLOAD_EXECUTOR = Executors.newFixedThreadPool(2, new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ZaxorVipAutoSave");
            t.setDaemon(true);
            return t;
        }
    });

    private static volatile File storageDir;
    private static volatile boolean loaded;

    private LocketVipStore() {
    }

    public static void init(Context context) {
        if (context == null || LocketPatchesSettings.isIsolatedProcess()) {
            return;
        }
        Context app = context.getApplicationContext();
        File filesDir = (app != null ? app : context).getFilesDir();
        if (filesDir != null) {
            initDir(filesDir);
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
        String clean = sanitizeVipUid(uid);
        if (clean == null) {
            return;
        }
        if (context != null) {
            init(context);
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (vip) {
                if (VIP_UIDS.size() < MAX_VIP_UIDS) {
                    VIP_UIDS.add(clean);
                }
            } else {
                VIP_UIDS.remove(clean);
            }
            persistVipListLocked();
        }
    }

    public static Set<String> getVipUidsSnapshot() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return Collections.unmodifiableSet(new LinkedHashSet<>(VIP_UIDS));
        }
    }

    /** Atomically replaces the VIP friend UID set (used by {@link LocketBackupManager}). */
    public static void replaceVipUids(Context context, java.util.Collection<String> uids) {
        if (context != null) {
            init(context);
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            VIP_UIDS.clear();
            if (uids != null) {
                for (String u : uids) {
                    String clean = sanitizeVipUid(u);
                    if (clean != null && VIP_UIDS.size() < MAX_VIP_UIDS) {
                        VIP_UIDS.add(clean);
                    }
                }
            }
            persistVipListLocked();
        }
    }

    public static int getVipCount() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return VIP_UIDS.size();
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
            init(context);
        }
        synchronized (LOCK) {
            SAVED_MOMENT_IDS.clear();
            File f = ledgerFile();
            if (f != null && f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    /** Called by {@link LocketBulkSaveManager#onMomentsChunkFromJs} for every freshly indexed batch. */
    public static void onMomentsIndexed(List<LocketBulkSaveManager.MomentItem> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS)) {
            return;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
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
    static List<LocketBulkSaveManager.MomentItem> selectPendingVipMoments(List<LocketBulkSaveManager.MomentItem> items) {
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
                if (url != null && url.startsWith("http")) {
                    pending.add(item);
                }
            }
        }
        return pending;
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
        if (mediaUrl == null || !mediaUrl.startsWith("http")) {
            return false;
        }
        boolean isVideo = item.isVideo();
        String ext = isVideo ? ".mp4" : ".jpg";
        String mime = isVideo ? "video/mp4" : "image/jpeg";
        long dateMs = item.timestampMs > 0L ? item.timestampMs : System.currentTimeMillis();
        String authorTag = sanitizeFileTag(LocketFriendMuteStore.resolveDisplayName(ctx, item.authorUid));
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(dateMs));
        String fileName = "Locket_VIP_" + authorTag + "_" + ts + "_" + shortHash(item.uid) + ext;

        HttpURLConnection conn = (HttpURLConnection) new URL(mediaUrl).openConnection();
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestMethod("GET");
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return false;
            }
            try (InputStream in = conn.getInputStream()) {
                if (Build.VERSION.SDK_INT >= 29) {
                    return saveViaMediaStore(ctx, in, fileName, mime, isVideo, dateMs, useSubfolder);
                }
                return saveViaLegacyDir(ctx, in, fileName, mime, isVideo, dateMs, useSubfolder);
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
        cv.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath);
        cv.put(MediaStore.MediaColumns.DATE_TAKEN, dateMs);
        cv.put(MediaStore.MediaColumns.IS_PENDING, 1);

        Uri collection = isVideo
                ? MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                : MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        Uri uri = cr.insert(collection, cv);
        if (uri == null) {
            // OEM Scoped Storage fallback: Movies for videos, Pictures for images.
            String primaryDir = isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES;
            String fallbackRel = useSubfolder
                    ? (primaryDir + "/Locket/VIP")
                    : (primaryDir + "/Locket");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, fallbackRel);
            relPath = fallbackRel;
            uri = cr.insert(collection, cv);
            if (uri == null) {
                return false;
            }
        }
        try {
            try (OutputStream out = cr.openOutputStream(uri)) {
                if (out == null) {
                    cr.delete(uri, null, null);
                    return false;
                }
                copyBounded(in, out);
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            cr.update(uri, done, null, null);
            LocketPatchesLogger.info("VipAutoSave", "Archived VIP moment -> " + relPath + "/" + fileName);
            return true;
        } catch (IOException ex) {
            cr.delete(uri, null, null);
            throw ex;
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean saveViaLegacyDir(
            Context ctx,
            InputStream in,
            String fileName,
            String mime,
            boolean isVideo,
            long dateMs,
            boolean useSubfolder
    ) throws IOException {
        if (ctx.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            LocketPatchesLogger.warn("VipAutoSave", "WRITE_EXTERNAL_STORAGE not granted on API < 29");
            return false;
        }
        File dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File dir = useSubfolder ? new File(new File(dcim, "Locket"), "VIP") : new File(dcim, "Locket");
        if (!dir.exists() && !dir.mkdirs()) {
            File altRoot = Environment.getExternalStoragePublicDirectory(
                    isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES);
            dir = useSubfolder ? new File(new File(altRoot, "Locket"), "VIP") : new File(altRoot, "Locket");
            if (!dir.exists() && !dir.mkdirs()) {
                return false;
            }
        }
        File outFile = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            copyBounded(in, fos);
        }
        if (dateMs > 0L) {
            //noinspection ResultOfMethodCallIgnored
            outFile.setLastModified(dateMs);
        }
        MediaScannerConnection.scanFile(ctx.getApplicationContext(), new String[]{outFile.getAbsolutePath()}, new String[]{mime}, null);
        LocketPatchesLogger.info("VipAutoSave", "Archived VIP moment -> " + outFile.getAbsolutePath());
        return true;
    }

    private static void copyBounded(InputStream in, OutputStream out) throws IOException {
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
        out.flush();
    }

    static String sanitizeFileTag(String name) {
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
        if (s == null) return "0000";
        return String.format(Locale.US, "%06x", s.hashCode() & 0x00FFFFFF);
    }

    static void markSaved(String momentUid) {
        if (momentUid == null || momentUid.trim().isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (SAVED_MOMENT_IDS.contains(momentUid)) {
                return;
            }
            boolean compacted = false;
            if (SAVED_MOMENT_IDS.size() >= MAX_LEDGER_ENTRIES) {
                int toEvict = Math.min(LEDGER_EVICT_BATCH, SAVED_MOMENT_IDS.size());
                java.util.Iterator<String> it = SAVED_MOMENT_IDS.iterator();
                for (int i = 0; i < toEvict && it.hasNext(); i++) {
                    it.next();
                    it.remove();
                }
                compacted = true;
            }
            SAVED_MOMENT_IDS.add(momentUid);
            if (compacted) {
                rewriteLedgerAtomicLocked();
            } else {
                appendLedgerLocked(momentUid);
            }
        }
    }

    static int getSavedLedgerSizeForTesting() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return SAVED_MOMENT_IDS.size();
        }
    }

    static boolean isSavedInLedgerForTesting(String momentUid) {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return SAVED_MOMENT_IDS.contains(momentUid);
        }
    }

    private static void rewriteLedgerAtomicLocked() {
        File lf = ledgerFile();
        if (lf == null) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder(SAVED_MOMENT_IDS.size() * 24);
            for (String id : SAVED_MOMENT_IDS) {
                sb.append(id).append('\n');
            }
            byte[] data = sb.toString().getBytes(StandardCharsets.UTF_8);
            File tmp = new File(lf.getParentFile(), LEDGER_FILE_NAME + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(data);
                fos.flush();
            }
            if (!tmp.renameTo(lf)) {
                try (FileOutputStream fos = new FileOutputStream(lf)) {
                    fos.write(data);
                    fos.flush();
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        loaded = true;
        VIP_UIDS.clear();
        SAVED_MOMENT_IDS.clear();
        File vf = vipFile();
        if (vf != null && vf.isFile()) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(vf), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null && VIP_UIDS.size() < MAX_VIP_UIDS) {
                    String clean = sanitizeVipUid(line);
                    if (clean != null) {
                        VIP_UIDS.add(clean);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        File lf = ledgerFile();
        if (lf != null && lf.isFile()) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(lf), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null && SAVED_MOMENT_IDS.size() < MAX_LEDGER_ENTRIES) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) {
                        SAVED_MOMENT_IDS.add(trimmed);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void persistVipListLocked() {
        File vf = vipFile();
        if (vf == null) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            for (String uid : VIP_UIDS) {
                sb.append(uid).append('\n');
            }
            byte[] data = sb.toString().getBytes(StandardCharsets.UTF_8);
            File tmp = new File(vf.getParentFile(), VIP_FILE_NAME + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(data);
                fos.flush();
            }
            if (!tmp.renameTo(vf)) {
                try (FileOutputStream fos = new FileOutputStream(vf)) {
                    fos.write(data);
                    fos.flush();
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("VipAutoSave", "Persist VIP list failed: " + t.getMessage());
        }
    }

    private static void appendLedgerLocked(String momentUid) {
        File lf = ledgerFile();
        if (lf == null) {
            return;
        }
        try (FileOutputStream fos = new FileOutputStream(lf, true)) {
            fos.write((momentUid + "\n").getBytes(StandardCharsets.UTF_8));
            fos.flush();
        } catch (Throwable ignored) {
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
            VIP_UIDS.clear();
            SAVED_MOMENT_IDS.clear();
            IN_FLIGHT_MOMENT_IDS.clear();
            storageDir = null;
            loaded = false;
        }
    }
}
