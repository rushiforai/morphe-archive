/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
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
                if (isSafeHttpsUrl(url)) {
                    pending.add(item);
                }
            }
        }
        return pending;
    }

    private static final int MAX_VIP_REDIRECTS = 3;
    private static final long MAX_VIP_DOWNLOAD_BYTES = 64L * 1024L * 1024L;

    static boolean isSafeHttpsUrl(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > 2048) {
            return false;
        }
        for (int i = 0; i < raw.length(); i++) {
            if (raw.charAt(i) <= 0x20) {
                return false;
            }
        }
        try {
            URL u = new URL(raw);
            if (!"https".equalsIgnoreCase(u.getProtocol())) {
                return false;
            }
            if (u.getUserInfo() != null && !u.getUserInfo().isEmpty()) {
                return false;
            }
            int port = u.getPort();
            if (port != -1 && port != 443) {
                return false;
            }
            String host = u.getHost();
            if (host == null || host.isEmpty() || host.startsWith("[")) {
                return false;
            }
            String lower = host.toLowerCase(Locale.US);
            while (lower.endsWith(".")) {
                lower = lower.substring(0, lower.length() - 1);
            }
            int lastDot = lower.lastIndexOf('.');
            if (lastDot <= 0 || lower.startsWith(".") || lower.contains("..")) {
                return false;
            }
            String tld = lower.substring(lastDot + 1);
            // Require a real DNS TLD (alphabetic or punycode); rejects decimal/octal/hex IPv4 literals.
            if (!isValidDnsTld(tld)) {
                return false;
            }
            if (lower.equals("localhost")
                    || lower.endsWith(".localhost")
                    || lower.endsWith(".local")
                    || lower.endsWith(".internal")
                    || lower.endsWith(".arpa")
                    || lower.endsWith(".nip.io")
                    || lower.endsWith(".sslip.io")
                    || lower.endsWith(".xip.io")) {
                return false;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isValidDnsTld(String tld) {
        if (tld == null || tld.length() < 2 || tld.length() > 63) {
            return false;
        }
        if (tld.startsWith("xn--")) {
            if (tld.length() <= 4) return false;
            for (int i = 4; i < tld.length(); i++) {
                char c = tld.charAt(i);
                if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-')) {
                    return false;
                }
            }
            return true;
        }
        for (int i = 0; i < tld.length(); i++) {
            char c = tld.charAt(i);
            if (c < 'a' || c > 'z') {
                return false;
            }
        }
        return true;
    }

    static boolean isPublicAddress(java.net.InetAddress addr) {
        if (addr == null
                || addr.isAnyLocalAddress()
                || addr.isLoopbackAddress()
                || addr.isLinkLocalAddress()
                || addr.isSiteLocalAddress()
                || addr.isMulticastAddress()) {
            return false;
        }
        byte[] b = addr.getAddress();
        if (b == null) return false;
        if (b.length == 4) {
            return isPublicIpv4Bytes(b[0] & 0xFF, b[1] & 0xFF, b[2] & 0xFF);
        }
        if (b.length == 16) {
            // Reject IPv6 ULA fc00::/7, link-local fe80::/10, and transition/special ranges
            // (NAT64 64:ff9b::/96, 6to4 2002::/16, Teredo 2001:0000::/32, IPv4-compatible ::/96)
            int b0 = b[0] & 0xFF;
            int b1 = b[1] & 0xFF;
            int b2 = b[2] & 0xFF;
            int b3 = b[3] & 0xFF;
            if ((b0 & 0xFE) == 0xFC) return false;
            if (b0 == 0xFE && (b1 & 0xC0) == 0x80) return false;
            if (b0 == 0x20 && b1 == 0x02) return false; // 2002::/16 6to4
            if (b0 == 0x20 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00) return false; // 2001::/32 Teredo
            if (b0 == 0x00 && b1 == 0x64 && b2 == 0xFF && b3 == 0x9B) return false; // 64:ff9b::/96 NAT64
            // Reject IPv4-mapped (::ffff:a.b.c.d) & IPv4-compatible (::/96) IPv6
            boolean first10Zero = true;
            for (int i = 0; i < 10; i++) {
                if (b[i] != 0) {
                    first10Zero = false;
                    break;
                }
            }
            if (first10Zero) {
                int b10 = b[10] & 0xFF;
                int b11 = b[11] & 0xFF;
                if (b10 == 0x00 && b11 == 0x00) {
                    return false; // ::/96 (loopback/unspecified/IPv4-compatible)
                }
                if (b10 == 0xFF && b11 == 0xFF) {
                    return isPublicIpv4Bytes(b[12] & 0xFF, b[13] & 0xFF, b[14] & 0xFF);
                }
            }
            return true;
        }
        return false;
    }

    private static boolean isPublicIpv4Bytes(int o0, int o1, int o2) {
        if (o0 == 0 || o0 == 10 || o0 == 127 || o0 >= 224) return false;
        if (o0 == 100 && (o1 & 0xC0) == 64) return false; // 100.64.0.0/10 CGNAT/Tailscale
        if (o0 == 169 && o1 == 254) return false;         // 169.254.0.0/16 Link-local
        if (o0 == 172 && o1 >= 16 && o1 <= 31) return false; // 172.16.0.0/12 RFC1918
        if (o0 == 192 && o1 == 168) return false;         // 192.168.0.0/16 RFC1918
        if (o0 == 192 && o1 == 0 && o2 == 0) return false; // 192.0.0.0/24 IETF protocol
        if (o0 == 198 && (o1 == 18 || o1 == 19)) return false; // 198.18.0.0/15 benchmark
        return true;
    }

    static boolean isResolvedHostPublic(String host) {
        if (host == null || host.isEmpty()) return false;
        try {
            java.net.InetAddress[] resolved = java.net.InetAddress.getAllByName(host);
            if (resolved == null || resolved.length == 0) return false;
            for (java.net.InetAddress a : resolved) {
                if (!isPublicAddress(a)) {
                    return false;
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Opens an HTTPS GET connection with strict per-hop RFC 1123 host + public-IP SSRF validation
     * and manual redirect handling (instanceFollowRedirects=false). Caller must disconnect().
     */
    static HttpURLConnection openSafeHttpsGet(
            String rawUrl,
            String userAgent,
            String acceptHeader,
            int connectTimeoutMs,
            int readTimeoutMs,
            int maxRedirects
    ) throws IOException {
        String currentUrl = rawUrl;
        for (int hop = 0; hop <= Math.max(0, maxRedirects); hop++) {
            if (!isSafeHttpsUrl(currentUrl)) {
                throw new IOException("Blocked unsafe or non-HTTPS URL");
            }
            URL hopUrl = new URL(currentUrl);
            if (!isResolvedHostPublic(hopUrl.getHost())) {
                throw new IOException("Blocked non-public resolved host");
            }
            HttpURLConnection conn = (HttpURLConnection) hopUrl.openConnection();
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            if (userAgent != null && !userAgent.isEmpty()) {
                conn.setRequestProperty("User-Agent", userAgent);
            }
            if (acceptHeader != null && !acceptHeader.isEmpty()) {
                conn.setRequestProperty("Accept", acceptHeader);
            }
            int code;
            try {
                code = conn.getResponseCode();
            } catch (IOException | RuntimeException e) {
                conn.disconnect();
                throw e;
            }
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) {
                    throw new IOException("Redirect without Location header");
                }
                currentUrl = new URL(hopUrl, loc).toString();
                continue;
            }
            return conn;
        }
        throw new IOException("Too many redirects");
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
        if (!isSafeHttpsUrl(mediaUrl)) {
            return false;
        }
        boolean isVideo = item.isVideo();
        String ext = isVideo ? ".mp4" : ".jpg";
        String mime = isVideo ? "video/mp4" : "image/jpeg";
        long dateMs = item.timestampMs > 0L ? item.timestampMs : System.currentTimeMillis();
        String authorTag = sanitizeFileTag(LocketFriendMuteStore.resolveDisplayName(ctx, item.authorUid));
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(dateMs));
        String fileName = "Locket_VIP_" + authorTag + "_" + ts + "_" + shortHash(item.uid) + ext;

        String currentUrl = mediaUrl;
        HttpURLConnection conn = null;
        try {
            int code = -1;
            for (int hop = 0; hop <= MAX_VIP_REDIRECTS; hop++) {
                if (!isSafeHttpsUrl(currentUrl)) {
                    return false;
                }
                URL hopUrl = new URL(currentUrl);
                if (!isResolvedHostPublic(hopUrl.getHost())) {
                    return false;
                }
                conn = (HttpURLConnection) hopUrl.openConnection();
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestMethod("GET");
                code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (loc == null || loc.isEmpty()) {
                        return false;
                    }
                    currentUrl = new URL(new URL(currentUrl), loc).toString();
                    continue;
                }
                break;
            }
            if (conn == null || code < 200 || code >= 300) {
                return false;
            }
            long contentLength = conn.getContentLengthLong();
            if (contentLength > MAX_VIP_DOWNLOAD_BYTES) {
                return false;
            }
            try (InputStream in = new BoundedInputStream(conn.getInputStream(), MAX_VIP_DOWNLOAD_BYTES)) {
                if (Build.VERSION.SDK_INT >= 29) {
                    return saveViaMediaStore(ctx, in, fileName, mime, isVideo, dateMs, useSubfolder);
                }
                return saveViaLegacyDir(ctx, in, fileName, mime, isVideo, dateMs, useSubfolder);
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static final class BoundedInputStream extends InputStream {
        private final InputStream delegate;
        private long remaining;

        BoundedInputStream(InputStream delegate, long maxBytes) {
            this.delegate = delegate;
            this.remaining = maxBytes;
        }

        @Override
        public int read() throws IOException {
            if (remaining <= 0L) {
                int extra = delegate.read();
                if (extra == -1) return -1;
                throw new IOException("VIP download exceeded byte cap");
            }
            int b = delegate.read();
            if (b >= 0) remaining--;
            return b;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            if (len == 0) return 0;
            if (remaining <= 0L) {
                int extra = delegate.read();
                if (extra == -1) return -1;
                throw new IOException("VIP download exceeded byte cap");
            }
            int toRead = (int) Math.min(len, remaining);
            int n = delegate.read(b, off, toRead);
            if (n > 0) remaining -= n;
            return n;
        }

        @Override
        public void close() throws IOException {
            delegate.close();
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
        try {
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                copyBounded(in, fos);
            }
        } catch (IOException ex) {
            //noinspection ResultOfMethodCallIgnored
            outFile.delete();
            throw ex;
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
            if (total > MAX_VIP_DOWNLOAD_BYTES) {
                throw new IOException("VIP media exceeded 64 MB safety limit");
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
