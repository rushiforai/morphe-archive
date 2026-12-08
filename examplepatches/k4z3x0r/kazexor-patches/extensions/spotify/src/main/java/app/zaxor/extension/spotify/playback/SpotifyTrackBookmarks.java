// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyTrackBookmarks.java
// Java / Android API 26+ / Long-Track & DJ Mix Auto-Resume Bookmarks + Custom Relative Seek Jump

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
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;
import app.zaxor.extension.spotify.ui.SpotifyAppLock;

/**
 * Automatically tracks and restores playback positions for long tracks, DJ sets, live concerts,
 * and episodes (>= configurable threshold, default 10 min), and provides instant relative seek
 * jump controls (-30s / -10s / +10s / +30s) over Spotify's Esperanto ContextPlayer bridge.
 */
@SuppressWarnings("unused")
public final class SpotifyTrackBookmarks {

    private static final String PREFS_NAME = "zaxor_spotify_bookmarks";
    private static final String KEY_ENTRIES = "entries_v1";
    private static final int MAX_ENTRIES = 60;
    private static final int MAX_RAW_JSON_CHARS = 128 * 1024;
    private static final int MAX_URI_LEN = 256;
    private static final int MAX_TEXT_LEN = 160;
    private static final long MIN_SAVE_POSITION_MS = 15_000L;
    private static final long COMPLETION_TAIL_MS = 15_000L;
    private static final long AUTO_RESUME_START_WINDOW_MS = 15_000L;
    private static final long SAVE_THROTTLE_MS = 8_000L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static final class Bookmark {
        public final String trackUri;
        public final String title;
        public final String artist;
        public final long positionMs;
        public final long durationMs;
        public final long updatedAtMs;

        public Bookmark(String trackUri, String title, String artist, long positionMs, long durationMs, long updatedAtMs) {
            this.trackUri = trackUri == null ? "" : trackUri;
            this.title = clipText(title, MAX_TEXT_LEN);
            this.artist = clipText(artist, MAX_TEXT_LEN);
            this.positionMs = Math.max(0L, positionMs);
            this.durationMs = Math.max(0L, durationMs);
            this.updatedAtMs = updatedAtMs;
        }
    }

    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, Bookmark> BOOKMARKS = new LinkedHashMap<>(32, 0.75f, true);
    private static volatile boolean loaded;
    private static String lastAutoResumedUid;
    private static String lastSavedUri;
    private static long lastSavedPosMs;
    private static long lastSaveMonoMs;
    private static boolean hasLastSave;

    private SpotifyTrackBookmarks() {
    }

    /** Validates that a bookmark URI is a well-formed bounded Spotify URI with no control characters. */
    public static boolean isValidSpotifyUri(String uri) {
        if (uri == null || uri.length() < 10 || uri.length() > MAX_URI_LEN) return false;
        if (!uri.startsWith("spotify:")) return false;
        for (int i = 0; i < uri.length(); i++) {
            char c = uri.charAt(i);
            if (c <= 0x1F || c == 0x7F || Character.isWhitespace(c)) return false;
        }
        return true;
    }

    private static String clipText(String s, int max) {
        if (s == null) return "";
        String clean = s.replace('\r', ' ').replace('\n', ' ').trim();
        return clean.length() > max ? clean.substring(0, max) : clean;
    }

