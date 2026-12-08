// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudTrashBin.java
// Java / Android API 26+ / 100% local Track & Artist auto-skip blocklist with loop-breaker protection

package app.zaxor.extension.soundcloud.audio;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudTrashBin {

    public static final int MAX_TRACKS = 200;
    public static final int MAX_ARTISTS = 100;
    public static final int MAX_CONSECUTIVE_SKIPS = 5;
    private static final long LOOP_WINDOW_MS = 12_000L;
    private static final Object LOCK = new Object();

    private static final LinkedHashMap<String, String> BLOCKED_TRACKS = new LinkedHashMap<>();
    private static final LinkedHashSet<String> BLOCKED_ARTISTS = new LinkedHashSet<>();
    private static boolean loaded;
    private static int consecutiveSkips;
    private static long lastSkipElapsedMs;
    private static volatile Handler mainHandler;

    private SoundCloudTrashBin() {
    }

    private static long monotonicNowMs() {
        try {
            long e = SystemClock.elapsedRealtime();
            if (e > 0L) return e;
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    private static String normalizeArtist(String artist) {
        if (artist == null) return "";
        return SoundCloudBookmarks.sanitizeText(artist, 64).toLowerCase(Locale.ROOT);
    }

    public static boolean isTrashed(String urn, String artist) {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (urn != null && !urn.trim().isEmpty() && BLOCKED_TRACKS.containsKey(urn.trim())) {
                return true;
            }
            String normArtist = normalizeArtist(artist);
            return !normArtist.isEmpty() && BLOCKED_ARTISTS.contains(normArtist);
        }
    }

    /** Pure-JVM loop-breaker check (unit-tested). Returns true if auto-skip is allowed. */
    public static boolean shouldAutoSkipNow(String urn, String artist, long nowElapsedMs) {
        if (!SoundCloudSettings.isActive("trash_bin")) return false;
        if (!isTrashed(urn, artist)) {
            synchronized (LOCK) {
                consecutiveSkips = 0;
            }
            return false;
        }
        synchronized (LOCK) {
            if (lastSkipElapsedMs > 0L && (nowElapsedMs - lastSkipElapsedMs) > LOOP_WINDOW_MS) {
                consecutiveSkips = 0;
            }
            if (consecutiveSkips >= MAX_CONSECUTIVE_SKIPS) {
                return false;
            }
            consecutiveSkips++;
            lastSkipElapsedMs = nowElapsedMs;
            return true;
        }
    }

    public static void onPlay(String urn, String title, String artist) {
        if (!SoundCloudSettings.isActive("trash_bin")) return;
        long now = monotonicNowMs();
        boolean trashed = isTrashed(urn, artist);
        if (!trashed) {
            synchronized (LOCK) {
                consecutiveSkips = 0;
            }
            return;
        }
        if (!shouldAutoSkipNow(urn, artist, now)) {
            SoundCloudLogger.warn("TrashBin loop-breaker paused auto-skip after " + MAX_CONSECUTIVE_SKIPS + " skips", null);
            showToast(SoundCloudI18n.t(
                    "Trash Bin: paused auto-skip (5 blocked tracks in a row)",
                    "Thùng rác: tạm dừng tự bỏ qua (5 bài bị chặn liên tiếp)"));
            return;
        }
        final String cleanTitle = SoundCloudBookmarks.sanitizeText(title, 64);
        final String cleanUrn = SoundCloudBookmarks.sanitizeText(urn, 128);
        final String label = !cleanTitle.isEmpty() ? cleanTitle : (!cleanUrn.isEmpty() ? cleanUrn : "Track");
        SoundCloudLogger.info("TrashBin: auto-skipping blocked track " + label);
        try {
            Handler h = mainHandler;
            if (h == null) {
                h = new Handler(Looper.getMainLooper());
                mainHandler = h;
            }
            h.postDelayed(() -> {
                if (SoundCloudSettings.isActive("trash_bin")) {
                    SoundCloudPlaybackSpeed.skipToNext();
                }
            }, 120L);
        } catch (Throwable ignored) {
            SoundCloudPlaybackSpeed.skipToNext();
        }
        showToast(SoundCloudI18n.t("Trash Bin skipped: ", "Thùng rác đã bỏ qua: ") + label);
    }

    public static boolean blockTrack(String urn, String title) {
        String key = SoundCloudBookmarks.sanitizeText(urn, 128);
        if (key.isEmpty()) return false;
        String label = SoundCloudBookmarks.sanitizeText(title, 64);
        if (label.isEmpty()) label = key;
        synchronized (LOCK) {
            ensureLoadedLocked();
            BLOCKED_TRACKS.put(key, label);
            while (BLOCKED_TRACKS.size() > MAX_TRACKS) {
                Iterator<String> it = BLOCKED_TRACKS.keySet().iterator();
                if (it.hasNext()) { it.next(); it.remove(); } else break;
            }
            persistLocked();
            return true;
        }
    }

    public static boolean blockArtist(String artist) {
        String norm = normalizeArtist(artist);
        if (norm.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked();
            BLOCKED_ARTISTS.add(norm);
            while (BLOCKED_ARTISTS.size() > MAX_ARTISTS) {
                Iterator<String> it = BLOCKED_ARTISTS.iterator();
                if (it.hasNext()) { it.next(); it.remove(); } else break;
            }
            persistLocked();
            return true;
        }
    }

    public static boolean unblockTrack(String urn) {
        if (urn == null || urn.trim().isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked();
            boolean removed = BLOCKED_TRACKS.remove(urn.trim()) != null;
            if (removed) persistLocked();
            return removed;
        }
    }

    public static boolean unblockArtist(String artist) {
        String norm = normalizeArtist(artist);
        if (norm.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked();
            boolean removed = BLOCKED_ARTISTS.remove(norm);
            if (removed) persistLocked();
            return removed;
        }
    }

    public static Map<String, String> listTracks() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return new LinkedHashMap<>(BLOCKED_TRACKS);
        }
    }

    public static List<String> listArtists() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return new ArrayList<>(BLOCKED_ARTISTS);
        }
    }

    public static int totalCount() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return BLOCKED_TRACKS.size() + BLOCKED_ARTISTS.size();
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            BLOCKED_TRACKS.clear();
            BLOCKED_ARTISTS.clear();
            loaded = true;
            consecutiveSkips = 0;
            lastSkipElapsedMs = 0L;
            SoundCloudSettings.putString(SoundCloudSettings.KEY_TRASH_BIN_STORE, "{}");
        }
    }

    private static void ensureLoadedLocked() {
        if (loaded) return;
        loaded = true;
        BLOCKED_TRACKS.clear();
        BLOCKED_ARTISTS.clear();
        String raw = SoundCloudSettings.getString(SoundCloudSettings.KEY_TRASH_BIN_STORE, "{}");
        if (raw == null || raw.isEmpty()) return;
        try {
            JSONObject obj = new JSONObject(raw);
            JSONObject tracks = obj.optJSONObject("tracks");
            if (tracks != null) {
                Iterator<String> keys = tracks.keys();
                while (keys.hasNext() && BLOCKED_TRACKS.size() < MAX_TRACKS) {
                    String rawKey = keys.next();
                    String u = SoundCloudBookmarks.sanitizeText(rawKey, 128);
                    if (!u.isEmpty()) {
                        BLOCKED_TRACKS.put(u, SoundCloudBookmarks.sanitizeText(tracks.optString(rawKey, u), 64));
                    }
                }
            }
            JSONArray artists = obj.optJSONArray("artists");
            if (artists != null) {
                int lim = Math.min(artists.length(), MAX_ARTISTS);
                for (int i = 0; i < lim; i++) {
                    String norm = normalizeArtist(artists.optString(i, ""));
                    if (!norm.isEmpty()) BLOCKED_ARTISTS.add(norm);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void persistLocked() {
        try {
            JSONObject root = new JSONObject();
            JSONObject tracks = new JSONObject();
            for (Map.Entry<String, String> e : BLOCKED_TRACKS.entrySet()) {
                tracks.put(e.getKey(), e.getValue());
            }
            JSONArray artists = new JSONArray();
            for (String a : BLOCKED_ARTISTS) {
                artists.put(a);
            }
            root.put("tracks", tracks);
            root.put("artists", artists);
            SoundCloudSettings.putString(SoundCloudSettings.KEY_TRASH_BIN_STORE, root.toString());
        } catch (Throwable ignored) {
        }
    }

    private static void showToast(String msg) {
        try {
            Context ctx = SoundCloudSettings.getAppContext();
            if (ctx == null) return;
            Handler h = mainHandler;
            if (h == null) {
                h = new Handler(Looper.getMainLooper());
                mainHandler = h;
            }
            h.post(() -> {
                try { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {
        }
    }

    public static void resetForTesting() {
        synchronized (LOCK) {
            BLOCKED_TRACKS.clear();
            BLOCKED_ARTISTS.clear();
            loaded = false;
            consecutiveSkips = 0;
            lastSkipElapsedMs = 0L;
        }
    }
}
