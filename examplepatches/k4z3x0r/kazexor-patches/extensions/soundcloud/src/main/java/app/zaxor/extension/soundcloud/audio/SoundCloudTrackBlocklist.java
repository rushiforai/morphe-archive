// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudTrackBlocklist.java
// Java / Android API 26+ / Local Song & Artist Blocklist (Auto-Skip with Loop Guard & Bounded Cache)

package app.zaxor.extension.soundcloud.audio;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import app.zaxor.extension.soundcloud.SoundCloudAppLock;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

/**
 * Maintains an on-device blocklist of disliked tracks (by URN) and artists (case-insensitive)
 * and automatically skips them when played. Uses a bounded in-memory cache, strict URN-level
 * debounce (preventing double-skips when metadata arrives after onPlay), control/BiDi sanitization,
 * and a 5-consecutive-skip loop guard (30s cooldown).
 */
@SuppressWarnings("unused")
public final class SoundCloudTrackBlocklist {

    public static final int MAX_TRACKS = 500;
    public static final int MAX_ARTISTS = 200;
    public static final int MAX_RAW_JSON_CHARS = 65_536;
    public static final int MAX_CONSECUTIVE_SKIPS = 5;
    public static final long STREAK_WINDOW_MS = 15_000L;
    public static final long LOOP_COOLDOWN_MS = 30_000L;
    private static final long PER_TRACK_DEBOUNCE_MS = 2_500L;

    private static final Pattern SAFE_TRACK_URN = Pattern.compile("^soundcloud:tracks:\\d+$");
    private static final Object LOCK = new Object();
    private static volatile Handler mainHandler;

    private static Set<String> cachedTracks;
    private static Set<String> cachedArtists;

    private static String currentUrn = "";
    private static String currentTitle = "";
    private static String currentArtist = "";

    private static String lastSkippedKey = "";
    private static long lastSkipMonoMs;
    private static boolean hasLastSkip;
    private static int consecutiveSkips;
    private static long cooldownUntilMonoMs;
    private static boolean hasCooldown;
    private static int sessionSkippedCount;

