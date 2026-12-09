// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBulkSaveManager.java
// Java / Android API 26+ / Bounded batch Moment downloader with MediaStore API 29+ & DCIM fallback and dedup ledger

package io.github.ryuuseiakira.locket.extension;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONException;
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
import java.net.InetAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordinates JS-to-Native Moment index streaming ({@code locket:moments:<json>}) and executes
 * bounded 2-thread full-quality photo/video downloads into {@code DCIM/Locket} with original
 * capture timestamps, clean cancellation reverse path, and persistent UID deduplication in
 * {@code files/locket_patches_saved_moments.txt}.
 */
@SuppressWarnings("unused")
public final class LocketBulkSaveManager {

    // --- World / runtime constants ---
    static final String LEDGER_FILE_NAME = "locket_patches_saved_moments.txt";
    private static final String DCIM_SUBFOLDER = "Locket";
    private static final String MEDIASTORE_COL_RELATIVE_PATH = "relative_path";
    private static final String MEDIASTORE_COL_IS_PENDING = "is_pending";
    private static final String MEDIASTORE_COL_DATE_TAKEN = "datetaken";
    private static final long INDEX_TIMEOUT_MS = 2500L;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final int WORKER_THREADS = 2;
    private static final int IO_BUFFER_BYTES = 16 * 1024;
    private static final long MAX_MEDIA_BYTES = 150L * 1024L * 1024L;
    private static final int MAX_INDEXED_MOMENTS = 25_000;
    private static final int PERMISSION_REQUEST_WRITE_STORAGE = 0x4C53;
    private static final double EPOCH_MS_THRESHOLD = 100_000_000_000.0d;
    private static final long VIP_AUTO_SYNC_INTERVAL_MS = 30_000L;
    private static final String USER_AGENT = "Locket/1.247.3 Android";

