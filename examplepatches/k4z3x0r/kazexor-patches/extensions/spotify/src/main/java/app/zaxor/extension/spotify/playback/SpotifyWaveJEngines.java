// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyWaveJEngines.java
// Java / Android API 26+ / Skip Song Parts, Queue Time Calculator, Play Next Queue & Focus Pomodoro (spicetify GPL-3.0 parity)

package app.zaxor.extension.spotify.playback;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifyPatchFeature;
import app.zaxor.extension.spotify.SpotifySettings;
import app.zaxor.extension.spotify.ui.SpotifyAppLock;

/**
 * Unified Wave J non-DRM Esperanto playback engines for Spotify X0R:
 * 1. Skip Song Parts (per-track custom [start, end] skip ranges, never touches ads).
 * 2. Queue Time Calculator (reads ContextPlayer.GetState up to spotify:delimiter).
 * 3. Play Next Queue Insertion (native ContextPlayer.PlayAsNextInQueue honoring server restrictions).
 * 4. Focus Pomodoro Listening Timer (offline 25/5, 50/10, 15/3 focus/break cycles with auto-pause).
 */
@SuppressWarnings("unused")
public final class SpotifyWaveJEngines {

    private static final String PREFS_SKIP_PARTS = "zaxor_spotify_skip_parts";
    private static final String KEY_SKIP_JSON = "parts_v1";
    private static final int MAX_SKIP_TRACKS = 500;
    private static final int MAX_SKIP_JSON_CHARS = 128 * 1024;
    private static final long MIN_SKIP_RANGE_MS = 1000L;
    private static final long SKIP_SLACK_MS = 500L;
    private static final long SEEK_THROTTLE_MS = 1200L;
    private static final String QUEUE_DELIMITER = "spotify:delimiter";
    private static final int MAX_QUEUE_SCAN = 200;
    private static final int MAX_RECENT_TRACKS = 16;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();

    // ---- 1. Skip Song Parts state ----
    public static final class SkipRange {
        public final long startMs;
        public final long endMs;

        public SkipRange(long startMs, long endMs) {
            this.startMs = Math.max(0L, startMs);
            this.endMs = Math.max(this.startMs, endMs);
        }
    }

    public static final class RecentTrack {
        public final String uri;
        public final String title;
        public final String artist;

        public RecentTrack(String uri, String title, String artist) {
            this.uri = uri;
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
        }
    }

    public static final class QueueTimeSummary {
        public final long remainingMs;
        public final int trackCount;
        public final int unknownCount;
        public final boolean reachedDelimiter;

        public QueueTimeSummary(long remainingMs, int trackCount, int unknownCount, boolean reachedDelimiter) {
            this.remainingMs = Math.max(0L, remainingMs);
            this.trackCount = Math.max(0, trackCount);
            this.unknownCount = Math.max(0, unknownCount);
            this.reachedDelimiter = reachedDelimiter;
        }
    }

    public enum PomodoroPhase {
        IDLE,
        FOCUS,
        BREAK
    }

    private static final LinkedHashMap<String, List<SkipRange>> SKIP_PARTS = new LinkedHashMap<>(32, 0.75f, true);
    private static final ArrayDeque<RecentTrack> RECENT_TRACKS = new ArrayDeque<>(MAX_RECENT_TRACKS);
    private static volatile boolean skipPartsLoaded;
    private static volatile String pendingSkipUri;
    private static volatile long pendingSkipStartMs = -1L;
    private static volatile long lastSkipSeekMonoMs;

    // ---- 4. Focus Pomodoro state ----
    private static PomodoroPhase pomodoroPhase = PomodoroPhase.IDLE;
    private static long pomodoroEndsAtMs;
    private static int pomodoroWorkMin = 25;
    private static int pomodoroBreakMin = 5;
    private static int pomodoroCompleted;
    private static Runnable pomodoroTick;

    private SpotifyWaveJEngines() {
    }

    // ---- Core Esperanto state listener ----

    static void onPlayerState(SpotifyEsperanto.PlayerState state) {
        if (state == null || state.advertisement || !SpotifyTrackBookmarks.isValidSpotifyUri(state.trackUri)) {
            return;
        }
        recordRecentTrack(state.trackUri, state.trackTitle, state.artistName);
        evaluateSkipPartsOnState(state);
    }

