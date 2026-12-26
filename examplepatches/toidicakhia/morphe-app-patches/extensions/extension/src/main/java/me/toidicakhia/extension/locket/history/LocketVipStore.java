/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira, k4z3x0r
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketFriendExtras;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Manages the user's VIP friend list and automatically archives incoming Moments from those
 * friends into configurable custom folders (e.g. {@code Pictures/image/Lmao} or
 * {@code DCIM/Locket/Lmao}) with persistent deduplication and strict HTTPS CDN validation.
 *
 * <p>Adapted from {@code RyuuseiAkira/locket-patches} and {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketVipStore {

    private static final String TAG = "LocketVipStore";
    private static final String VIP_FILE_NAME = "locket_vip_friends.json";
    private static final String LEDGER_FILE_NAME = "locket_vip_saved_ledger.txt";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 20_000;
    private static final int MAX_REDIRECTS = 3;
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
    private static final LinkedHashMap<String, String> VIP_MAP = new LinkedHashMap<>();
    private static final Set<String> VIP_FAST_SET = ConcurrentHashMap.newKeySet();
    private static final LinkedHashSet<String> SAVED_MOMENT_IDS = new LinkedHashSet<>();
    private static final Set<String> IN_FLIGHT_MOMENT_IDS = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger SESSION_SAVED_COUNT = new AtomicInteger(0);

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketVipStoreIO");
        t.setDaemon(true);
        return t;
    });

    private static final ExecutorService DOWNLOAD_EXECUTOR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "LocketVipAutoSave");
        t.setDaemon(true);
        return t;
    });

    private static volatile File storageDir;
    private static volatile boolean loaded;
    private static boolean ledgerClearedBeforeLoad;

    private LocketVipStore() {}

    public static void init(Context context) {
        if (context == null || isIsolatedProcessSafe()) {
            return;
        }
        Context app = context.getApplicationContext();
        File filesDir = (app != null ? app : context).getFilesDir();
        if (filesDir == null) {
            return;
        }
        final boolean needLoad;
        synchronized (LOCK) {
            if (!filesDir.equals(storageDir)) {
                storageDir = filesDir;
                loaded = false;
                ledgerClearedBeforeLoad = false;
                VIP_MAP.clear();
                VIP_FAST_SET.clear();
                SAVED_MOMENT_IDS.clear();
            }
            needLoad = !loaded;
        }
        if (needLoad) {
            IO_EXECUTOR.execute(LocketVipStore::ensureLoaded);
        }
    }

    static void initDir(File dir) {
        initDirLazy(dir);
        if (dir != null) {
            ensureLoaded();
        } else {
            flushIoForTest();
        }
    }

    /** Sets storage directory without eagerly loading from disk (used by unit tests for load races). */
    static void initDirLazy(File dir) {
        synchronized (LOCK) {
            storageDir = dir;
            loaded = false;
            ledgerClearedBeforeLoad = false;
            VIP_MAP.clear();
            VIP_FAST_SET.clear();
            SAVED_MOMENT_IDS.clear();
            IN_FLIGHT_MOMENT_IDS.clear();
        }
    }

    static void flushIoForTest() {
        try {
            IO_EXECUTOR.submit(() -> {}).get(5L, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }
    }

    public static boolean isVip(String uid) {
        String clean = sanitizeVipUid(uid);
        if (clean == null) {
            return false;
        }
        ensureLoaded();
        synchronized (LOCK) {
            return VIP_MAP.containsKey(clean);
        }
    }

    /** Lock-free UI-thread check against already-loaded VIP set (never blocks on LOCK or disk). */
    public static boolean isVipFast(String uid) {
        String clean = sanitizeVipUid(uid);
        return clean != null && VIP_FAST_SET.contains(clean);
    }

    /** Lock-free UI-thread count against already-loaded VIP set (never blocks on LOCK or disk). */
    public static int getVipCountFast() {
        return VIP_FAST_SET.size();
    }

    /** Runs a task on the dedicated VIP store IO executor. */
    public static void executeIo(Runnable task) {
        if (task != null) {
            IO_EXECUTOR.execute(task);
        }
    }

    /** Updates VIP membership off the UI thread and invokes {@code onDone} on the main thread. */
    public static void setVipAsync(Context context, String uid, String displayName, boolean vip, Runnable onDone) {
        final Context appCtx =
                context != null && context.getApplicationContext() != null ? context.getApplicationContext() : context;
        IO_EXECUTOR.execute(() -> {
            setVip(appCtx, uid, displayName, vip);
            if (onDone != null) {
                try {
                    Looper main = Looper.getMainLooper();
                    if (main != null) {
                        new Handler(main).post(onDone);
                        return;
                    }
                } catch (Throwable ignored) {
                }
                onDone.run();
            }
        });
    }

    public static void setVip(Context context, String uid, String displayName, boolean vip) {
        if (context != null) {
            setStorageDirOnly(context);
        }
        String clean = sanitizeVipUid(uid);
        if (clean == null) {
            return;
        }
        ensureLoaded();
        final File target;
        final byte[] snapshotBytes;
        final long gen;
        synchronized (LOCK) {
            if (vip) {
                if (!VIP_MAP.containsKey(clean) && VIP_MAP.size() >= MAX_VIP_UIDS) {
                    LocketLogger.w(TAG, "VIP list reached cap (" + MAX_VIP_UIDS + ")");
                    return;
                }
                String safeName = displayName != null ? displayName.trim() : "";
                if (safeName.isEmpty()) {
                    safeName = VIP_MAP.getOrDefault(clean, "");
                }
                VIP_MAP.put(clean, safeName);
                VIP_FAST_SET.add(clean);
            } else {
                VIP_MAP.remove(clean);
                VIP_FAST_SET.remove(clean);
            }
            target = vipFile();
            snapshotBytes = buildVipJsonBytesLocked();
            gen = VIP_PERSIST_GEN.incrementAndGet();
        }
        schedulePersistVipAsync(target, snapshotBytes, gen);
    }

    public static Map<String, String> getVipFriendsSnapshot() {
        ensureLoaded();
        synchronized (LOCK) {
            return Collections.unmodifiableMap(new LinkedHashMap<>(VIP_MAP));
        }
    }

    public static Set<String> getVipUidsSnapshot() {
        ensureLoaded();
        synchronized (LOCK) {
            return Collections.unmodifiableSet(new LinkedHashSet<>(VIP_MAP.keySet()));
        }
    }

    public static int getVipCount() {
        ensureLoaded();
        synchronized (LOCK) {
            return VIP_MAP.size();
        }
    }

    public static int getSavedVipCount() {
        ensureLoaded();
        synchronized (LOCK) {
            return SAVED_MOMENT_IDS.size();
        }
    }

    public static void clearVipSavedLedger(Context context) {
        if (context != null) {
            setStorageDirOnly(context);
        }
        final File lf;
        final long gen;
        synchronized (LOCK) {
            SAVED_MOMENT_IDS.clear();
            if (!loaded) {
                ledgerClearedBeforeLoad = true;
            }
            gen = LEDGER_PERSIST_GEN.incrementAndGet();
            lf = ledgerFile();
        }
        if (lf != null) {
            IO_EXECUTOR.execute(() -> {
                synchronized (IO_LOCK) {
                    if (gen == LEDGER_PERSIST_GEN.get() && lf.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        lf.delete();
                    }
                }
            });
        }
    }

    /**
     * Resolves the effective display name for a friend, honoring {@link LocketFriendExtras} custom
     * nicknames when active, else {@code senderDisplayName}, else cached VIP/History name.
     */
    public static String resolveFriendDisplayName(String uid, String senderDisplayName) {
        String base = senderDisplayName != null ? senderDisplayName.trim() : "";
        if (uid != null && base.equals(uid.trim())) {
            // Entries saved before the sender name was known hold the raw uid.
            base = "";
        }
        if (base.isEmpty() && uid != null) {
            base = LocketHistoryBridge.resolveKnownFriendName(uid);
        }
        if (base.isEmpty() && uid != null) {
            synchronized (LOCK) {
                String stored = VIP_MAP.get(uid.trim());
                if (stored != null && !stored.trim().isEmpty() && !stored.trim().equals(uid.trim())) {
                    base = stored.trim();
                }
            }
        }
        String resolved = LocketFriendExtras.resolveDisplayName(uid, base);
        if (resolved != null && !resolved.trim().isEmpty()) {
            return resolved.trim();
        }
        return base.isEmpty() ? "friend" : base;
    }

    /**
     * Computes the MediaStore relative folder for a VIP friend (honoring custom nicknames).
     */
    public static String resolveSaveFolderForFriend(String baseDir, String uid,
            String senderDisplayName, boolean perPersonSubfolder) {
        String effectiveName = resolveFriendDisplayName(uid, senderDisplayName);
        return resolveSaveFolder(baseDir, effectiveName, perPersonSubfolder);
    }

    /**
     * Pure-JVM testable VIP save folder resolver.
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code ("Pictures/image", "Lmao", true)} -> {@code "Pictures/image/Lmao"}</li>
     *   <li>{@code ("DCIM/Locket", "Lmao", true)} -> {@code "DCIM/Locket/Lmao"}</li>
     *   <li>{@code ("image", "Lmao", true)} -> {@code "Pictures/image/Lmao"}</li>
     *   <li>{@code ("Pictures/image", "Lmao", false)} -> {@code "Pictures/image/VIP"}</li>
     *   <li>{@code ("Pictures/image", "   ", true)} -> {@code "Pictures/image/friend"}</li>
     *   <li>{@code ("Pictures/image", "../Bad/Name", true)} -> {@code "Pictures/image/Bad_Name"}</li>
     * </ul>
     */
    public static String resolveSaveFolder(String baseDir, String friendName, boolean perPersonSubfolder) {
        if (!perPersonSubfolder) {
            return LocketGallerySaver.normalizeRelativeDir(baseDir, "VIP");
        }
        String safeFriend = LocketGallerySaver.sanitizeSingleSegment(friendName);
        if (safeFriend.isEmpty()) {
            safeFriend = "friend";
        }
        return LocketGallerySaver.normalizeRelativeDir(baseDir, safeFriend);
    }

    /** Evaluates an indexed batch of moments and queues off-thread downloads for unseen VIP entries. */
    public static void onMomentsIndexed(List<LocketHistoryMoment> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        if (!LocketSettings.VIP_AUTO_SAVE.isActive()) {
            return;
        }
        final Context ctx = LocketSettings.getAppContext();
        if (ctx != null) {
            setStorageDirOnly(ctx);
        }
        final List<LocketHistoryMoment> snapshot = new ArrayList<>(items);
        DOWNLOAD_EXECUTOR.execute(() -> {
            if (!LocketSettings.VIP_AUTO_SAVE.isActive()) {
                return;
            }
            List<LocketHistoryMoment> pending = selectPendingVipMoments(snapshot);
            if (pending.isEmpty()) {
                return;
            }
            final String baseDir = LocketSettings.VIP_SAVE_BASE_DIR.get();
            final boolean perPerson = LocketSettings.VIP_PER_PERSON_SUBFOLDER.get();
            for (LocketHistoryMoment item : pending) {
                if (!IN_FLIGHT_MOMENT_IDS.add(item.uid)) {
                    continue;
                }
                try {
                    if (!LocketSettings.VIP_AUTO_SAVE.isActive()) {
                        return;
                    }
                    if (downloadAndSaveVipMoment(ctx, item, baseDir, perPerson)) {
                        markSaved(item.uid);
                        SESSION_SAVED_COUNT.incrementAndGet();
                    }
                } catch (Throwable t) {
                    LocketLogger.w(TAG, "VIP save failed for " + item.uid, t);
                } finally {
                    IN_FLIGHT_MOMENT_IDS.remove(item.uid);
                }
            }
        });
    }

    /** Triggers an immediate scan of the last indexed History snapshot for unseen VIP moments. */
    public static boolean forceSyncNow() {
        List<LocketHistoryMoment> snap = LocketHistoryBridge.getLastIndexedMomentsSnapshot();
        if (snap == null || snap.isEmpty()) {
            return false;
        }
        onMomentsIndexed(snap);
        return true;
    }

    /** Pure filter helper returning unseen, deduplicated VIP moments with allowed HTTPS URLs. */
    public static List<LocketHistoryMoment> selectPendingVipMoments(List<LocketHistoryMoment> items) {
        List<LocketHistoryMoment> pending = new ArrayList<>();
        if (items == null || items.isEmpty()) {
            return pending;
        }
        Set<String> seenInBatch = new HashSet<>();
        ensureLoaded();
        synchronized (LOCK) {
            if (VIP_MAP.isEmpty()) {
                return pending;
            }
            for (LocketHistoryMoment item : items) {
                if (item == null || item.uid.isEmpty() || item.isOwn) {
                    continue;
                }
                if (item.authorUid.isEmpty() || !VIP_MAP.containsKey(item.authorUid)) {
                    continue;
                }
                if (!seenInBatch.add(item.uid)) {
                    continue;
                }
                if (SAVED_MOMENT_IDS.contains(item.uid) || IN_FLIGHT_MOMENT_IDS.contains(item.uid)) {
                    continue;
                }
                if (isAllowedMediaUrl(item.downloadUrl())) {
                    pending.add(item);
                }
            }
        }
        return pending;
    }

    /**
     * Pure-JVM URL validator enforcing {@code https://} and Locket / Firebase Storage / Google
     * Cloud Storage host allowlist to prevent SSRF.
     */
    public static boolean isAllowedMediaUrl(String url) {
        if (url == null) {
            return false;
        }
        String trimmed = url.trim();
        if (trimmed.length() <= 8 || trimmed.length() > 4096 || !trimmed.regionMatches(true, 0, "https://", 0, 8)) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch <= ' ' || ch == '\u007f') {
                return false;
            }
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

    /** Opens a redirect-validated HTTPS connection to an allowed media CDN URL. */
    public static HttpURLConnection openValidatedMediaConnection(String initialUrl,
            int connectTimeoutMs, int readTimeoutMs) throws IOException {
        String current = initialUrl;
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (!isAllowedMediaUrl(current)) {
                return null;
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setRequestMethod("GET");
            int code;
            try {
                code = conn.getResponseCode();
            } catch (IOException | RuntimeException ex) {
                conn.disconnect();
                throw ex;
            }
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String location = conn.getHeaderField("Location");
                conn.disconnect();
                if (location == null || location.trim().isEmpty()) {
                    return null;
                }
                current = new URL(new URL(current), location.trim()).toString();
                continue;
            }
            return conn;
        }
        return null;
    }

    /**
     * Returns {@code true} iff {@code item} should be downloaded and saved as a video (requires
     * both {@link LocketHistoryMoment#isVideo} and a non-empty {@link LocketHistoryMoment#videoUrl}
     * so video moments lacking a video URL fall back cleanly to saving their thumbnail image).
     */
    public static boolean isEffectiveVideo(LocketHistoryMoment item) {
        return item != null && item.isVideo && !item.videoUrl.isEmpty();
    }

    private static boolean downloadAndSaveVipMoment(Context ctx, LocketHistoryMoment item,
            String baseDir, boolean perPersonSubfolder) throws IOException {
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
                LocketLogger.w(TAG, "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
                return false;
            }
        }
        boolean effectiveVideo = isEffectiveVideo(item);
        long dateMs = item.timestampMs() > 0L ? item.timestampMs() : System.currentTimeMillis();
        String friendName = resolveFriendDisplayName(item.authorUid, item.senderName);
        String relativeFolder = resolveSaveFolder(baseDir, friendName, perPersonSubfolder);
        String authorTag = sanitizeFileTag(friendName);
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(dateMs));

        HttpURLConnection conn = openValidatedMediaConnection(mediaUrl, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
        if (conn == null) {
            return false;
        }
        try {
            int code;
            try {
                code = conn.getResponseCode();
            } catch (IOException | RuntimeException ex) {
                conn.disconnect();
                throw ex;
            }
            if (code < 200 || code >= 300) {
                return false;
            }
            String contentType = conn.getContentType();
            String finalUrl = conn.getURL() != null ? conn.getURL().toString() : mediaUrl;
            String[] extAndMime = resolveExtensionAndMime(effectiveVideo, finalUrl, contentType);
            String fileName = "Locket_VIP_" + authorTag + "_" + ts + "_" + shortHash(item.uid) + extAndMime[0];
            try (InputStream in = conn.getInputStream()) {
                boolean saved = LocketGallerySaver.saveStreamToRelativePath(ctx, in, relativeFolder, fileName,
                        extAndMime[1], effectiveVideo, dateMs, MAX_MEDIA_BYTES, false, false,
                        out -> LocketGallerySaver.copyBoundedNonEmpty(in, out, MAX_MEDIA_BYTES, true), TAG);
                if (saved) {
                    LocketLogger.d(TAG, "Archived VIP moment -> " + relativeFolder + "/" + fileName);
                }
                return saved;
            }
        } finally {
            conn.disconnect();
        }
    }

    public static String[] resolveExtensionAndMime(boolean isVideo, String url, String contentType) {
        if (isVideo) {
            return new String[] {".mp4", "video/mp4"};
        }
        String ct = contentType != null ? contentType.toLowerCase(Locale.US) : "";
        String lowerUrl = url != null ? url.toLowerCase(Locale.US) : "";
        if (ct.contains("webp") || lowerUrl.contains(".webp")) {
            return new String[] {".webp", "image/webp"};
        }
        if (ct.contains("png") || lowerUrl.contains(".png")) {
            return new String[] {".png", "image/png"};
        }
        return new String[] {".jpg", "image/jpeg"};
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
            return "000000";
        }
        return String.format(Locale.US, "%06x", s.hashCode() & 0x00FFFFFF);
    }

    static void markSaved(String momentUid) {
        if (momentUid == null) {
            return;
        }
        final String clean = momentUid.replace("\r", "").replace("\n", "").trim();
        if (clean.isEmpty() || clean.length() > MAX_UID_LENGTH) {
            return;
        }
        ensureLoaded();
        final File target;
        final boolean fullRewrite;
        final byte[] fullData;
        final long gen;
        synchronized (LOCK) {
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
                    if (gen == LEDGER_PERSIST_GEN.get()) {
                        writeAtomicBytes(target, LEDGER_FILE_NAME + ".tmp", fullData);
                    }
                }
            });
        } else {
            IO_EXECUTOR.execute(() -> {
                synchronized (IO_LOCK) {
                    if (gen == LEDGER_PERSIST_GEN.get()) {
                        appendLedgerLineLocked(target, clean);
                    }
                }
            });
        }
    }

    private static void setStorageDirOnly(Context context) {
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

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        final File dir;
        final long vipGenBeforeLoad;
        final long ledgerGenBeforeLoad;
        synchronized (LOCK) {
            if (loaded) {
                return;
            }
            if (storageDir == null && !isIsolatedProcessSafe()) {
                Context ctx = LocketSettings.getAppContext();
                if (ctx != null) {
                    Context app = ctx.getApplicationContext();
                    File filesDir = (app != null ? app : ctx).getFilesDir();
                    if (filesDir != null) {
                        storageDir = filesDir;
                    }
                }
            }
            dir = storageDir;
            if (dir == null) {
                return;
            }
            vipGenBeforeLoad = VIP_PERSIST_GEN.get();
            ledgerGenBeforeLoad = LEDGER_PERSIST_GEN.get();
        }

        // Perform disk I/O and JSON/ledger parsing OUTSIDE LOCK.
        File vf = new File(dir, VIP_FILE_NAME);
        File lf = new File(dir, LEDGER_FILE_NAME);
        String vipText = null;
        String ledgerText = null;
        synchronized (IO_LOCK) {
            if (vf.isFile()) {
                vipText = readUtf8Bounded(vf, MAX_STORE_FILE_BYTES);
            }
            if (lf.isFile()) {
                ledgerText = readUtf8Bounded(lf, MAX_STORE_FILE_BYTES);
            }
        }
        LinkedHashMap<String, String> parsedVips = parseVipText(vipText);
        LinkedHashSet<String> parsedLedger = parseLedgerText(ledgerText);

        synchronized (LOCK) {
            if (loaded || !dir.equals(storageDir)) {
                return;
            }
            loaded = true;
            if (VIP_PERSIST_GEN.get() == vipGenBeforeLoad) {
                VIP_MAP.clear();
                VIP_MAP.putAll(parsedVips);
                VIP_FAST_SET.clear();
                VIP_FAST_SET.addAll(VIP_MAP.keySet());
            } else {
                for (Map.Entry<String, String> e : parsedVips.entrySet()) {
                    if (VIP_MAP.size() < MAX_VIP_UIDS) {
                        VIP_MAP.putIfAbsent(e.getKey(), e.getValue());
                    }
                }
                VIP_FAST_SET.clear();
                VIP_FAST_SET.addAll(VIP_MAP.keySet());
            }

            if (!ledgerClearedBeforeLoad && LEDGER_PERSIST_GEN.get() == ledgerGenBeforeLoad) {
                if (SAVED_MOMENT_IDS.isEmpty()) {
                    SAVED_MOMENT_IDS.addAll(parsedLedger);
                } else {
                    LinkedHashSet<String> merged = new LinkedHashSet<>(parsedLedger);
                    merged.addAll(SAVED_MOMENT_IDS);
                    SAVED_MOMENT_IDS.clear();
                    SAVED_MOMENT_IDS.addAll(merged);
                }
            }
            ledgerClearedBeforeLoad = false;
        }
    }

    private static LinkedHashMap<String, String> parseVipText(String vipText) {
        LinkedHashMap<String, String> result = new LinkedHashMap<>();
        if (vipText == null || vipText.trim().isEmpty()) {
            return result;
        }
        String trimmed = vipText.trim();
        if (trimmed.startsWith("{")) {
            try {
                JSONObject obj = new JSONObject(trimmed);
                Iterator<String> keys = obj.keys();
                while (keys.hasNext() && result.size() < MAX_VIP_UIDS) {
                    String rawUid = keys.next();
                    String clean = sanitizeVipUid(rawUid);
                    if (clean != null) {
                        result.put(clean, obj.optString(rawUid, "").trim());
                    }
                }
            } catch (JSONException ignored) {
            }
        } else {
            // Backward-compatible line-per-UID format.
            for (String line : trimmed.split("\n")) {
                if (result.size() >= MAX_VIP_UIDS) {
                    break;
                }
                String clean = sanitizeVipUid(line);
                if (clean != null) {
                    result.put(clean, "");
                }
            }
        }
        return result;
    }

    private static LinkedHashSet<String> parseLedgerText(String ledgerText) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        if (ledgerText == null || ledgerText.isEmpty()) {
            return result;
        }
        for (String line : ledgerText.split("\n")) {
            String trimmed = line.replace("\r", "").trim();
            if (trimmed.isEmpty() || trimmed.length() > MAX_UID_LENGTH) {
                continue;
            }
            if (result.contains(trimmed)) {
                result.remove(trimmed);
            } else if (result.size() >= MAX_LEDGER_ENTRIES) {
                Iterator<String> it = result.iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            result.add(trimmed);
        }
        return result;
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

    private static byte[] buildVipJsonBytesLocked() {
        JSONObject obj = new JSONObject();
        for (Map.Entry<String, String> entry : VIP_MAP.entrySet()) {
            try {
                obj.put(entry.getKey(), entry.getValue() == null ? "" : entry.getValue());
            } catch (JSONException ignored) {
            }
        }
        return obj.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] buildLedgerBytesLocked() {
        StringBuilder sb = new StringBuilder(SAVED_MOMENT_IDS.size() * 24);
        for (String id : SAVED_MOMENT_IDS) {
            sb.append(id).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void schedulePersistVipAsync(File target, byte[] data, long gen) {
        if (target == null || data == null) {
            return;
        }
        IO_EXECUTOR.execute(() -> {
            synchronized (IO_LOCK) {
                if (gen == VIP_PERSIST_GEN.get()) {
                    writeAtomicBytes(target, VIP_FILE_NAME + ".tmp", data);
                }
            }
        });
    }

    private static void appendLedgerLineLocked(File lf, String momentUid) {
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

    interface FileRenamer {
        boolean rename(File from, File to);
    }

    static void writeAtomicBytes(File target, String tmpName, byte[] data) {
        writeAtomicBytes(target, tmpName, data, File::renameTo);
    }

    static void writeAtomicBytes(File target, String tmpName, byte[] data, FileRenamer renamer) {
        if (target == null || data == null || renamer == null) {
            return;
        }
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            return;
        }
        File tmp = new File(parent, tmpName);
        try (FileOutputStream fos = new FileOutputStream(tmp, false)) {
            fos.write(data);
            fos.flush();
            fos.getFD().sync();
        } catch (IOException e) {
            LocketLogger.w(TAG, "Failed writing atomic temp file " + tmp.getName(), e);
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return;
        }
        // Atomic same-filesystem overwrite first; fall back to backup swap so an existing file
        // is never lost if direct rename fails.
        if (!renamer.rename(tmp, target)) {
            File backup = new File(parent, target.getName() + ".bak");
            if (backup.exists()) {
                //noinspection ResultOfMethodCallIgnored
                backup.delete();
            }
            boolean backedUp = target.exists() && renamer.rename(target, backup);
            if (!renamer.rename(tmp, target)) {
                if (backedUp) {
                    renamer.rename(backup, target);
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                LocketLogger.w(TAG, "Failed atomic rename for " + target.getName());
                return;
            }
            if (backedUp) {
                //noinspection ResultOfMethodCallIgnored
                backup.delete();
            }
        }
    }

    static String readUtf8Bounded(File file, long maxBytes) {
        if (file == null || !file.isFile()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
                ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            long total = 0L;
            int n;
            while ((n = fis.read(buf)) >= 0) {
                if (n > 0) {
                    total += n;
                    if (total > maxBytes) {
                        return null;
                    }
                    baos.write(buf, 0, n);
                }
            }
            return baos.toString(StandardCharsets.UTF_8.name());
        } catch (IOException ignored) {
            return null;
        }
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

    private static File vipFile() {
        return storageDir == null ? null : new File(storageDir, VIP_FILE_NAME);
    }

    private static File ledgerFile() {
        return storageDir == null ? null : new File(storageDir, LEDGER_FILE_NAME);
    }
}