    private SoundCloudTrackBlocklist() {
    }

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    /** Normalizes artist names: strips control/BiDi format characters, collapses whitespace, lowercases, caps to 120 chars. */
    public static String normalizeArtist(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), 160));
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            int type = Character.getType(c);
            if (c <= 0x1F || c == 0x7F || type == Character.CONTROL || type == Character.FORMAT) {
                continue;
            }
            sb.append(c);
        }
        String t = sb.toString().trim().replaceAll("\\s+", " ");
        if (t.length() > 120) t = t.substring(0, 120).trim();
        return t.toLowerCase(Locale.ROOT);
    }

    public static boolean isValidTrackUrn(String urn) {
        return urn != null && SAFE_TRACK_URN.matcher(urn.trim()).matches();
    }

    public static void invalidateCache() {
        synchronized (LOCK) {
            cachedTracks = null;
            cachedArtists = null;
        }
    }

    private static Set<String> getTracksLocked() {
        if (cachedTracks == null) {
            cachedTracks = parseJsonSet(
                    SoundCloudSettings.getString(SoundCloudSettings.KEY_BLOCKLIST_TRACKS, "[]"), MAX_TRACKS, true);
        }
        return cachedTracks;
    }

    private static Set<String> getArtistsLocked() {
        if (cachedArtists == null) {
            cachedArtists = parseJsonSet(
                    SoundCloudSettings.getString(SoundCloudSettings.KEY_BLOCKLIST_ARTISTS, "[]"), MAX_ARTISTS, false);
        }
        return cachedArtists;
    }

    public static Set<String> getBlockedTrackUrns() {
        synchronized (LOCK) {
            return Collections.unmodifiableSet(new LinkedHashSet<>(getTracksLocked()));
        }
    }

    public static Set<String> getBlockedArtists() {
        synchronized (LOCK) {
            return Collections.unmodifiableSet(new LinkedHashSet<>(getArtistsLocked()));
        }
    }

    /** Re-sanitizes imported JSON track array (strict URN validation + cap). Returns null if malformed/oversized. */
    public static String sanitizeImportedTracksJson(String raw) {
        return sanitizeImportedArray(raw, MAX_TRACKS, true);
    }

    /** Re-sanitizes imported JSON artist array (normalized + control-stripped + cap). Returns null if malformed/oversized. */
    public static String sanitizeImportedArtistsJson(String raw) {
        return sanitizeImportedArray(raw, MAX_ARTISTS, false);
    }

    private static String sanitizeImportedArray(String raw, int cap, boolean urnOnly) {
        if (raw == null || raw.length() > MAX_RAW_JSON_CHARS) return null;
        String trimmed = raw.trim();
        if (!trimmed.startsWith("[")) return null;
        try {
            JSONArray arr = new JSONArray(trimmed);
            Set<String> clean = new LinkedHashSet<>();
            int maxIter = Math.min(arr.length(), cap * 2);
            for (int i = 0; i < maxIter && clean.size() < cap; i++) {
                Object elem = arr.opt(i);
                if (!(elem instanceof String)) continue;
                String s = ((String) elem).trim();
                if (urnOnly) {
                    if (isValidTrackUrn(s)) clean.add(s);
                } else {
                    String norm = normalizeArtist(s);
                    if (!norm.isEmpty()) clean.add(norm);
                }
            }
            JSONArray out = new JSONArray();
            for (String item : clean) out.put(item);
            return out.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean blockTrackUrn(String urn) {
        if (!isValidTrackUrn(urn)) return false;
        String clean = urn.trim();
        synchronized (LOCK) {
            Set<String> set = getTracksLocked();
            if (set.contains(clean) || set.size() >= MAX_TRACKS) return false;
            set.add(clean);
            saveJsonSet(SoundCloudSettings.KEY_BLOCKLIST_TRACKS, set);
            return true;
        }
    }

    public static boolean unblockTrackUrn(String urn) {
        if (urn == null) return false;
        synchronized (LOCK) {
            Set<String> set = getTracksLocked();
            if (!set.remove(urn.trim())) return false;
            saveJsonSet(SoundCloudSettings.KEY_BLOCKLIST_TRACKS, set);
            return true;
        }
    }

    public static boolean blockArtist(String artist) {
        String norm = normalizeArtist(artist);
        if (norm.isEmpty()) return false;
        synchronized (LOCK) {
            Set<String> set = getArtistsLocked();
            if (set.contains(norm) || set.size() >= MAX_ARTISTS) return false;
            set.add(norm);
            saveJsonSet(SoundCloudSettings.KEY_BLOCKLIST_ARTISTS, set);
            return true;
        }
    }

    public static boolean unblockArtist(String artist) {
        String norm = normalizeArtist(artist);
        if (norm.isEmpty()) return false;
        synchronized (LOCK) {
            Set<String> set = getArtistsLocked();
            if (!set.remove(norm)) return false;
            saveJsonSet(SoundCloudSettings.KEY_BLOCKLIST_ARTISTS, set);
            return true;
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            cachedTracks = new LinkedHashSet<>();
            cachedArtists = new LinkedHashSet<>();
            SoundCloudSettings.putString(SoundCloudSettings.KEY_BLOCKLIST_TRACKS, "[]");
            SoundCloudSettings.putString(SoundCloudSettings.KEY_BLOCKLIST_ARTISTS, "[]");
            consecutiveSkips = 0;
            hasCooldown = false;
            cooldownUntilMonoMs = 0L;
            hasLastSkip = false;
            lastSkippedKey = "";
        }
    }

    public static boolean isBlocked(String urn, String artist) {
        synchronized (LOCK) {
            if (isValidTrackUrn(urn) && getTracksLocked().contains(urn.trim())) {
                return true;
            }
            String norm = normalizeArtist(artist);
            return !norm.isEmpty() && getArtistsLocked().contains(norm);
        }
    }

    /** Called from SoundCloudPlaybackSpeed.onPlay(baseExoPlayer, playbackItem). */
    public static void onTrackStarted(String urn, String title) {
        synchronized (LOCK) {
            boolean trackChanged = urn != null && !urn.isEmpty() && !urn.equals(currentUrn);
            if (trackChanged) {
                currentUrn = urn;
                currentArtist = "";
                currentTitle = (title != null) ? title.trim() : "";
            } else {
                if (urn != null && !urn.isEmpty()) currentUrn = urn;
                if (title != null && !title.trim().isEmpty()) currentTitle = title.trim();
            }
        }
        maybeAutoSkip(urn, null);
    }

    /** Called from SoundCloudLyrics.onMediaMetadata when MediaService publishes title & artist. */
    public static void onTrackMetadata(String urn, String title, String artist) {
        synchronized (LOCK) {
            if (urn != null && !urn.isEmpty()) currentUrn = urn;
            if (title != null && !title.trim().isEmpty()) currentTitle = title.trim();
            currentArtist = artist != null ? artist.trim() : "";
        }
        maybeAutoSkip(urn, artist);
    }

    /**
     * Pure deterministic auto-skip decision engine (exposed for JVM unit tests).
     * Debounces strictly by track URN whenever available so onTrackStarted(urn, title) followed
     * by onTrackMetadata(urn, title, artist) never double-skips the subsequent track.
     * Returns 1 = skip now, 0 = do not skip, -1 = loop guard tripped (entered 30s cooldown).
     */
    public static int evaluateAutoSkipAt(String urn, String artist, long nowMonoMs) {
        if (!SoundCloudSettings.isActive("artist_track_blocklist")) return 0;
        if (!isBlocked(urn, artist)) {
            synchronized (LOCK) {
                if (hasLastSkip && (nowMonoMs - lastSkipMonoMs) > STREAK_WINDOW_MS) {
                    consecutiveSkips = 0;
                }
            }
            return 0;
        }
        String key = isValidTrackUrn(urn) ? urn.trim() : ("artist:" + normalizeArtist(artist));
        synchronized (LOCK) {
            if (hasCooldown) {
                if (nowMonoMs < cooldownUntilMonoMs) {
                    return 0;
                }
                hasCooldown = false;
                consecutiveSkips = 0;
            }
            if (hasLastSkip && key.equals(lastSkippedKey) && (nowMonoMs - lastSkipMonoMs) < PER_TRACK_DEBOUNCE_MS) {
                return 0;
            }
            if (!hasLastSkip || (nowMonoMs - lastSkipMonoMs) > STREAK_WINDOW_MS) {
                consecutiveSkips = 0;
            }
            if (consecutiveSkips >= MAX_CONSECUTIVE_SKIPS) {
                hasCooldown = true;
                cooldownUntilMonoMs = nowMonoMs + LOOP_COOLDOWN_MS;
                return -1;
            }
            consecutiveSkips++;
            hasLastSkip = true;
            lastSkipMonoMs = nowMonoMs;
            lastSkippedKey = key;
            sessionSkippedCount++;
            return 1;
        }
    }

    private static void maybeAutoSkip(String urn, String artist) {
        int decision = evaluateAutoSkipAt(urn, artist, System.nanoTime() / 1_000_000L);
        if (decision == 1) {
            SoundCloudLogger.info("TrackBlocklist auto-skipping blocked item: urn=" + urn + " artist=" + artist);
            SoundCloudPlaybackSpeed.skipToNext();
        } else if (decision == -1) {
            Context app = SoundCloudSettings.getAppContext();
            if (app != null) {
                mainHandler().post(() -> Toast.makeText(app, SoundCloudI18n.t(
                        "Blocklist loop guard paused auto-skip for 30s (5 consecutive blocked tracks)",
                        "Đã tạm dừng tự bỏ qua 30s để tránh lặp vô hạn (5 bài bị chặn liên tiếp)"),
                        Toast.LENGTH_SHORT).show());
            }
        }
    }

    public static int getSessionSkippedCount() {
        synchronized (LOCK) {
            return sessionSkippedCount;
        }
    }

    public static String getCurrentArtistForTesting() {
        synchronized (LOCK) {
            return currentArtist;
        }
    }

    public static String getSummary() {
        if (!SoundCloudSettings.isActive("artist_track_blocklist")) {
            return SoundCloudI18n.t("Off", "Tắt");
        }
        int total;
        int skipped;
        synchronized (LOCK) {
            total = getTracksLocked().size() + getArtistsLocked().size();
            skipped = sessionSkippedCount;
        }
        return total + " " + SoundCloudI18n.t("blocked", "đã chặn")
                + (skipped > 0 ? " · " + skipped + SoundCloudI18n.t(" skipped", " đã bỏ qua") : "");
    }

    public static void showDialog(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (SoundCloudAppLock.isLocked()) return;
        if (!SoundCloudSettings.isActive("artist_track_blocklist")) {
            Toast.makeText(activity, SoundCloudI18n.t("Enable Song & Artist Blocklist in SoundCloud X0R first",
                    "Hãy bật Danh sách chặn Bài hát & Nghệ sĩ trong SoundCloud X0R trước"), Toast.LENGTH_SHORT).show();
            return;
        }
        final String urn;
        final String title;
        final String artist;
        final Set<String> tracksSnapshot;
        final Set<String> artistsSnapshot;
        synchronized (LOCK) {
            urn = currentUrn;
            title = currentTitle;
            artist = currentArtist;
            tracksSnapshot = new LinkedHashSet<>(getTracksLocked());
            artistsSnapshot = new LinkedHashSet<>(getArtistsLocked());
        }
        List<String> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();

        if (isValidTrackUrn(urn)) {
            boolean already = tracksSnapshot.contains(urn);
            String label = title.isEmpty() ? urn : title;
            labels.add(already
                    ? SoundCloudI18n.t("Unblock current track: ", "Bỏ chặn bài đang phát: ") + label
                    : SoundCloudI18n.t("Block & skip current track: ", "Chặn & bỏ qua bài đang phát: ") + label);
            actions.add(() -> {
                if (already) {
                    unblockTrackUrn(urn);
                } else {
                    blockTrackUrn(urn);
                    if (SoundCloudSettings.isActive("artist_track_blocklist")) {
                        SoundCloudPlaybackSpeed.skipToNext();
                    }
                }
                if (onChanged != null) onChanged.run();
            });
        }
        if (!artist.isEmpty()) {
            boolean already = artistsSnapshot.contains(normalizeArtist(artist));
            labels.add(already
                    ? SoundCloudI18n.t("Unblock current artist: ", "Bỏ chặn nghệ sĩ đang phát: ") + artist
                    : SoundCloudI18n.t("Block & skip artist: ", "Chặn & bỏ qua nghệ sĩ: ") + artist);
            actions.add(() -> {
                if (already) {
                    unblockArtist(artist);
                } else {
                    blockArtist(artist);
                    if (SoundCloudSettings.isActive("artist_track_blocklist")) {
                        SoundCloudPlaybackSpeed.skipToNext();
                    }
                }
                if (onChanged != null) onChanged.run();
            });
        }

        for (String a : artistsSnapshot) {
            labels.add(SoundCloudI18n.t("[Artist] ", "[Nghệ sĩ] ") + a + SoundCloudI18n.t(" (tap to remove)", " (chạm để gỡ)"));
            actions.add(() -> {
                unblockArtist(a);
                if (onChanged != null) onChanged.run();
            });
        }
        for (String u : tracksSnapshot) {
            labels.add(SoundCloudI18n.t("[Track] ", "[Bài hát] ") + u + SoundCloudI18n.t(" (tap to remove)", " (chạm để gỡ)"));
            actions.add(() -> {
                unblockTrackUrn(u);
                if (onChanged != null) onChanged.run();
            });
        }

        if (labels.isEmpty()) {
            labels.add(SoundCloudI18n.t("Play a track first to block it or its artist",
                    "Hãy phát một bài hát trước để chặn bài hoặc nghệ sĩ đó"));
            actions.add(() -> {});
        }

        int totalCount = tracksSnapshot.size() + artistsSnapshot.size();
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(SoundCloudI18n.t("Song & Artist Blocklist (" + totalCount + ")",
                        "Danh sách chặn Bài hát & Nghệ sĩ (" + totalCount + ")"))
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    if (SoundCloudAppLock.isLocked()) return;
                    if (which >= 0 && which < actions.size()) {
                        actions.get(which).run();
                    }
                })
                .setNeutralButton(SoundCloudI18n.t("Clear All", "Xóa tất cả"), (d, w) -> {
                    if (SoundCloudAppLock.isLocked()) return;
                    clearAll();
                    Toast.makeText(activity, SoundCloudI18n.t("Blocklist cleared", "Đã xóa danh sách chặn"), Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                })
                .setPositiveButton(SoundCloudI18n.t("Done", "Xong"), null)
                .create();
        SoundCloudAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    private static Set<String> parseJsonSet(String raw, int cap, boolean urnOnly) {
        Set<String> out = new LinkedHashSet<>();
        if (raw == null || raw.length() > MAX_RAW_JSON_CHARS || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int maxIter = Math.min(arr.length(), cap * 2);
            for (int i = 0; i < maxIter && out.size() < cap; i++) {
                Object elem = arr.opt(i);
                if (!(elem instanceof String)) continue;
                String v = ((String) elem).trim();
                if (urnOnly) {
                    if (isValidTrackUrn(v)) out.add(v);
                } else {
                    String norm = normalizeArtist(v);
                    if (!norm.isEmpty()) out.add(norm);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveJsonSet(String key, Set<String> set) {
        JSONArray arr = new JSONArray();
        for (String s : set) arr.put(s);
        SoundCloudSettings.putString(key, arr.toString());
    }

    public static void resetForTesting() {
        synchronized (LOCK) {
            cachedTracks = null;
            cachedArtists = null;
            currentUrn = "";
            currentTitle = "";
            currentArtist = "";
            lastSkippedKey = "";
            lastSkipMonoMs = 0L;
            hasLastSkip = false;
            consecutiveSkips = 0;
            cooldownUntilMonoMs = 0L;
            hasCooldown = false;
            sessionSkippedCount = 0;
        }
    }
}