    public static void ensureLoaded(Context context) {
        if (loaded || context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        synchronized (LOCK) {
            if (loaded) return;
            loaded = true;
            try {
                SharedPreferences p = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                String raw = p.getString(KEY_ENTRIES, "[]");
                if (raw == null || raw.isEmpty()) return;
                if (raw.length() > MAX_RAW_JSON_CHARS) {
                    SpotifyLogger.warn("Track bookmarks payload exceeded 128 KB cap; resetting");
                    p.edit().remove(KEY_ENTRIES).apply();
                    return;
                }
                JSONArray arr = new JSONArray(raw);
                int limit = Math.min(arr.length(), MAX_ENTRIES);
                for (int i = 0; i < limit; i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    String uri = o.optString("u", "");
                    if (!isValidSpotifyUri(uri)) continue;
                    BOOKMARKS.put(uri, new Bookmark(
                            uri,
                            o.optString("t", ""),
                            o.optString("a", ""),
                            o.optLong("p", 0L),
                            o.optLong("d", 0L),
                            o.optLong("ts", 0L)
                    ));
                }
            } catch (Throwable e) {
                SpotifyLogger.warn("Failed loading track bookmarks", e);
            }
        }
    }

    private static void persistLocked(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        try {
            JSONArray arr = new JSONArray();
            for (Bookmark b : BOOKMARKS.values()) {
                JSONObject o = new JSONObject();
                o.put("u", b.trackUri);
                o.put("t", b.title);
                o.put("a", b.artist);
                o.put("p", b.positionMs);
                o.put("d", b.durationMs);
                o.put("ts", b.updatedAtMs);
                arr.put(o);
            }
            app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_ENTRIES, arr.toString())
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    /** Called from SpotifyPlayerBridge core listener on every Esperanto PlayerState update. */
    static void onPlayerState(SpotifyEsperanto.PlayerState state) {
        if (state == null || state.advertisement || !isValidSpotifyUri(state.trackUri)) return;
        if (!SpotifySettings.isActive("long_track_resume_seek")) return;
        long thresholdMs = SpotifySettings.getLongTrackThresholdMinutes() * 60_000L;
        if (state.durationMs < thresholdMs) return;

        Context app = SpotifySettings.getAppContext();
        ensureLoaded(app);

        long pos = state.currentPositionMs();
        long nowMono = System.nanoTime() / 1_000_000L;
        long nowWall = System.currentTimeMillis();
        long resumeTargetMs = -1L;

        synchronized (LOCK) {
            // 1. Check auto-resume if user just opened a bookmarked long track near the beginning (<15s)
            Bookmark existing = BOOKMARKS.get(state.trackUri);
            if (existing != null
                    && SpotifySettings.isLongTrackAutoResumeEnabled()
                    && pos < AUTO_RESUME_START_WINDOW_MS
                    && existing.positionMs >= MIN_SAVE_POSITION_MS
                    && existing.positionMs + COMPLETION_TAIL_MS < state.durationMs
                    && state.trackUid != null
                    && !state.trackUid.equals(lastAutoResumedUid)) {
                lastAutoResumedUid = state.trackUid;
                resumeTargetMs = existing.positionMs;
            } else if (pos + COMPLETION_TAIL_MS >= state.durationMs
                    || (state.durationMs > 0 && pos >= (long) (state.durationMs * 0.97))) {
                // 2. Clear bookmark once track reaches completion tail (last 15s or >97%)
                if (BOOKMARKS.remove(state.trackUri) != null) {
                    persistLocked(app);
                }
            } else if (pos >= MIN_SAVE_POSITION_MS) {
                // 3. Save position if past 15s and either paused, track changed, or >=8s elapsed
                boolean sameUri = state.trackUri.equals(lastSavedUri);
                boolean throttled = sameUri && !state.paused && hasLastSave
                        && Math.abs(pos - lastSavedPosMs) < SAVE_THROTTLE_MS
                        && (nowMono - lastSaveMonoMs) < SAVE_THROTTLE_MS;
                if (!throttled) {
                    putBookmarkLocked(state.trackUri, state.trackTitle, state.artistName, pos, state.durationMs, nowWall);
                    lastSavedUri = state.trackUri;
                    lastSavedPosMs = pos;
                    lastSaveMonoMs = nowMono;
                    hasLastSave = true;
                    persistLocked(app);
                }
            }
        }

        // Dispatch IPC and UI toast strictly outside LOCK
        if (resumeTargetMs >= 0L) {
            final long targetMs = resumeTargetMs;
            SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SeekTo",
                    SpotifyEsperanto.seekTo(targetMs), null);
            SpotifyLogger.info("Auto-resumed long track " + state.trackUri + " at " + formatTime(targetMs));
            if (app != null) {
                MAIN.post(() -> Toast.makeText(app,
                        SpotifyI18n.t("Resumed at " + formatTime(targetMs),
                                "Đã phát tiếp từ " + formatTime(targetMs)),
                        Toast.LENGTH_SHORT).show());
            }
        }
    }

    private static void putBookmarkLocked(String uri, String title, String artist, long posMs, long durMs, long nowWall) {
        if (!isValidSpotifyUri(uri)) return;
        BOOKMARKS.put(uri, new Bookmark(uri, title, artist, posMs, durMs, nowWall));
        while (BOOKMARKS.size() > MAX_ENTRIES) {
            String oldestKey = BOOKMARKS.keySet().iterator().next();
            BOOKMARKS.remove(oldestKey);
        }
    }

    /** Public helper for unit tests and manual "Bookmark Now" button (works on any non-ad track length). */
    public static boolean saveCurrentBookmark(Context context) {
        if (!SpotifySettings.isActive("long_track_resume_seek")) return false;
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        if (st == null || st.advertisement || !isValidSpotifyUri(st.trackUri)) return false;
        ensureLoaded(context);
        long pos = st.currentPositionMs();
        synchronized (LOCK) {
            putBookmarkLocked(st.trackUri, st.trackTitle, st.artistName, pos, st.durationMs, System.currentTimeMillis());
            persistLocked(context);
        }
        return true;
    }

    /** Exposed for unit tests to verify bounded 60-entry LRU eviction deterministically. */
    public static boolean putBookmarkForTests(String uri, String title, String artist, long posMs, long durMs) {
        if (!isValidSpotifyUri(uri)) return false;
        synchronized (LOCK) {
            putBookmarkLocked(uri, title, artist, posMs, durMs, System.currentTimeMillis());
            return true;
        }
    }

    public static boolean isLoadedForTests() {
        return loaded;
    }

    public static Bookmark getBookmark(Context context, String trackUri) {
        if (trackUri == null) return null;
        ensureLoaded(context);
        synchronized (LOCK) {
            return BOOKMARKS.get(trackUri);
        }
    }

    public static List<Bookmark> listBookmarks(Context context) {
        ensureLoaded(context);
        synchronized (LOCK) {
            List<Bookmark> list = new ArrayList<>(BOOKMARKS.values());
            java.util.Collections.reverse(list); // Most recently updated first
            return list;
        }
    }

    public static void clearAll(Context context) {
        if (!SpotifySettings.isActive("long_track_resume_seek")) return;
        ensureLoaded(context);
        synchronized (LOCK) {
            BOOKMARKS.clear();
            lastAutoResumedUid = null;
            lastSavedUri = null;
            hasLastSave = false;
            persistLocked(context);
        }
    }

    public static void clearForTests() {
        synchronized (LOCK) {
            BOOKMARKS.clear();
            loaded = false;
            lastAutoResumedUid = null;
            lastSavedUri = null;
            lastSavedPosMs = 0L;
            lastSaveMonoMs = 0L;
            hasLastSave = false;
        }
    }

    /** Computes clamped target position for a relative seek delta (exposed for unit tests). */
    public static long computeClampedSeekTarget(long currentMs, long durationMs, long deltaMs) {
        long target = currentMs + deltaMs;
        if (target < 0L) target = 0L;
        if (durationMs > 0L && target > durationMs - 500L) {
            target = Math.max(0L, durationMs - 500L);
        }
        return target;
    }

    /** Jumps playback forward or backward by deltaMs via Spotify's ContextPlayer.SeekTo (never seeks ads). */
    public static boolean seekRelative(Context context, long deltaMs) {
        if (!SpotifySettings.isActive("long_track_resume_seek")) return false;
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        if (st == null || st.advertisement || !SpotifyPlayerBridge.isConnected()) return false;
        long target = computeClampedSeekTarget(st.currentPositionMs(), st.durationMs, deltaMs);
        SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SeekTo", SpotifyEsperanto.seekTo(target), null);
        return true;
    }

    public static boolean seekToPosition(long targetMs) {
        if (!SpotifySettings.isActive("long_track_resume_seek") || !SpotifyPlayerBridge.isConnected()) return false;
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        if (st == null || st.advertisement) return false;
        SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SeekTo",
                SpotifyEsperanto.seekTo(Math.max(0L, targetMs)), null);
        return true;
    }