    private static final DateTimeFormatter FILE_TS_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)
                    .withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter SEARCH_DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)
                    .withZone(ZoneId.systemDefault());

    public enum Scope {
        ALL,
        MINE_ONLY,
        FRIENDS_ONLY,
        SPECIFIC_FRIEND
    }

    public enum MediaFilter {
        ALL,
        PHOTO_ONLY,
        VIDEO_ONLY
    }

    public interface SingleSaveCallback {
        void onDone(boolean saved);
    }

    public interface IndexListener {
        void onIndexReady(int totalMoments, int myCount, int friendsCount, List<String> authorUids);
    }

    public interface ProgressListener {
        void onProgress(int processed, int total, int downloaded, int skipped, int failed);

        void onFinished(int downloaded, int skipped, int failed, boolean cancelled);
    }

    /** Normalized immutable Moment descriptor parsed from Hermes HistoryProvider state. */
    public static final class MomentItem {
        public final String uid;
        public final String authorUid;
        public final String videoUrl;
        public final String thumbnailUrl;
        public final long timestampMs;
        public final String caption;

        public MomentItem(
                String uid,
                String authorUid,
                String videoUrl,
                String thumbnailUrl,
                long timestampMs,
                String caption
        ) {
            this.uid = uid != null ? uid : "";
            this.authorUid = authorUid != null ? authorUid : "";
            this.videoUrl = videoUrl != null ? videoUrl : "";
            this.thumbnailUrl = thumbnailUrl != null ? thumbnailUrl : "";
            this.timestampMs = Math.max(0L, timestampMs);
            this.caption = caption != null ? caption : "";
        }

        public boolean isVideo() {
            return !videoUrl.isEmpty();
        }

        public String downloadUrl() {
            return isVideo() ? videoUrl : thumbnailUrl;
        }
    }

    private static final Object INDEX_LOCK = new Object();
    private static final Object LEDGER_LOCK = new Object();
    private static final Object JOB_LOCK = new Object();
    private static volatile Handler cachedMainHandler;
    private static final ExecutorService SINGLE_SAVE_EXECUTOR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "LocketSingleSave");
        t.setDaemon(true);
        return t;
    });

    // Index state
    private static final Map<String, MomentItem> STAGING_MOMENTS = new LinkedHashMap<>();
    private static final Map<String, MomentItem> SNAPSHOT_MOMENTS = new LinkedHashMap<>();
    private static String currentAuthUid = "";
    private static int indexRequestGen;
    private static boolean indexDelivered = true;
    private static IndexListener pendingIndexListener;
    private static volatile long lastVipAutoSyncUptimeMs;

    // Persistent dedup ledger state
    private static File ledgerFilesDir;
    private static boolean ledgerLoaded;
    private static final Set<String> SAVED_UIDS = new LinkedHashSet<>();

    // Active download job state + reverse tracking
    private static volatile boolean jobRunning;
    private static volatile boolean jobCancelled;
    private static ExecutorService activePool;
    private static Thread coordinatorThread;
    private static final List<Future<?>> ACTIVE_FUTURES = new ArrayList<>();
    private static final List<HttpURLConnection> ACTIVE_CONNECTIONS = new ArrayList<>();
    private static volatile ProgressListener activeProgressListener;

    private LocketBulkSaveManager() {
    }

    /**
     * Throttled background trigger (at most once per 30 seconds) requesting a fresh Moment index
     * from JS whenever VIP Friends Auto-Save is active and at least one VIP friend is configured.
     */
    public static void maybeAutoSyncForVip() {
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isVipAutoSaveActive()
                || LocketVipStore.getVipCount() <= 0) {
            return;
        }
        if (jobRunning) {
            return;
        }
        synchronized (INDEX_LOCK) {
            if (!indexDelivered) {
                return;
            }
        }
        long now = safeUptimeMillis();
        long prev = lastVipAutoSyncUptimeMs;
        if (prev > 0L && (now - prev) >= 0L && (now - prev) < VIP_AUTO_SYNC_INTERVAL_MS) {
            return;
        }
        boolean emitted = requestMomentIndexFromJs(null);
        if (emitted) {
            lastVipAutoSyncUptimeMs = now;
        }
    }

    /**
     * Unthrottled user-initiated VIP moment sync requesting a fresh Moment index from JS once.
     * Stamps the background throttle timestamp only if the JS emit succeeded.
     */
    public static boolean forceSyncForVip() {
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isVipAutoSaveActive()
                || LocketVipStore.getVipCount() <= 0) {
            return false;
        }
        boolean emitted = requestMomentIndexFromJs(null);
        if (emitted) {
            lastVipAutoSyncUptimeMs = safeUptimeMillis();
        }
        return emitted;
    }

    /**
     * Resets the JS chunk staging buffer, emits {@code moments} over {@link LocketJsChannel},
     * and invokes {@code listener} once all chunks arrive or after a 2500 ms UI timeout.
     *
     * @return {@code true} if the JS event was emitted cleanly, {@code false} if the channel was unavailable.
     */
    public static boolean requestMomentIndexFromJs(final IndexListener listener) {
        final int gen;
        synchronized (INDEX_LOCK) {
            indexRequestGen++;
            gen = indexRequestGen;
            STAGING_MOMENTS.clear();
            pendingIndexListener = listener;
            indexDelivered = false;
        }

        Handler mainHandler = resolveMainHandler();
        if (mainHandler != null) {
            mainHandler.postDelayed(() -> {
                IndexSummary summary = null;
                IndexListener target = null;
                synchronized (INDEX_LOCK) {
                    if (gen == indexRequestGen && !indexDelivered) {
                        indexDelivered = true;
                        target = pendingIndexListener;
                        pendingIndexListener = null;
                        if (!STAGING_MOMENTS.isEmpty()) {
                            SNAPSHOT_MOMENTS.clear();
                            SNAPSHOT_MOMENTS.putAll(STAGING_MOMENTS);
                        }
                        summary = buildIndexSummaryLocked();
                    }
                }
                if (target != null && summary != null) {
                    target.onIndexReady(
                            summary.totalMoments,
                            summary.myCount,
                            summary.friendsCount,
                            summary.authorUids
                    );
                }
            }, INDEX_TIMEOUT_MS);
        }

        boolean emitted = LocketJsChannel.emit("moments", "", 0.0d);
        if (!emitted) {
            IndexSummary fallback = null;
            IndexListener target = null;
            synchronized (INDEX_LOCK) {
                if (gen == indexRequestGen && !indexDelivered) {
                    indexDelivered = true;
                    target = pendingIndexListener;
                    pendingIndexListener = null;
                    if (target != null) {
                        fallback = buildIndexSummaryLocked();
                    }
                }
            }
            if (target != null && fallback != null) {
                final IndexListener cb = target;
                final IndexSummary res = fallback;
                if (mainHandler != null) {
                    mainHandler.post(() -> cb.onIndexReady(
                            res.totalMoments,
                            res.myCount,
                            res.friendsCount,
                            res.authorUids
                    ));
                } else {
                    cb.onIndexReady(
                            res.totalMoments,
                            res.myCount,
                            res.friendsCount,
                            res.authorUids
                    );
                }
            }
        }
        return emitted;
    }

    /**
     * Consumes a chunk payload from {@code locket:moments:<json>} of shape
     * {@code { index, total, uid, items: [...] }}.
     */
    public static void onMomentsChunkFromJs(String chunkJson) {
        if (chunkJson == null || chunkJson.isEmpty()) {
            return;
        }
        JSONObject root;
        try {
            root = new JSONObject(chunkJson);
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("BulkSave", "Malformed moments chunk JSON: " + ex.getMessage());
            return;
        }

        int index = root.optInt("index", 0);
        int total = root.optInt("total", 0);
        String uid = root.optString("uid", "").trim();
        JSONArray items = root.optJSONArray("items");
        int itemsLen = items != null ? items.length() : 0;

        List<MomentItem> parsedBatch = new ArrayList<>(Math.max(0, itemsLen));
        if (items != null) {
            int limit = Math.min(itemsLen, MAX_INDEXED_MOMENTS);
            for (int i = 0; i < limit; i++) {
                JSONObject raw = items.optJSONObject(i);
                MomentItem parsed = parseMomentItem(raw);
                if (parsed != null) {
                    parsedBatch.add(parsed);
                }
            }
        }

        IndexListener toDeliver = null;
        IndexSummary summary = null;
        boolean completedSnapshot = false;
        synchronized (INDEX_LOCK) {
            if (!uid.isEmpty()) {
                currentAuthUid = uid;
            }
            if (index == 0) {
                STAGING_MOMENTS.clear();
                if (total == 0) {
                    SNAPSHOT_MOMENTS.clear();
                }
            }
            for (MomentItem item : parsedBatch) {
                if (STAGING_MOMENTS.size() < MAX_INDEXED_MOMENTS) {
                    STAGING_MOMENTS.put(item.uid, item);
                }
                if (SNAPSHOT_MOMENTS.size() < MAX_INDEXED_MOMENTS) {
                    SNAPSHOT_MOMENTS.put(item.uid, item);
                }
            }
            boolean complete = total <= 0 || (index >= 0 && (index + itemsLen) >= total);
            if (complete) {
                completedSnapshot = true;
                if (total > 0 && !STAGING_MOMENTS.isEmpty()) {
                    SNAPSHOT_MOMENTS.clear();
                    SNAPSHOT_MOMENTS.putAll(STAGING_MOMENTS);
                }
                if (!indexDelivered) {
                    indexDelivered = true;
                    toDeliver = pendingIndexListener;
                    pendingIndexListener = null;
                    summary = buildIndexSummaryLocked();
                }
            }
        }

        if (completedSnapshot && LocketPatchesSettings.isVipAutoSaveActive()) {
            LocketVipStore.onMomentsSnapshot(getSnapshotMomentsForTesting());
        }

        if (toDeliver != null && summary != null) {
            final IndexListener cb = toDeliver;
            final IndexSummary snap = summary;
            postToMainOrRun(() -> cb.onIndexReady(
                    snap.totalMoments,
                    snap.myCount,
                    snap.friendsCount,
                    snap.authorUids
            ));
        }
    }

    /** Parses a single raw Locket Moment JSON object into a normalized {@link MomentItem}. */
    static MomentItem parseMomentItem(JSONObject obj) {
        if (obj == null) {
            return null;
        }
        String uid = firstNonEmpty(
                obj.optString("canonical_uid", ""),
                obj.optString("uid", ""),
                obj.optString("id", ""),
                obj.optString("md5", "")
        );
        if (uid.isEmpty()) {
            return null;
        }
        String author = firstNonEmpty(
                obj.optString("user", ""),
                obj.optString("author_uid", ""),
                obj.optString("owner_uid", ""),
                obj.optString("sender", "")
        );
        String videoUrl = sanitizeHttpUrl(firstNonEmpty(
                obj.optString("video_url", ""),
                obj.optString("videoUrl", "")
        ));
        String thumbUrl = sanitizeHttpUrl(firstNonEmpty(
                obj.optString("thumbnail_url", ""),
                obj.optString("thumbnailUrl", ""),
                obj.optString("image_url", "")
        ));
        if (videoUrl.isEmpty() && thumbUrl.isEmpty()) {
            return null;
        }
        Object dateRaw = obj.has("date") ? obj.opt("date")
                : (obj.has("created_at") ? obj.opt("created_at") : obj.opt("createdAt"));
        long tsMs = parseMomentDateMs(dateRaw);
        String caption = extractCaptionText(obj);
        return new MomentItem(uid, author, videoUrl, thumbUrl, tsMs, caption);
    }

    /**
     * Converts Locket Moment {@code date} values (epoch seconds, epoch milliseconds,
     * {@code { _seconds, _nanoseconds }}, {@code { seconds, nanoseconds }}, or ISO string)
     * into epoch milliseconds.
     */
    static long parseMomentDateMs(Object rawDate) {
        if (rawDate == null || rawDate == JSONObject.NULL) {
            return 0L;
        }
        if (rawDate instanceof Number) {
            double num = ((Number) rawDate).doubleValue();
            if (Double.isNaN(num) || Double.isInfinite(num) || num <= 0.0d) {
                return 0L;
            }
            if (num < EPOCH_MS_THRESHOLD) {
                return Math.round(num * 1000.0d);
            }
            return (long) num;
        }
        if (rawDate instanceof JSONObject) {
            JSONObject tsObj = (JSONObject) rawDate;
            Object secObj = tsObj.has("_seconds") ? tsObj.opt("_seconds") : tsObj.opt("seconds");
            Object nanoObj = tsObj.has("_nanoseconds") ? tsObj.opt("_nanoseconds") : tsObj.opt("nanoseconds");
            if (secObj instanceof Number) {
                double sec = ((Number) secObj).doubleValue();
                if (sec <= 0.0d) {
                    return 0L;
                }
                long baseMs = sec >= EPOCH_MS_THRESHOLD ? (long) sec : Math.round(sec * 1000.0d);
                long extraMs = 0L;
                if (sec < EPOCH_MS_THRESHOLD && nanoObj instanceof Number) {
                    long nanos = ((Number) nanoObj).longValue();
                    if (nanos > 0L) {
                        extraMs = nanos / 1_000_000L;
                    }
                }
                return baseMs + extraMs;
            }
            if (secObj instanceof String) {
                return parseMomentDateMs(secObj);
            }
            return 0L;
        }
        if (rawDate instanceof String) {
            String s = ((String) rawDate).trim();
            if (s.isEmpty()) {
                return 0L;
            }
            try {
                double parsed = Double.parseDouble(s);
                return parseMomentDateMs(Double.valueOf(parsed));
            } catch (NumberFormatException ignored) {
                try {
                    return Instant.parse(s).toEpochMilli();
                } catch (RuntimeException ignoredIso) {
                    return 0L;
                }
            }
        }
        return 0L;
    }

    /** Filters and chronologically orders Moment descriptors according to {@link Scope}. */
    static List<MomentItem> filterMomentsByScope(
            Collection<MomentItem> source,
            String myUid,
            Scope scope,
            String specificFriendUid
    ) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        Scope effectiveScope = scope != null ? scope : Scope.ALL;
        String normMe = myUid != null ? myUid.trim() : "";
        String normTarget = specificFriendUid != null ? specificFriendUid.trim() : "";

        List<MomentItem> matched = new ArrayList<>(source.size());
        for (MomentItem item : source) {
            if (item == null || item.uid.isEmpty()) {
                continue;
            }
            switch (effectiveScope) {
                case MINE_ONLY:
                    if (!normMe.isEmpty() && normMe.equals(item.authorUid)) {
                        matched.add(item);
                    }
                    break;
                case FRIENDS_ONLY:
                    if (!item.authorUid.isEmpty() && (normMe.isEmpty() || !normMe.equals(item.authorUid))) {
                        matched.add(item);
                    }
                    break;
                case SPECIFIC_FRIEND:
                    if (!normTarget.isEmpty() && normTarget.equals(item.authorUid)) {
                        matched.add(item);
                    }
                    break;
                case ALL:
                default:
                    matched.add(item);
                    break;
            }
        }
        Collections.sort(matched, new Comparator<MomentItem>() {
            @Override
            public int compare(MomentItem a, MomentItem b) {
                int c = Long.compare(a.timestampMs, b.timestampMs);
                if (c != 0) {
                    return c;
                }
                return a.uid.compareTo(b.uid);
            }
        });
        return matched;
    }

    /** Returns a snapshot summary of currently indexed Moments without triggering a new JS emit. */
    public static void getCurrentIndexSummary(IndexListener listener) {
        if (listener == null) {
            return;
        }
        IndexSummary snap;
        synchronized (INDEX_LOCK) {
            snap = buildIndexSummaryLocked();
        }
        listener.onIndexReady(snap.totalMoments, snap.myCount, snap.friendsCount, snap.authorUids);
    }

    /** Counts how many currently indexed Moments match {@code scope}. */
    public static int countMatchingMoments(Scope scope, String specificFriendUid, boolean skipAlreadySaved, Context context) {
        if (context != null) {
            ensureLedgerLoaded(context.getFilesDir());
        }
        List<MomentItem> filtered;
        synchronized (INDEX_LOCK) {
            filtered = filterMomentsByScope(SNAPSHOT_MOMENTS.values(), currentAuthUid, scope, specificFriendUid);
        }
        if (!skipAlreadySaved) {
            return filtered.size();
        }
        int count = 0;
        synchronized (LEDGER_LOCK) {
            for (MomentItem item : filtered) {
                if (!SAVED_UIDS.contains(item.uid)) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Returns per-friend Moment counts across currently loaded non-self Moments. */
    public static Map<String, Integer> getFriendMomentCounts() {
        synchronized (INDEX_LOCK) {
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (MomentItem item : SNAPSHOT_MOMENTS.values()) {
                if (item.authorUid.isEmpty()) {
                    continue;
                }
                if (!currentAuthUid.isEmpty() && currentAuthUid.equals(item.authorUid)) {
                    continue;
                }
                Integer cur = counts.get(item.authorUid);
                counts.put(item.authorUid, Integer.valueOf(cur == null ? 1 : cur.intValue() + 1));
            }
            return counts;
        }
    }

    /** Starts a bounded 2-thread background download job into {@code DCIM/Locket}. */
    public static void startDownloadJob(
            final Context context,
            final Scope scope,
            final String specificFriendUid,
            final boolean skipAlreadySaved,
            final ProgressListener listener
    ) {
        if (context == null) {
            if (listener != null) {
                postToMainOrRun(() -> listener.onFinished(0, 0, 0, true));
            }
            return;
        }

        if (Build.VERSION.SDK_INT < 29) {
            int perm = context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            if (perm != PackageManager.PERMISSION_GRANTED) {
                LocketPatchesLogger.warn("BulkSave", "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
                if (context instanceof Activity) {
                    try {
                        LocketAppLock.onSystemPermissionPromptStarted();
                        ((Activity) context).requestPermissions(
                                new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                PERMISSION_REQUEST_WRITE_STORAGE
                        );
                    } catch (RuntimeException ignored) {
                        // Best-effort permission prompt.
                    }
                }
                if (listener != null) {
                    postToMainOrRun(() -> listener.onFinished(0, 0, 0, true));
                }
                return;
            }
        }

        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        ensureLedgerLoaded(appCtx.getFilesDir());

        final List<MomentItem> targets;
        synchronized (INDEX_LOCK) {
            targets = filterMomentsByScope(SNAPSHOT_MOMENTS.values(), currentAuthUid, scope, specificFriendUid);
        }

        synchronized (JOB_LOCK) {
            if (jobRunning) {
                LocketPatchesLogger.warn("BulkSave", "Download job already running; ignoring duplicate start");
                return;
            }
            if (targets.isEmpty()) {
                if (listener != null) {
                    postToMainOrRun(() -> listener.onFinished(0, 0, 0, false));
                }
                return;
            }
            jobRunning = true;
            jobCancelled = false;
            activeProgressListener = listener;
            ACTIVE_FUTURES.clear();
            ACTIVE_CONNECTIONS.clear();
            final AtomicInteger threadSeq = new AtomicInteger(1);
            activePool = Executors.newFixedThreadPool(WORKER_THREADS, r -> {
                Thread t = new Thread(r, "LocketBulkSave-" + threadSeq.getAndIncrement());
                t.setDaemon(true);
                return t;
            });
        }

        final ExecutorService poolRef = activePool;
        Thread coord = new Thread(() -> runJobCoordinator(appCtx, poolRef, targets, skipAlreadySaved),
                "LocketBulkSave-Coord");
        coord.setDaemon(true);
        synchronized (JOB_LOCK) {
            coordinatorThread = coord;
        }
        coord.start();
    }

    /** Attaches or detaches a UI {@link ProgressListener} to an in-flight download job. */
    static void setActiveProgressListener(ProgressListener listener) {
        synchronized (JOB_LOCK) {
            activeProgressListener = listener;
        }
    }

    /** Detaches {@code listener} only if it is still the active progress listener. */
    static void clearProgressListenerIfMatches(ProgressListener listener) {
        if (listener == null) {
            return;
        }
        synchronized (JOB_LOCK) {
            if (activeProgressListener == listener) {
                activeProgressListener = null;
            }
        }
    }

    /** Cancels any active batch download, disconnecting open HTTP streams and deleting partial files. */
    public static void cancelCurrentJob() {
        List<HttpURLConnection> connsToClose;
        List<Future<?>> futuresToCancel;
        ExecutorService pool;
        Thread coord;
        synchronized (JOB_LOCK) {
            jobCancelled = true;
            connsToClose = new ArrayList<>(ACTIVE_CONNECTIONS);
            ACTIVE_CONNECTIONS.clear();
            futuresToCancel = new ArrayList<>(ACTIVE_FUTURES);
            ACTIVE_FUTURES.clear();
            pool = activePool;
            coord = coordinatorThread;
        }
        for (Future<?> f : futuresToCancel) {
            f.cancel(true);
        }
        if (coord != null) {
            coord.interrupt();
        }
        if (pool != null) {
            pool.shutdownNow();
        }
        if (!connsToClose.isEmpty()) {
            Thread closer = new Thread(() -> {
                for (HttpURLConnection conn : connsToClose) {
                    try {
                        conn.disconnect();
                    } catch (RuntimeException ignored) {
                        // Best-effort socket abort.
                    }
                }
            }, "LocketBulkSave-Abort");
            closer.setDaemon(true);
            closer.start();
        }
    }

    public static boolean isJobRunning() {
        return jobRunning;
    }

    public static int getSavedCount(Context context) {
        if (context != null) {
            ensureLedgerLoaded(context.getFilesDir());
        }
        synchronized (LEDGER_LOCK) {
            return SAVED_UIDS.size();
        }
    }

    /** Clears the saved-moments dedup ledger on disk and in memory. */
    public static void clearSavedLedger(Context context) {
        if (context != null) {
            initLedgerDir(context.getFilesDir());
        }
        synchronized (LEDGER_LOCK) {
            LEDGER_COMPACT_GEN.incrementAndGet();
            SAVED_UIDS.clear();
            ledgerFileLineCount = 0;
            ledgerLoaded = true;
            if (ledgerFilesDir != null) {
                File f = new File(ledgerFilesDir, LEDGER_FILE_NAME);
                File tmp = new File(ledgerFilesDir, LEDGER_FILE_NAME + ".tmp");
                if (tmp.exists() && !tmp.delete()) {
                    LocketPatchesLogger.warn("BulkSave", "Failed deleting temporary ledger file");
                }
                if (f.exists() && !f.delete()) {
                    LocketPatchesLogger.warn("BulkSave", "Failed deleting saved moments ledger");
                }
            }
        }
    }

    // --- Package-private ledger & state hooks for deterministic JVM unit tests ---

    static void resetIndexForTesting() {
        synchronized (INDEX_LOCK) {
            STAGING_MOMENTS.clear();
            SNAPSHOT_MOMENTS.clear();
            currentAuthUid = "";
            indexDelivered = true;
            pendingIndexListener = null;
            lastVipAutoSyncUptimeMs = 0L;
        }
    }

    static List<MomentItem> getSnapshotMomentsForTesting() {
        synchronized (INDEX_LOCK) {
            return new ArrayList<>(SNAPSHOT_MOMENTS.values());
        }
    }

    static String getAuthUidForTesting() {
        synchronized (INDEX_LOCK) {
            return currentAuthUid;
        }
    }

    static void initLedgerDir(File filesDir) {
        synchronized (LEDGER_LOCK) {
            if (filesDir != null && !filesDir.equals(ledgerFilesDir)) {
                ledgerFilesDir = filesDir;
                ledgerLoaded = false;
                ledgerFileLineCount = 0;
                SAVED_UIDS.clear();
            }
            ensureLedgerLoadedLocked();
        }
    }

    static boolean isMomentSaved(File filesDir, String momentUid) {
        if (momentUid == null || momentUid.trim().isEmpty()) {
            return false;
        }
        initLedgerDir(filesDir);
        synchronized (LEDGER_LOCK) {
            return SAVED_UIDS.contains(momentUid.trim());
        }
    }

    static void recordSavedMoment(File filesDir, String momentUid) {
        if (momentUid == null || momentUid.trim().isEmpty()) {
            return;
        }
        initLedgerDir(filesDir);
        recordSavedMomentInternal(momentUid.trim());
    }

    static Set<String> getSavedUidsSnapshot(File filesDir) {
        initLedgerDir(filesDir);
        synchronized (LEDGER_LOCK) {
            return new LinkedHashSet<>(SAVED_UIDS);
        }
    }

    // --- Internal download & persistence mechanics ---

    private static void runJobCoordinator(
            final Context appCtx,
            final ExecutorService pool,
            final List<MomentItem> targets,
            final boolean skipAlreadySaved
    ) {
        final int total = targets.size();
        final AtomicInteger processed = new AtomicInteger(0);
        final AtomicInteger downloaded = new AtomicInteger(0);
        final AtomicInteger skipped = new AtomicInteger(0);
        final AtomicInteger failed = new AtomicInteger(0);

        LocketPatchesLogger.info("BulkSave", "Starting bulk download job (" + total + " candidate moments)");
        try {
            List<Future<?>> submitted = new ArrayList<>(total);
            for (final MomentItem item : targets) {
                if (jobCancelled) {
                    break;
                }
                Callable<Void> task = () -> {
                    if (jobCancelled || Thread.currentThread().isInterrupted()) {
                        return null;
                    }
                    if (skipAlreadySaved && isMomentSavedInternal(item.uid)) {
                        int s = skipped.incrementAndGet();
                        int p = processed.incrementAndGet();
                        emitProgress(p, total, downloaded.get(), s, failed.get());
                        return null;
                    }
                    boolean ok = downloadSingleMoment(appCtx, item, true);
                    if (jobCancelled) {
                        return null;
                    }
                    if (ok) {
                        recordSavedMomentInternal(item.uid);
                        int d = downloaded.incrementAndGet();
                        int p = processed.incrementAndGet();
                        emitProgress(p, total, d, skipped.get(), failed.get());
                    } else {
                        int f = failed.incrementAndGet();
                        int p = processed.incrementAndGet();
                        emitProgress(p, total, downloaded.get(), skipped.get(), f);
                    }
                    return null;
                };
                synchronized (JOB_LOCK) {
                    if (jobCancelled) {
                        break;
                    }
                    Future<?> f = pool.submit(task);
                    ACTIVE_FUTURES.add(f);
                    submitted.add(f);
                }
            }

            for (Future<?> f : submitted) {
                if (jobCancelled) {
                    break;
                }
                try {
                    f.get();
                } catch (Exception ignored) {
                    // Cancelled or handled inside worker Callable.
                }
            }
        } finally {
            pool.shutdownNow();
            final boolean wasCancelled = jobCancelled;
            final int d = downloaded.get();
            final int s = skipped.get();
            final int f = failed.get();
            final ProgressListener doneListener;
            synchronized (JOB_LOCK) {
                ACTIVE_FUTURES.clear();
                ACTIVE_CONNECTIONS.clear();
                activePool = null;
                coordinatorThread = null;
                jobRunning = false;
                doneListener = activeProgressListener;
                activeProgressListener = null;
            }
            LocketPatchesLogger.info("BulkSave", "Bulk download finished: downloaded=" + d
                    + ", skipped=" + s + ", failed=" + f + ", cancelled=" + wasCancelled);
            if (doneListener != null) {
                postToMainOrRun(() -> doneListener.onFinished(d, s, f, wasCancelled));
            }
        }
    }

    private static void emitProgress(
            final int processed,
            final int total,
            final int downloaded,
            final int skipped,
            final int failed
    ) {
        final ProgressListener listener = activeProgressListener;
        if (listener != null) {
            postToMainOrRun(() -> listener.onProgress(processed, total, downloaded, skipped, failed));
        }
    }

    private static boolean downloadSingleMoment(Context appCtx, MomentItem item, boolean respectBatchCancel) {
        String targetUrl = item.downloadUrl();
        if (targetUrl.isEmpty()) {
            return false;
        }
        HttpURLConnection conn = null;
        try {
            conn = openValidatedMediaConnection(targetUrl, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS, respectBatchCancel);
            if (conn == null || (respectBatchCancel && jobCancelled)) {
                return false;
            }
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) {
                LocketPatchesLogger.warn("BulkSave", "HTTP " + status + " for moment " + item.uid);
                return false;
            }
            String contentType = conn.getContentType();
            String finalUrl = conn.getURL() != null ? conn.getURL().toString() : targetUrl;
            String[] extAndMime = resolveExtensionAndMime(item.isVideo(), finalUrl, contentType);
            long tsMs = item.timestampMs > 0L ? item.timestampMs : System.currentTimeMillis();
            String fileName = buildMediaFileName(tsMs, item.uid, extAndMime[0]);

            try (InputStream in = conn.getInputStream()) {
                if (Build.VERSION.SDK_INT >= 29) {
                    return saveViaMediaStoreApi29(
                            appCtx, in, fileName, extAndMime[1], item.isVideo(), tsMs, respectBatchCancel);
                } else {
                    return saveViaLegacyDcimDir(
                            appCtx, in, fileName, extAndMime[1], tsMs, respectBatchCancel);
                }
            }
        } catch (IOException | RuntimeException ex) {
            if (!(respectBatchCancel && jobCancelled)) {
                LocketPatchesLogger.warn("BulkSave", "Download failed for " + item.uid + ": " + ex.getMessage());
            }
            return false;
        } finally {
            if (respectBatchCancel) {
                unregisterAndDisconnect(conn);
            } else if (conn != null) {
                try {
                    conn.disconnect();
                } catch (RuntimeException ignored) {
                    // Ignore disconnect errors.
                }
            }
        }
    }

    /**
     * Opens a validated {@code https://} media connection enforcing the strict Locket / Firebase /
     * Google CDN host allowlist and public IP verification across every redirect hop.
     */
    public static HttpURLConnection openValidatedMediaConnection(
            String urlStr,
            int connectTimeoutMs,
            int readTimeoutMs
    ) throws IOException {
        return openValidatedMediaConnection(urlStr, connectTimeoutMs, readTimeoutMs, false);
    }

    static HttpURLConnection openValidatedMediaConnection(
            String initialUrl,
            int connectTimeoutMs,
            int readTimeoutMs,
            boolean trackForBulkJob
    ) throws IOException {
        String currentUrl = initialUrl;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if ((trackForBulkJob && jobCancelled) || Thread.currentThread().isInterrupted()) {
                return null;
            }
            if (!LocketVipStore.isAllowedMediaUrl(currentUrl)) {
                throw new IOException("Disallowed media URL: " + currentUrl);
            }
            URL url = new URL(currentUrl.trim());
            validatePublicHostAddresses(url.getHost());

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", USER_AGENT);
            if (trackForBulkJob) {
                registerConnection(conn);
            }
            boolean keepOpen = false;
            try {
                if (trackForBulkJob && jobCancelled) {
                    return null;
                }
                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307
                        || code == 308) {
                    if (hop >= MAX_REDIRECTS) {
                        throw new IOException("Too many HTTP redirects");
                    }
                    String loc = conn.getHeaderField("Location");
                    if (loc == null || loc.trim().isEmpty()) {
                        throw new IOException("Redirect missing Location header");
                    }
                    URL next = new URL(url, loc.trim());
                    currentUrl = next.toString();
                    continue;
                }
                keepOpen = true;
                return conn;
            } finally {
                if (!keepOpen) {
                    if (trackForBulkJob) {
                        unregisterAndDisconnect(conn);
                    } else {
                        try {
                            conn.disconnect();
                        } catch (RuntimeException ignored) {
                        }
                    }
                }
            }
        }
        throw new IOException("Too many HTTP redirects");
    }

    private static void validatePublicHostAddresses(String host) throws IOException {
        if (host == null || host.isEmpty()) {
            throw new IOException("Missing media URL host");
        }
        InetAddress[] addrs = InetAddress.getAllByName(host);
        if (addrs == null || addrs.length == 0) {
            throw new IOException("Unresolvable host: " + host);
        }
        for (InetAddress addr : addrs) {
            if (isDisallowedAddress(addr)) {
                throw new IOException("Blocked non-public address for host: " + host);
            }
        }
    }

    static boolean isDisallowedAddress(InetAddress addr) {
        if (addr == null) {
            return true;
        }
        if (addr.isLoopbackAddress()
                || addr.isSiteLocalAddress()
                || addr.isLinkLocalAddress()
                || addr.isAnyLocalAddress()
                || addr.isMulticastAddress()) {
            return true;
        }
        byte[] raw = addr.getAddress();
        if (raw != null && raw.length == 4) {
            int b0 = raw[0] & 0xFF;
            int b1 = raw[1] & 0xFF;
            if (b0 == 0 || (b0 == 100 && (b1 & 0xC0) == 64)) {
                return true;
            }
        } else if (raw != null && raw.length == 16) {
            if ((raw[0] & 0xFE) == 0xFC) {
                return true;
            }
        }
        return false;
    }

    private static boolean saveViaMediaStoreApi29(
            Context context,
            InputStream in,
            String fileName,
            String mimeType,
            boolean isVideo,
            long timestampMs,
            boolean respectBatchCancel
    ) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = isVideo
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        long epochSec = Math.max(1L, timestampMs / 1000L);

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MEDIASTORE_COL_RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/" + DCIM_SUBFOLDER);
        values.put(MEDIASTORE_COL_IS_PENDING, Integer.valueOf(1));
        values.put(MEDIASTORE_COL_DATE_TAKEN, Long.valueOf(timestampMs));
        values.put(MediaStore.MediaColumns.DATE_ADDED, Long.valueOf(epochSec));
        values.put(MediaStore.MediaColumns.DATE_MODIFIED, Long.valueOf(epochSec));

        Uri itemUri = resolver.insert(collection, values);
        if (itemUri == null) {
            return false;
        }
        boolean committed = false;
        try {
            try (OutputStream out = resolver.openOutputStream(itemUri)) {
                if (out == null) {
                    return false;
                }
                if (!copyStreamBounded(in, out, respectBatchCancel)) {
                    return false;
                }
                out.flush();
            }
            ContentValues finalizeValues = new ContentValues();
            finalizeValues.put(MEDIASTORE_COL_IS_PENDING, Integer.valueOf(0));
            finalizeValues.put(MEDIASTORE_COL_DATE_TAKEN, Long.valueOf(timestampMs));
            finalizeValues.put(MediaStore.MediaColumns.DATE_MODIFIED, Long.valueOf(epochSec));
            resolver.update(itemUri, finalizeValues, null, null);
            committed = true;
            return true;
        } finally {
            if (!committed) {
                try {
                    resolver.delete(itemUri, null, null);
                } catch (RuntimeException ignored) {
                    // Best-effort pending MediaStore cleanup on cancel or I/O error.
                }
            }
        }
    }

    private static final Object LEGACY_FILE_LOCK = new Object();
    private static final AtomicInteger PART_FILE_SEQ = new AtomicInteger(0);
    private static final AtomicInteger LEDGER_COMPACT_GEN = new AtomicInteger(0);
    private static final ExecutorService LEDGER_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketBulkSave-LedgerIO");
        t.setDaemon(true);
        return t;
    });

    @SuppressWarnings("deprecation")
    private static boolean saveViaLegacyDcimDir(
            Context context,
            InputStream in,
            String fileName,
            String mimeType,
            long timestampMs,
            boolean respectBatchCancel
    ) throws IOException {
        File dcimRoot = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File targetDir = new File(dcimRoot, DCIM_SUBFOLDER);
        if (!targetDir.exists() && !targetDir.mkdirs() && !targetDir.isDirectory()) {
            return false;
        }
        File partFile = new File(
                targetDir,
                fileName + ".part." + Thread.currentThread().getId() + "." + PART_FILE_SEQ.incrementAndGet()
        );
        boolean committed = false;
        boolean copied = false;
        try (FileOutputStream fos = new FileOutputStream(partFile, false)) {
            if (!copyStreamBounded(in, fos, respectBatchCancel)) {
                return false;
            }
            fos.flush();
            fos.getFD().sync();
            copied = true;
        } finally {
            if ((!copied || (respectBatchCancel && jobCancelled)) && partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        }
        if (respectBatchCancel && jobCancelled) {
            if (partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
            return false;
        }
        File finalFile;
        try {
            synchronized (LEGACY_FILE_LOCK) {
                finalFile = resolveUniqueLegacyFile(targetDir, fileName);
                if (!partFile.renameTo(finalFile)) {
                    if (finalFile.exists() && !finalFile.delete()) {
                        return false;
                    }
                    if (!partFile.renameTo(finalFile)) {
                        return false;
                    }
                }
            }
            committed = true;
            //noinspection ResultOfMethodCallIgnored
            finalFile.setLastModified(timestampMs);
            MediaScannerConnection.scanFile(
                    context,
                    new String[]{finalFile.getAbsolutePath()},
                    new String[]{mimeType},
                    null
            );
            return true;
        } finally {
            if (!committed && partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        }
    }

    /**
     * Atomically saves {@code bytes} into {@code Pictures/<subDir>/<fileName>} on Android API 26–28
     * after verifying {@link Manifest.permission#WRITE_EXTERNAL_STORAGE}, syncing via a {@code .part}
     * temp file, renaming atomically, and indexing through {@link MediaScannerConnection}.
     *
     * @return user-facing gallery path (e.g. {@code "Pictures/Locket/<fileName>"}).
     * @throws IOException if storage permission is missing or disk I/O fails.
     */
    @SuppressWarnings("deprecation")
    public static String saveBytesToPublicGalleryLegacy(
            Context context,
            byte[] bytes,
            String fileName,
            String mimeType,
            String subDir
    ) throws IOException {
        if (context == null) {
            throw new IOException("Missing context");
        }
        if (bytes == null || bytes.length == 0) {
            throw new IOException("Empty media payload");
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IOException("Missing file name");
        }
        if (Build.VERSION.SDK_INT < 29) {
            if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                throw new IOException("Storage permission (WRITE_EXTERNAL_STORAGE) not granted");
            }
        }
        String safeSubDir = (subDir == null || subDir.trim().isEmpty()) ? DCIM_SUBFOLDER : subDir.trim();
        String safeFileName = fileName.trim();
        if (!isSafePathSegment(safeSubDir) || !isSafePathSegment(safeFileName)) {
            throw new IOException("Invalid gallery path segment");
        }
        File rootDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        File targetDir = new File(rootDir, safeSubDir);
        if (!targetDir.exists() && !targetDir.mkdirs() && !targetDir.isDirectory()) {
            throw new IOException("Could not create gallery directory");
        }
        File partFile = new File(
                targetDir,
                safeFileName + ".part." + Thread.currentThread().getId() + "." + PART_FILE_SEQ.incrementAndGet()
        );
        boolean committed = false;
        try {
            try (FileOutputStream fos = new FileOutputStream(partFile, false)) {
                fos.write(bytes);
                fos.flush();
                fos.getFD().sync();
            }
            File finalFile;
            synchronized (LEGACY_FILE_LOCK) {
                finalFile = resolveUniqueLegacyFile(targetDir, safeFileName);
                if (!partFile.renameTo(finalFile)) {
                    if (finalFile.exists() && !finalFile.delete()) {
                        throw new IOException("Could not replace existing gallery file");
                    }
                    if (!partFile.renameTo(finalFile)) {
                        throw new IOException("Could not finalize gallery file");
                    }
                }
            }
            committed = true;
            Context scanCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            MediaScannerConnection.scanFile(
                    scanCtx,
                    new String[]{finalFile.getAbsolutePath()},
                    new String[]{mimeType != null ? mimeType : "image/jpeg"},
                    null
            );
            return Environment.DIRECTORY_PICTURES + "/" + safeSubDir + "/" + finalFile.getName();
        } finally {
            if (!committed && partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        }
    }

    private static boolean isSafePathSegment(String segment) {
        return segment != null
                && !segment.isEmpty()
                && !segment.contains("/")
                && !segment.contains("\\")
                && !segment.contains("..")
                && !segment.equals(".");
    }

    private static File resolveUniqueLegacyFile(File dir, String desiredName) {
        File candidate = new File(dir, desiredName);
        if (!candidate.exists()) {
            return candidate;
        }
        int dot = desiredName.lastIndexOf('.');
        String stem = dot > 0 ? desiredName.substring(0, dot) : desiredName;
        String ext = dot > 0 ? desiredName.substring(dot) : "";
        for (int n = 1; n <= 999; n++) {
            File alt = new File(dir, stem + "_" + n + ext);
            if (!alt.exists()) {
                return alt;
            }
        }
        return candidate;
    }

    private static boolean copyStreamBounded(
            InputStream in,
            OutputStream out,
            boolean respectBatchCancel
    ) throws IOException {
        byte[] buf = new byte[IO_BUFFER_BYTES];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) >= 0) {
            if ((respectBatchCancel && jobCancelled) || Thread.currentThread().isInterrupted()) {
                return false;
            }
            total += n;
            if (total > MAX_MEDIA_BYTES) {
                throw new IOException("Media stream exceeded safety ceiling");
            }
            out.write(buf, 0, n);
        }
        return total > 0L && !(respectBatchCancel && jobCancelled);
    }

    static String[] resolveExtensionAndMime(boolean isVideo, String url, String contentType) {
        if (isVideo) {
            return new String[]{".mp4", "video/mp4"};
        }
        String ct = contentType != null ? contentType.toLowerCase(Locale.US) : "";
        String pathLower = stripQueryAndFragment(url).toLowerCase(Locale.US);
        if (ct.contains("image/webp") || pathLower.endsWith(".webp")) {
            return new String[]{".webp", "image/webp"};
        }
        if (ct.contains("image/png") || pathLower.endsWith(".png")) {
            return new String[]{".png", "image/png"};
        }
        return new String[]{".jpg", "image/jpeg"};
    }

    private static String stripQueryAndFragment(String url) {
        if (url == null) {
            return "";
        }
        int q = url.indexOf('?');
        int h = url.indexOf('#');
        int cut = url.length();
        if (q >= 0 && q < cut) {
            cut = q;
        }
        if (h >= 0 && h < cut) {
            cut = h;
        }
        return url.substring(0, cut);
    }

    private static String buildMediaFileName(long timestampMs, String uid, String ext) {
        String tsPart = FILE_TS_FMT.format(Instant.ofEpochMilli(timestampMs));
        StringBuilder safeUid = new StringBuilder(16);
        for (int i = 0; i < uid.length() && safeUid.length() < 16; i++) {
            char c = uid.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                safeUid.append(c);
            }
        }
        if (safeUid.length() == 0) {
            safeUid.append("moment");
        }
        return "locket_" + tsPart + "_" + safeUid + ext;
    }

    private static void registerConnection(HttpURLConnection conn) {
        synchronized (JOB_LOCK) {
            ACTIVE_CONNECTIONS.add(conn);
        }
    }

    private static void unregisterAndDisconnect(HttpURLConnection conn) {
        if (conn == null) {
            return;
        }
        synchronized (JOB_LOCK) {
            ACTIVE_CONNECTIONS.remove(conn);
        }
        try {
            conn.disconnect();
        } catch (RuntimeException ignored) {
            // Ignore disconnect errors.
        }
    }

    private static int ledgerFileLineCount;

    private static void ensureLedgerLoaded(File filesDir) {
        synchronized (LEDGER_LOCK) {
            if (filesDir != null && ledgerFilesDir == null) {
                ledgerFilesDir = filesDir;
            }
            ensureLedgerLoadedLocked();
        }
    }

    private static void ensureLedgerLoadedLocked() {
        if (ledgerLoaded) {
            return;
        }
        ledgerLoaded = true;
        SAVED_UIDS.clear();
        ledgerFileLineCount = 0;
        if (ledgerFilesDir == null) {
            return;
        }
        File file = new File(ledgerFilesDir, LEDGER_FILE_NAME);
        if (!file.isFile()) {
            return;
        }
        int lineCount = 0;
        try (FileInputStream fis = new FileInputStream(file);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                lineCount++;
                if (SAVED_UIDS.contains(trimmed)) {
                    SAVED_UIDS.remove(trimmed);
                } else if (SAVED_UIDS.size() >= MAX_INDEXED_MOMENTS) {
                    Iterator<String> it = SAVED_UIDS.iterator();
                    if (it.hasNext()) {
                        it.next();
                        it.remove();
                    }
                }
                SAVED_UIDS.add(trimmed);
            }
        } catch (IOException ex) {
            LocketPatchesLogger.warn("BulkSave", "Failed reading saved-moments ledger: " + ex.getMessage());
        }
        ledgerFileLineCount = lineCount;
        if (lineCount > MAX_INDEXED_MOMENTS) {
            scheduleLedgerCompactionLocked();
        }
    }

    private static void scheduleLedgerCompactionLocked() {
        final File dir = ledgerFilesDir;
        if (dir == null) {
            return;
        }
        final int gen = LEDGER_COMPACT_GEN.incrementAndGet();
        final List<String> snapshot = new ArrayList<>(SAVED_UIDS);
        LEDGER_IO_EXECUTOR.execute(() -> {
            synchronized (LEDGER_LOCK) {
                if (gen != LEDGER_COMPACT_GEN.get() || !dir.equals(ledgerFilesDir)) {
                    return;
                }
                compactLedgerWithSnapshotLocked(dir, snapshot);
            }
        });
    }

    private static boolean isMomentSavedInternal(String uid) {
        synchronized (LEDGER_LOCK) {
            ensureLedgerLoadedLocked();
            return SAVED_UIDS.contains(uid);
        }
    }

    private static void recordSavedMomentInternal(String uid) {
        if (uid == null || uid.isEmpty()) {
            return;
        }
        synchronized (LEDGER_LOCK) {
            ensureLedgerLoadedLocked();
            if (!SAVED_UIDS.add(uid)) {
                return;
            }
            boolean evicted = false;
            while (SAVED_UIDS.size() > MAX_INDEXED_MOMENTS) {
                Iterator<String> it = SAVED_UIDS.iterator();
                if (!it.hasNext()) {
                    break;
                }
                it.next();
                it.remove();
                evicted = true;
            }
            if (ledgerFilesDir == null) {
                return;
            }
            if (!ledgerFilesDir.exists() && !ledgerFilesDir.mkdirs() && !ledgerFilesDir.isDirectory()) {
                return;
            }
            if (evicted || ledgerFileLineCount >= MAX_INDEXED_MOMENTS) {
                compactLedgerLocked();
                return;
            }
            File file = new File(ledgerFilesDir, LEDGER_FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file, true)) {
                fos.write((uid + "\n").getBytes(StandardCharsets.UTF_8));
                fos.flush();
                ledgerFileLineCount++;
            } catch (IOException ex) {
                LocketPatchesLogger.warn("BulkSave", "Failed appending saved moment UID: " + ex.getMessage());
            }
        }
    }

    private static void compactLedgerLocked() {
        if (ledgerFilesDir == null) {
            return;
        }
        compactLedgerWithSnapshotLocked(ledgerFilesDir, new ArrayList<>(SAVED_UIDS));
    }

    private static void compactLedgerWithSnapshotLocked(File dir, List<String> ids) {
        if (dir == null) {
            return;
        }
        if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) {
            return;
        }
        File target = new File(dir, LEDGER_FILE_NAME);
        File tmp = new File(dir, LEDGER_FILE_NAME + ".tmp");
        StringBuilder sb = new StringBuilder(ids.size() * 24);
        for (String id : ids) {
            sb.append(id).append('\n');
        }
        byte[] data = sb.toString().getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream fos = new FileOutputStream(tmp, false)) {
            fos.write(data);
            fos.flush();
            fos.getFD().sync();
        } catch (IOException ex) {
            LocketPatchesLogger.warn("BulkSave", "Failed compacting saved-moments ledger: " + ex.getMessage());
            return;
        }
        if (!tmp.renameTo(target)) {
            if (target.exists() && target.delete() && tmp.renameTo(target)) {
                ledgerFileLineCount = ids.size();
                return;
            }
            try (FileOutputStream fos = new FileOutputStream(target, false)) {
                fos.write(data);
                fos.flush();
                fos.getFD().sync();
                ledgerFileLineCount = ids.size();
            } catch (IOException ex) {
                LocketPatchesLogger.warn("BulkSave", "Failed replacing compacted ledger: " + ex.getMessage());
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        } else {
            ledgerFileLineCount = ids.size();
        }
    }

    private static final class IndexSummary {
        final int totalMoments;
        final int myCount;
        final int friendsCount;
        final List<String> authorUids;

        IndexSummary(int totalMoments, int myCount, int friendsCount, List<String> authorUids) {
            this.totalMoments = totalMoments;
            this.myCount = myCount;
            this.friendsCount = friendsCount;
            this.authorUids = authorUids;
        }
    }

    private static IndexSummary buildIndexSummaryLocked() {
        int total = SNAPSHOT_MOMENTS.size();
        int mine = 0;
        int friends = 0;
        Set<String> friendAuthors = new LinkedHashSet<>();
        for (MomentItem item : SNAPSHOT_MOMENTS.values()) {
            if (!currentAuthUid.isEmpty() && currentAuthUid.equals(item.authorUid)) {
                mine++;
            } else {
                friends++;
                if (!item.authorUid.isEmpty()) {
                    friendAuthors.add(item.authorUid);
                }
            }
        }
        return new IndexSummary(
                total,
                mine,
                friends,
                Collections.unmodifiableList(new ArrayList<>(friendAuthors))
        );
    }

    private static String extractCaptionText(JSONObject obj) {
        Object cap = obj.opt("caption");
        if (cap instanceof String) {
            return ((String) cap).trim();
        }
        if (cap instanceof JSONObject) {
            JSONObject capObj = (JSONObject) cap;
            return firstNonEmpty(
                    capObj.optString("text", ""),
                    capObj.optString("title", "")
            );
        }
        return "";
    }

    private static String sanitizeHttpUrl(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            return trimmed;
        }
        return "";
    }

    private static String firstNonEmpty(String... candidates) {
        if (candidates == null) {
            return "";
        }
        for (String c : candidates) {
            if (c != null) {
                String t = c.trim();
                if (!t.isEmpty() && !"null".equalsIgnoreCase(t)) {
                    return t;
                }
            }
        }
        return "";
    }

    private static long safeUptimeMillis() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    private static Handler resolveMainHandler() {
        Handler cached = cachedMainHandler;
        if (cached != null) {
            return cached;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                Handler h = new Handler(main);
                cachedMainHandler = h;
                return h;
            }
        } catch (RuntimeException ignored) {
            // Pure JVM unit test environment without Android Looper.
        }
        return null;
    }

    private static void postToMainOrRun(Runnable action) {
        Handler main = resolveMainHandler();
        if (main != null) {
            main.post(action);
        } else {
            action.run();
        }
    }

    /**
     * Searches the currently loaded History {@link #SNAPSHOT_MOMENTS} offline by diacritic-folded
     * caption text, friend display name, author UID, or {@code yyyy-MM-dd} date, filtered by
     * {@link MediaFilter} and sorted newest-first up to {@code maxResults}.
     */
    public static List<MomentItem> searchMoments(
            Context context,
            String query,
            MediaFilter mediaFilter,
            int maxResults
    ) {
        List<MomentItem> snapshot;
        synchronized (INDEX_LOCK) {
            snapshot = new ArrayList<>(SNAPSHOT_MOMENTS.values());
        }
        return filterMomentsForSearch(context, snapshot, query, mediaFilter, maxResults);
    }

    /** Pure testable offline search helper over an arbitrary list of {@link MomentItem}s. */
    static List<MomentItem> filterMomentsForSearch(
            Context context,
            List<MomentItem> source,
            String query,
            MediaFilter mediaFilter,
            int maxResults
    ) {
        if (source == null || source.isEmpty() || maxResults <= 0) {
            return Collections.emptyList();
        }
        MediaFilter filter = mediaFilter != null ? mediaFilter : MediaFilter.ALL;
        String needle = normalizeForOfflineSearch(query);
        List<MomentItem> matches = new ArrayList<>();
        for (MomentItem item : source) {
            if (item == null) {
                continue;
            }
            if (filter == MediaFilter.PHOTO_ONLY && item.isVideo()) {
                continue;
            }
            if (filter == MediaFilter.VIDEO_ONLY && !item.isVideo()) {
                continue;
            }
            if (!needle.isEmpty()) {
                String captionNorm = normalizeForOfflineSearch(item.caption);
                String friendName = context != null && !item.authorUid.isEmpty()
                        ? LocketFriendMuteStore.resolveDisplayName(context, item.authorUid)
                        : "";
                String friendNorm = normalizeForOfflineSearch(friendName);
                String uidNorm = item.authorUid.toLowerCase(Locale.US);
                String dateNorm = item.timestampMs > 0L
                        ? formatMomentDate(item.timestampMs).toLowerCase(Locale.US)
                        : "";
                if (!captionNorm.contains(needle)
                        && !friendNorm.contains(needle)
                        && !uidNorm.contains(needle)
                        && !dateNorm.contains(needle)) {
                    continue;
                }
            }
            matches.add(item);
        }
        Collections.sort(matches, new Comparator<MomentItem>() {
            @Override
            public int compare(MomentItem a, MomentItem b) {
                return Long.compare(b.timestampMs, a.timestampMs);
            }
        });
        if (matches.size() > maxResults) {
            return new ArrayList<>(matches.subList(0, maxResults));
        }
        return matches;
    }

    /** Formats a moment epoch timestamp in local {@code yyyy-MM-dd HH:mm} form. */
    public static String formatMomentDate(long timestampMs) {
        if (timestampMs <= 0L) {
            return "";
        }
        try {
            return SEARCH_DATE_FMT.format(Instant.ofEpochMilli(timestampMs));
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Downloads a single searched moment to {@code DCIM/Locket} asynchronously and records it in the ledger. */
    public static void saveSingleMomentAsync(
            final Context context,
            final MomentItem item,
            final SingleSaveCallback callback
    ) {
        if (context == null || item == null || item.downloadUrl().isEmpty()) {
            if (callback != null) {
                postToMainOrRun(() -> callback.onDone(false));
            }
            return;
        }
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (Build.VERSION.SDK_INT < 29
                && appCtx.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            LocketPatchesLogger.warn("BulkSave", "Single moment save blocked: WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
            if (callback != null) {
                postToMainOrRun(() -> callback.onDone(false));
            }
            return;
        }
        SINGLE_SAVE_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                try {
                    ok = downloadSingleMoment(appCtx, item, false);
                    if (ok && !item.uid.isEmpty()) {
                        recordSavedMoment(appCtx.getFilesDir(), item.uid);
                    }
                } catch (Throwable t) {
                    LocketPatchesLogger.warn("BulkSave", "Single moment save failed: " + t.getMessage());
                }
                final boolean saved = ok;
                if (callback != null) {
                    postToMainOrRun(() -> callback.onDone(saved));
                }
            }
        });
    }

    static String normalizeForOfflineSearch(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String decomposed = Normalizer.normalize(trimmed, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                continue;
            }
            if (c == '\u0111' || c == '\u0110') {
                sb.append('d');
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }
}