    private static void recordRecentTrack(String uri, String title, String artist) {
        if (uri == null || (!uri.startsWith("spotify:track:") && !uri.startsWith("spotify:local:"))) return;
        synchronized (LOCK) {
            for (RecentTrack rt : RECENT_TRACKS) {
                if (uri.equals(rt.uri)) return;
            }
            if (RECENT_TRACKS.size() >= MAX_RECENT_TRACKS) {
                RECENT_TRACKS.removeLast();
            }
            RECENT_TRACKS.addFirst(new RecentTrack(uri, title, artist));
        }
    }

    public static List<RecentTrack> listRecentTracks() {
        synchronized (LOCK) {
            return new ArrayList<>(RECENT_TRACKS);
        }
    }

    // ---- 1. Skip Song Parts Engine ----

    private static void ensureSkipPartsLoaded(Context context) {
        if (skipPartsLoaded || context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        synchronized (LOCK) {
            if (skipPartsLoaded) return;
            skipPartsLoaded = true;
            try {
                SharedPreferences prefs = app.getSharedPreferences(PREFS_SKIP_PARTS, Context.MODE_PRIVATE);
                String raw = prefs.getString(KEY_SKIP_JSON, "{}");
                if (raw == null || raw.isEmpty() || raw.length() > MAX_SKIP_JSON_CHARS) return;
                JSONObject root = new JSONObject(raw);
                java.util.Iterator<String> keys = root.keys();
                int count = 0;
                while (keys.hasNext() && count < MAX_SKIP_TRACKS) {
                    String uri = keys.next();
                    if (!SpotifyTrackBookmarks.isValidSpotifyUri(uri)) continue;
                    JSONArray arr = root.optJSONArray(uri);
                    if (arr == null || arr.length() == 0) continue;
                    List<SkipRange> list = new ArrayList<>();
                    for (int i = 0; i < arr.length() && i < 16; i++) {
                        JSONArray pair = arr.optJSONArray(i);
                        if (pair == null || pair.length() < 2) continue;
                        long s = pair.optLong(0, -1L);
                        long e = pair.optLong(1, -1L);
                        if (s >= 0L && e - s >= MIN_SKIP_RANGE_MS) {
                            list.add(new SkipRange(s, e));
                        }
                    }
                    if (!list.isEmpty()) {
                        SKIP_PARTS.put(uri, list);
                        count++;
                    }
                }
            } catch (Throwable e) {
                SpotifyLogger.warn("Failed loading skip parts", e);
            }
        }
    }

    private static void persistSkipPartsLocked(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        try {
            JSONObject root = new JSONObject();
            for (Map.Entry<String, List<SkipRange>> entry : SKIP_PARTS.entrySet()) {
                JSONArray arr = new JSONArray();
                for (SkipRange r : entry.getValue()) {
                    arr.put(new JSONArray().put(r.startMs).put(r.endMs));
                }
                root.put(entry.getKey(), arr);
            }
            app.getSharedPreferences(PREFS_SKIP_PARTS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SKIP_JSON, root.toString())
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean addSkipRange(Context context, String uri, long startMs, long endMs) {
        if (!SpotifyTrackBookmarks.isValidSpotifyUri(uri)) return false;
        long lo = Math.min(startMs, endMs);
        long hi = Math.max(startMs, endMs);
        if (lo < 0L || (hi - lo) < MIN_SKIP_RANGE_MS) return false;
        ensureSkipPartsLoaded(context);
        synchronized (LOCK) {
            List<SkipRange> existing = SKIP_PARTS.get(uri);
            if (existing == null) {
                if (SKIP_PARTS.size() >= MAX_SKIP_TRACKS) {
                    String oldest = SKIP_PARTS.keySet().iterator().next();
                    SKIP_PARTS.remove(oldest);
                }
                existing = new ArrayList<>();
                SKIP_PARTS.put(uri, existing);
            }
            if (existing.size() >= 16) return false;
            existing.add(new SkipRange(lo, hi));
            persistSkipPartsLocked(context);
            return true;
        }
    }

    public static void clearSkipRangesForTrack(Context context, String uri) {
        if (uri == null) return;
        ensureSkipPartsLoaded(context);
        synchronized (LOCK) {
            if (SKIP_PARTS.remove(uri) != null) {
                persistSkipPartsLocked(context);
            }
        }
    }

    public static List<SkipRange> getSkipRanges(Context context, String uri) {
        if (uri == null) return Collections.emptyList();
        ensureSkipPartsLoaded(context);
        synchronized (LOCK) {
            List<SkipRange> list = SKIP_PARTS.get(uri);
            return list == null ? Collections.emptyList() : new ArrayList<>(list);
        }
    }

    /** Returns target endMs if posMs sits inside any configured skip range (with 500ms slack), else -1. */
    public static long findSkipTargetMs(Context context, String uri, long posMs, long durationMs) {
        if (uri == null || posMs < 0L) return -1L;
        List<SkipRange> ranges = getSkipRanges(context, uri);
        for (SkipRange r : ranges) {
            long end = durationMs > 0L ? Math.min(r.endMs, durationMs) : r.endMs;
            if (posMs >= r.startMs && posMs < (end - SKIP_SLACK_MS)) {
                return end;
            }
        }
        return -1L;
    }

    private static void evaluateSkipPartsOnState(SpotifyEsperanto.PlayerState state) {
        if (!SpotifySettings.isActive("skip_song_parts") || state.paused || !state.noSeeking.isEmpty()) {
            return;
        }
        Context app = SpotifySettings.getAppContext();
        long pos = state.currentPositionMs();
        long target = findSkipTargetMs(app, state.trackUri, pos, state.durationMs);
        if (target < 0L) return;
        long nowMono = System.nanoTime() / 1_000_000L;
        if ((nowMono - lastSkipSeekMonoMs) < SEEK_THROTTLE_MS) return;
        lastSkipSeekMonoMs = nowMono;
        byte[] payload = (state.playbackId != null && state.playbackId.length > 0)
                ? SpotifyEsperanto.seekTo(target, state.playbackId)
                : SpotifyEsperanto.seekTo(target);
        SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SeekTo", payload, null);
        SpotifyLogger.info("SkipSongParts jumped " + state.trackUri + " to " + SpotifyTrackBookmarks.formatTime(target));
    }

    // ---- 2. Queue Remaining Time Calculator ----

    public static QueueTimeSummary computeQueueRemaining(SpotifyEsperanto.PlayerState state, long nowMonoMs) {
        if (state == null || state.trackUri == null) {
            return new QueueTimeSummary(0L, 0, 0, true);
        }
        long currentLeft = state.durationMs > 0L
                ? Math.max(0L, state.durationMs - state.currentPositionMs(nowMonoMs))
                : 0L;
        long total = currentLeft;
        int tracks = 0;
        int unknown = 0;
        boolean ended = false;
        for (SpotifyEsperanto.QueuedTrack q : state.next) {
            if (QUEUE_DELIMITER.equals(q.uri)) {
                ended = true;
                break;
            }
            tracks++;
            if (q.durationMs > 0L) {
                total += q.durationMs;
            } else {
                unknown++;
            }
        }
        return new QueueTimeSummary(total, tracks, unknown, ended);
    }

    public static String formatQueueSummary(QueueTimeSummary s) {
        if (s == null) return SpotifyI18n.t("Queue unavailable", "Không đọc được hàng đợi");
        String time = SpotifyTrackBookmarks.formatTime(s.remainingMs);
        String prefix = (!s.reachedDelimiter && s.trackCount >= MAX_QUEUE_SCAN)
                ? SpotifyI18n.t("At least ", "Ít nhất ") : "";
        String base = prefix + time + SpotifyI18n.t(" left · ", " còn lại · ")
                + s.trackCount + SpotifyI18n.t(" up next", " bài kế tiếp");
        if (s.unknownCount > 0) {
            base += SpotifyI18n.t(" (+" + s.unknownCount + " unmeasured)", " (+" + s.unknownCount + " chưa rõ độ dài)");
        }
        return base;
    }

    public static void fetchQueueTimeAsync(final Consumer<String> callback) {
        if (callback == null) return;
        if (!SpotifySettings.isActive("queue_time_calculator")) {
            callback.accept(SpotifyI18n.t("Queue Time is disabled", "Tính thời lượng hàng đợi đang tắt"));
            return;
        }
        if (!SpotifyPlayerBridge.isConnected()) {
            callback.accept(SpotifyI18n.t("Start playback first", "Hãy phát nhạc trước"));
            return;
        }
        SpotifyPlayerBridge.post(() -> SpotifyPlayerBridge.call(
                SpotifyEsperanto.CONTEXT_PLAYER,
                "GetState",
                SpotifyEsperanto.getState(MAX_QUEUE_SCAN),
                new SpotifyPlayerBridge.Result() {
                    @Override
                    public void done(byte[] body) {
                        try {
                            SpotifyEsperanto.PlayerState st = SpotifyEsperanto.parseState(body);
                            if (!st.noQueueView.isEmpty()) {
                                callback.accept(SpotifyI18n.t("Queue view restricted by player", "Trình phát hiện không cho xem hàng đợi"));
                                return;
                            }
                            QueueTimeSummary sum = computeQueueRemaining(st, System.nanoTime() / 1_000_000L);
                            callback.accept(formatQueueSummary(sum));
                        } catch (Throwable e) {
                            callback.accept(SpotifyI18n.t("Could not parse queue", "Không đọc được dữ liệu hàng đợi"));
                        }
                    }

                    @Override
                    public void failed(String reason) {
                        callback.accept(SpotifyI18n.t("Queue read failed: " + reason, "Đọc hàng đợi thất bại: " + reason));
                    }
                }));
    }

    // ---- 3. Play Next Queue Insertion ----

    /** Validates and dispatches PlayAsNextInQueue while strictly honoring server player restrictions. */
    public static String playNextUris(List<String> uris, SpotifyEsperanto.PlayerState state, SpotifyPlayerBridge.Result cb) {
        if (!SpotifySettings.isActive("play_next_queue")) {
            return "disabled";
        }
        if (state == null || state.trackUri == null) {
            return "no_active_playback";
        }
        if (!state.noPlayNext.isEmpty()) {
            return "restricted_by_player";
        }
        List<String> valid = new ArrayList<>();
        if (uris != null) {
            for (String u : uris) {
                if (valid.size() >= 50) break;
                if (SpotifyTrackBookmarks.isValidSpotifyUri(u)
                        && (u.startsWith("spotify:track:") || u.startsWith("spotify:local:"))) {
                    valid.add(u);
                }
            }
        }
        if (valid.isEmpty()) {
            return "no_valid_track_uri";
        }
        byte[] payload = SpotifyEsperanto.playNext(valid);
        SpotifyPlayerBridge.post(() -> SpotifyPlayerBridge.call(
                SpotifyEsperanto.CONTEXT_PLAYER, "PlayAsNextInQueue", payload, cb));
        return null;
    }

    // ---- 4. Focus Pomodoro Listening Timer ----

    private static long nowElapsedMs() {
        try {
            long v = SystemClock.elapsedRealtime();
            if (v > 0L) return v;
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    public static void startPomodoro(int workMinutes, int breakMinutes) {
        startPomodoroAt(workMinutes, breakMinutes, nowElapsedMs(), true);
    }

    public static void startPomodoroAt(int workMinutes, int breakMinutes, long nowMs, boolean scheduleTicks) {
        int w = Math.max(1, Math.min(180, workMinutes));
        int b = Math.max(1, Math.min(60, breakMinutes));
        synchronized (LOCK) {
            pomodoroWorkMin = w;
            pomodoroBreakMin = b;
            pomodoroPhase = PomodoroPhase.FOCUS;
            pomodoroEndsAtMs = nowMs + w * 60_000L;
        }
        if (scheduleTicks) {
            schedulePomodoroTicker();
        }
    }

    public static void stopPomodoro() {
        synchronized (LOCK) {
            pomodoroPhase = PomodoroPhase.IDLE;
            pomodoroEndsAtMs = 0L;
            if (pomodoroTick != null) {
                try {
                    MAIN.removeCallbacks(pomodoroTick);
                } catch (Throwable ignored) {
                }
                pomodoroTick = null;
            }
        }
    }

    public static PomodoroPhase getPomodoroPhase() {
        synchronized (LOCK) {
            return pomodoroPhase;
        }
    }

    public static int getPomodoroCompletedCount() {
        synchronized (LOCK) {
            return pomodoroCompleted;
        }
    }

    public static PomodoroPhase evaluatePomodoroTickAt(long nowMs) {
        if (!SpotifySettings.isActive("focus_pomodoro_timer")) {
            stopPomodoro();
            return null;
        }
        PomodoroPhase transitioned = null;
        synchronized (LOCK) {
            if (pomodoroPhase == PomodoroPhase.IDLE || nowMs < pomodoroEndsAtMs) return null;
            if (pomodoroPhase == PomodoroPhase.FOCUS) {
                pomodoroCompleted++;
                pomodoroPhase = PomodoroPhase.BREAK;
                pomodoroEndsAtMs = nowMs + pomodoroBreakMin * 60_000L;
                transitioned = PomodoroPhase.BREAK;
            } else {
                pomodoroPhase = PomodoroPhase.FOCUS;
                pomodoroEndsAtMs = nowMs + pomodoroWorkMin * 60_000L;
                transitioned = PomodoroPhase.FOCUS;
            }
        }
        if (transitioned == PomodoroPhase.BREAK) {
            if (SpotifyPlayerBridge.isConnected()) {
                SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "Pause", SpotifyEsperanto.pause(), null);
            }
            Context app = SpotifySettings.getAppContext();
            if (app != null) {
                MAIN.post(() -> Toast.makeText(app,
                        SpotifyI18n.t("Focus block done! Break time.", "Hoàn thành phiên tập trung! Tới giờ nghỉ."),
                        Toast.LENGTH_LONG).show());
            }
        }
        return transitioned;
    }

    private static void schedulePomodoroTicker() {
        synchronized (LOCK) {
            if (pomodoroTick != null) MAIN.removeCallbacks(pomodoroTick);
            pomodoroTick = new Runnable() {
                @Override
                public void run() {
                    if (getPomodoroPhase() == PomodoroPhase.IDLE) return;
                    evaluatePomodoroTickAt(nowElapsedMs());
                    synchronized (LOCK) {
                        if (pomodoroPhase != PomodoroPhase.IDLE) {
                            MAIN.postDelayed(this, 1000L);
                        }
                    }
                }
            };
            MAIN.postDelayed(pomodoroTick, 1000L);
        }
    }

    public static String getPomodoroSummary() {
        synchronized (LOCK) {
            if (pomodoroPhase == PomodoroPhase.IDLE) {
                return SpotifyI18n.t(
                        "Idle (" + pomodoroWorkMin + "/" + pomodoroBreakMin + "m · " + pomodoroCompleted + " done)",
                        "Đang tắt (" + pomodoroWorkMin + "/" + pomodoroBreakMin + "p · " + pomodoroCompleted + " phiên)");
            }
            long rem = Math.max(0L, pomodoroEndsAtMs - nowElapsedMs());
            String p = pomodoroPhase == PomodoroPhase.FOCUS
                    ? SpotifyI18n.t("Focus", "Tập trung")
                    : SpotifyI18n.t("Break", "Nghỉ ngắn");
            return p + " · " + SpotifyTrackBookmarks.formatTime(rem) + " (" + pomodoroCompleted + ")";
        }
    }

    // ---- Unified Interactive Studio Modal ----

    public static void showStudioDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        float d = activity.getResources().getDisplayMetrics().density;
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(d, 16), dp(d, 10), dp(d, 16), dp(d, 10));

        // 1. Queue Time section
        final TextView queueLabel = makeLabel(activity,
                SpotifyI18n.t("Queue Time: tap Refresh to read", "Thời lượng hàng đợi: bấm Làm mới để đọc"),
                12.5f, 0xFF1ED760, true);
        queueLabel.setContentDescription(queueLabel.getText());
        body.addView(queueLabel);
        TextView refreshQueueBtn = makeChip(activity, d,
                SpotifyI18n.t("⏱ Calculate Queue Remaining Time", "⏱ Tính thời lượng hàng đợi"),
                0xFF1E2823, Color.WHITE);
        refreshQueueBtn.setContentDescription(SpotifyI18n.t("Calculate queue remaining time", "Tính thời lượng hàng đợi"));
        refreshQueueBtn.setOnClickListener(v -> {
            String reading = SpotifyI18n.t("Reading queue...", "Đang đọc hàng đợi...");
            queueLabel.setText(reading);
            queueLabel.setContentDescription(reading);
            fetchQueueTimeAsync(res -> MAIN.post(() -> {
                queueLabel.setText(res);
                queueLabel.setContentDescription(res);
            }));
        });
        body.addView(withTop(refreshQueueBtn, dp(d, 6)));

        // 2. Skip Song Parts section
        final TextView skipStatus = makeLabel(activity, buildSkipPartsSummary(activity), 12f, 0xFFD0DCD4, false);
        body.addView(withTop(skipStatus, dp(d, 12)));
        LinearLayout skipRow = new LinearLayout(activity);
        skipRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView markStart = makeChip(activity, d, SpotifyI18n.t("Mark Start", "Đánh dấu Đầu"), 0xFF1E2823, Color.WHITE);
        TextView markEnd = makeChip(activity, d, SpotifyI18n.t("Mark End & Save", "Đánh dấu Cuối"), 0xFF143122, 0xFF1ED760);
        TextView clearTrack = makeChip(activity, d, SpotifyI18n.t("Clear", "Xóa"), 0xFF331C1C, 0xFFFF9E9E);
        markStart.setOnClickListener(v -> {
            SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
            if (st == null || st.advertisement || !SpotifyTrackBookmarks.isValidSpotifyUri(st.trackUri)) {
                Toast.makeText(activity, SpotifyI18n.t("Play a song first", "Hãy phát nhạc trước"), Toast.LENGTH_SHORT).show();
                return;
            }
            pendingSkipUri = st.trackUri;
            pendingSkipStartMs = st.currentPositionMs();
            skipStatus.setText(buildSkipPartsSummary(activity));
        });
        markEnd.setOnClickListener(v -> {
            SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
            if (st == null || pendingSkipUri == null || !pendingSkipUri.equals(st.trackUri) || pendingSkipStartMs < 0L) {
                Toast.makeText(activity, SpotifyI18n.t("Mark Start on this song first", "Hãy bấm Đánh dấu Đầu trên bài này trước"), Toast.LENGTH_SHORT).show();
                return;
            }
            boolean ok = addSkipRange(activity, st.trackUri, pendingSkipStartMs, st.currentPositionMs());
            pendingSkipUri = null;
            pendingSkipStartMs = -1L;
            skipStatus.setText(buildSkipPartsSummary(activity));
            Toast.makeText(activity, ok
                    ? SpotifyI18n.t("Skip range saved", "Đã lưu đoạn bỏ qua")
                    : SpotifyI18n.t("Range must be >= 1 second", "Khoảng bỏ qua phải >= 1 giây"),
                    Toast.LENGTH_SHORT).show();
        });
        clearTrack.setOnClickListener(v -> {
            SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
            if (st != null && st.trackUri != null) clearSkipRangesForTrack(activity, st.trackUri);
            skipStatus.setText(buildSkipPartsSummary(activity));
        });
        skipRow.addView(markStart, weighted(0));
        skipRow.addView(markEnd, weighted(dp(d, 6)));
        skipRow.addView(clearTrack, weighted(dp(d, 6)));
        body.addView(withTop(skipRow, dp(d, 6)));

        // 3. Focus Pomodoro section
        final TextView pomoLabel = makeLabel(activity,
                SpotifyI18n.t("Focus Pomodoro: ", "Pomodoro tập trung: ") + getPomodoroSummary(),
                12.5f, 0xFF38BDF8, true);
        body.addView(withTop(pomoLabel, dp(d, 14)));
        LinearLayout pomoRow = new LinearLayout(activity);
        pomoRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView p25 = makeChip(activity, d, "25/5m", 0xFF1E2823, Color.WHITE);
        TextView p50 = makeChip(activity, d, "50/10m", 0xFF1E2823, Color.WHITE);
        TextView pStop = makeChip(activity, d, SpotifyI18n.t("Stop", "Dừng"), 0xFF331C1C, 0xFFFF9E9E);
        p25.setOnClickListener(v -> {
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.FOCUS_POMODORO_TIMER, true);
            startPomodoro(25, 5);
            pomoLabel.setText(getPomodoroSummary());
        });
        p50.setOnClickListener(v -> {
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.FOCUS_POMODORO_TIMER, true);
            startPomodoro(50, 10);
            pomoLabel.setText(getPomodoroSummary());
        });
        pStop.setOnClickListener(v -> { stopPomodoro(); pomoLabel.setText(getPomodoroSummary()); });
        pomoRow.addView(p25, weighted(0));
        pomoRow.addView(p50, weighted(dp(d, 6)));
        pomoRow.addView(pStop, weighted(dp(d, 6)));
        body.addView(withTop(pomoRow, dp(d, 6)));

        // 4. Play Next (recent track quick insert)
        List<RecentTrack> recents = listRecentTracks();
        if (!recents.isEmpty()) {
            final RecentTrack first = recents.get(0);
            TextView pnBtn = makeChip(activity, d,
                    SpotifyI18n.t("⏭ Play Next: ", "⏭ Phát kế tiếp: ") + (first.title.isEmpty() ? first.uri : first.title),
                    0xFF1E2823, Color.WHITE);
            pnBtn.setOnClickListener(v -> {
                String err = playNextUris(Collections.singletonList(first.uri), SpotifyPlayerBridge.lastState(), null);
                Toast.makeText(activity, err == null
                        ? SpotifyI18n.t("Queued Play Next", "Đã đưa lên Phát kế tiếp")
                        : SpotifyI18n.t("Play Next skipped: " + err, "Chưa chèn được: " + err),
                        Toast.LENGTH_SHORT).show();
            });
            body.addView(withTop(pnBtn, dp(d, 12)));
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        AlertDialog dlg = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(SpotifyI18n.t("Queue, Skip Parts & Pomodoro", "Hàng đợi, Bỏ đoạn & Pomodoro"))
                .setView(scroll)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .create();
        SpotifyAppLock.secureDialog(dlg);
        dlg.show();
    }

    private static String buildSkipPartsSummary(Context ctx) {
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        String uri = st != null ? st.trackUri : null;
        int n = uri != null ? getSkipRanges(ctx, uri).size() : 0;
        String base = SpotifyI18n.t("Skip Parts on current track: " + n, "Đoạn bỏ qua trên bài hiện tại: " + n);
        if (pendingSkipUri != null && pendingSkipStartMs >= 0L) {
            base += " · " + SpotifyI18n.t("Start @ ", "Đầu @ ") + SpotifyTrackBookmarks.formatTime(pendingSkipStartMs);
        }
        return base;
    }

    private static TextView makeLabel(Context ctx, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static TextView makeChip(Context ctx, float d, String text, int fill, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(d, 10), dp(d, 8), dp(d, 10), dp(d, 8));
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(d, 12));
        tv.setBackground(g);
        return tv;
    }

    private static LinearLayout.LayoutParams weighted(int marginStart) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = marginStart;
        return lp;
    }

    private static android.view.View withTop(android.view.View v, int topPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topPx;
        v.setLayoutParams(lp);
        return v;
    }

    private static int dp(float d, float v) {
        return Math.round(v * d);
    }

    public static void resetForTests() {
        synchronized (LOCK) {
            SKIP_PARTS.clear();
            RECENT_TRACKS.clear();
            skipPartsLoaded = false;
            pendingSkipUri = null;
            pendingSkipStartMs = -1L;
            lastSkipSeekMonoMs = 0L;
            pomodoroPhase = PomodoroPhase.IDLE;
            pomodoroEndsAtMs = 0L;
            pomodoroWorkMin = 25;
            pomodoroBreakMin = 5;
            pomodoroCompleted = 0;
        }
    }
}