    public static String formatTime(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long h = totalSec / 3600L;
        long m = (totalSec % 3600L) / 60L;
        long s = totalSec % 60L;
        if (h > 0L) return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        return String.format(Locale.US, "%d:%02d", m, s);
    }

    /** Displays the interactive bilingual Quick Seek & Long-Track Bookmarks modal. */
    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!SpotifySettings.isActive("long_track_resume_seek")) {
            Toast.makeText(activity, SpotifyI18n.t("Enable Long-Track Resume & Seek in Spotify X0R first",
                    "Hãy bật Nhớ mốc bài dài & Tua nhanh trong Spotify X0R trước"), Toast.LENGTH_SHORT).show();
            return;
        }
        float d = activity.getResources().getDisplayMetrics().density;

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(d, 16), dp(d, 10), dp(d, 16), dp(d, 10));

        TextView nowLabel = makeLabel(activity, formatNowPlaying(null), 12.5f, 0xFF1ED760, true);
        body.addView(nowLabel);

        // Quick relative seek row: -30s | -10s | +10s | +30s
        LinearLayout seekRow = new LinearLayout(activity);
        seekRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.topMargin = dp(d, 10);
        long[] deltas = {-30_000L, -10_000L, 10_000L, 30_000L};
        String[] labels = {"-30s", "-10s", "+10s", "+30s"};
        for (int i = 0; i < deltas.length; i++) {
            final long delta = deltas[i];
            final String lbl = labels[i];
            TextView btn = makeChip(activity, d, lbl, 0xFF1E2823, Color.WHITE);
            btn.setContentDescription(SpotifyI18n.t("Seek " + lbl, "Tua " + lbl));
            btn.setGravity(Gravity.CENTER);
            btn.setOnClickListener(v -> {
                SpotifyEsperanto.PlayerState stBefore = SpotifyPlayerBridge.lastState();
                Long projected = (stBefore != null && !stBefore.advertisement)
                        ? computeClampedSeekTarget(stBefore.currentPositionMs(), stBefore.durationMs, delta)
                        : null;
                boolean ok = seekRelative(activity, delta);
                if (ok && projected != null) {
                    nowLabel.setText(formatNowPlaying(projected));
                }
                Toast.makeText(activity, ok
                        ? SpotifyI18n.t("Seeked " + lbl, "Đã tua " + lbl)
                        : SpotifyI18n.t("Start playback first to seek", "Hãy phát nhạc trước khi tua"),
                        Toast.LENGTH_SHORT).show();
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) blp.leftMargin = dp(d, 6);
            seekRow.addView(btn, blp);
        }
        body.addView(seekRow, srlp);

        // Threshold & Auto-resume controls
        int[] thresholds = {5, 10, 15, 30};
        TextView thrBtn = makeChip(activity, d,
                SpotifyI18n.t("Auto-bookmark tracks >= ", "Tự nhớ mốc bài dài >= ")
                        + SpotifySettings.getLongTrackThresholdMinutes()
                        + SpotifyI18n.t(" min", " phút"),
                0xFF1E2823, Color.WHITE);
        thrBtn.setOnClickListener(v -> {
            int cur = SpotifySettings.getLongTrackThresholdMinutes();
            int next = thresholds[0];
            for (int i = 0; i < thresholds.length; i++) {
                if (thresholds[i] == cur) {
                    next = thresholds[(i + 1) % thresholds.length];
                    break;
                }
            }
            SpotifySettings.setLongTrackThresholdMinutes(next);
            thrBtn.setText(SpotifyI18n.t("Auto-bookmark tracks >= ", "Tự nhớ mốc bài dài >= ")
                    + next + SpotifyI18n.t(" min", " phút"));
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(d, 10);
        body.addView(thrBtn, tlp);

        TextView autoBtn = makeChip(activity, d, autoResumeLabel(), 0xFF143122, 0xFF1ED760);
        autoBtn.setOnClickListener(v -> {
            SpotifySettings.setLongTrackAutoResumeEnabled(!SpotifySettings.isLongTrackAutoResumeEnabled());
            autoBtn.setText(autoResumeLabel());
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(d, 8);
        body.addView(autoBtn, alp);

        // Action row: Save Bookmark Now | Clear All
        LinearLayout actRow = new LinearLayout(activity);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        arlp.topMargin = dp(d, 8);
        TextView listBox = makeLabel(activity, buildBookmarkSummary(activity), 11.8f, 0xFFD0DCD4, false);
        listBox.setContentDescription(SpotifyI18n.t("Saved track bookmarks", "Danh sách mốc bài hát đã lưu"));
        TextView saveNow = makeChip(activity, d, SpotifyI18n.t("Save current position", "Lưu mốc hiện tại"),
                0xFF1E2823, Color.WHITE);
        saveNow.setContentDescription(saveNow.getText());
        saveNow.setGravity(Gravity.CENTER);
        saveNow.setOnClickListener(v -> {
            boolean ok = saveCurrentBookmark(activity);
            listBox.setText(buildBookmarkSummary(activity));
            Toast.makeText(activity, ok
                    ? SpotifyI18n.t("Bookmark saved", "Đã lưu mốc thời gian")
                    : SpotifyI18n.t("No active track to bookmark", "Chưa có bài hát đang phát"),
                    Toast.LENGTH_SHORT).show();
        });
        TextView clearBtn = makeChip(activity, d, SpotifyI18n.t("Clear all", "Xóa sạch"),
                0xFF331C1C, 0xFFFF9E9E);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setOnClickListener(v -> {
            clearAll(activity);
            listBox.setText(buildBookmarkSummary(activity));
        });
        actRow.addView(saveNow, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        clp.leftMargin = dp(d, 6);
        actRow.addView(clearBtn, clp);
        body.addView(actRow, arlp);

        ScrollView sc = new ScrollView(activity);
        sc.addView(listBox);
        LinearLayout.LayoutParams sclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(d, 150));
        sclp.topMargin = dp(d, 10);
        body.addView(sc, sclp);

        AlertDialog dlg = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(SpotifyI18n.t("Quick Seek & Long-Track Resume", "Tua nhanh & Nhớ mốc bài dài"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .create();
        SpotifyAppLock.secureDialog(dlg);
        dlg.show();
    }

    private static String formatNowPlaying(Long overridePosMs) {
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        if (st != null && st.trackTitle != null && !st.trackTitle.isEmpty()) {
            long pos = overridePosMs != null ? overridePosMs : st.currentPositionMs();
            return st.trackTitle + " (" + formatTime(pos) + " / " + formatTime(st.durationMs) + ")";
        }
        return SpotifyI18n.t("No active playback detected yet", "Chưa có bài hát đang phát");
    }

    private static String autoResumeLabel() {
        boolean on = SpotifySettings.isLongTrackAutoResumeEnabled();
        return SpotifyI18n.t("Auto-resume saved position: " + (on ? "ON" : "OFF"),
                "Tự nhảy về mốc đã lưu: " + (on ? "BẬT" : "TẮT"));
    }

    private static String buildBookmarkSummary(Context ctx) {
        List<Bookmark> list = listBookmarks(ctx);
        if (list.isEmpty()) {
            return SpotifyI18n.t("No saved long-track bookmarks yet.\nMixes, DJ sets, and live tracks longer than the threshold are saved automatically.",
                    "Chưa có mốc bài dài nào được lưu.\nCác bản Mix, DJ set hoặc live dài hơn ngưỡng sẽ tự động được ghi nhớ vị trí.");
        }
        StringBuilder sb = new StringBuilder();
        int max = Math.min(12, list.size());
        for (int i = 0; i < max; i++) {
            Bookmark b = list.get(i);
            String name = b.title.isEmpty() ? b.trackUri : b.title;
            sb.append(i + 1).append(". ").append(name);
            if (!b.artist.isEmpty()) sb.append(" — ").append(b.artist);
            sb.append("\n   ⏱ ").append(formatTime(b.positionMs));
            if (b.durationMs > 0L) sb.append(" / ").append(formatTime(b.durationMs));
            sb.append('\n');
        }
        return sb.toString().trim();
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
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(d, 10), dp(d, 9), dp(d, 10), dp(d, 9));
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(d, 12));
        tv.setBackground(g);
        return tv;
    }

    private static int dp(float d, float v) {
        return Math.round(v * d);
    }
}
