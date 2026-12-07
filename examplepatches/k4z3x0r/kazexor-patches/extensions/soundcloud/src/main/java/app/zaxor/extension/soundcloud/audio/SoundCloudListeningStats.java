// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudListeningStats.java
// Java / Android API 26+ / 100% local on-device listening statistics (zero network upload)
// Inspired by Allvoid/arsound ListeningStats (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudListeningStats {

    public static final String KEY_TOTAL_MS = "sc_stats_total_ms";
    public static final String KEY_TOTAL_PLAYS = "sc_stats_total_plays";
    public static final String KEY_TOP_TRACKS_JSON = "sc_stats_top_tracks";
    public static final long PLAY_THRESHOLD_MS = 20_000L;
    private static final int STATE_READY = 3;
    private static final int STATE_ENDED = 4;
    private static final int MAX_STORED_TRACKS = 40;

    public static final class TrackStat {
        public final String urn;
        public String title;
        public int plays;
        public long listenedMs;

        public TrackStat(String urn, String title, int plays, long listenedMs) {
            this.urn = urn;
            this.title = title;
            this.plays = plays;
            this.listenedMs = listenedMs;
        }
    }

    private static final Object LOCK = new Object();
    private static String activeUrn;
    private static String activeTitle;
    private static String pendingMetadataLabel;
    private static long pendingMetadataAtMs;
    private static boolean playing;
    private static long segmentStartMs;
    private static long activeAccumulatedMs;
    private static boolean activeCountedPlay;
    private static int sessionTracks;
    private static long sessionMs;

    private SoundCloudListeningStats() {
    }

    public static void onPlaybackItem(String urn, String title) {
        onPlaybackItemAt(urn, title, System.currentTimeMillis());
    }

    public static void onPlaybackItemAt(String urn, String title, long nowMs) {
        if (!SoundCloudSettings.isActive("listening_stats")) return;
        if (urn == null || !urn.contains(":tracks:")) return;
        synchronized (LOCK) {
            if (urn.equals(activeUrn)) {
                if (title != null && !title.isEmpty()) activeTitle = title;
                return;
            }
            flushActiveLocked(nowMs);
            activeUrn = urn;
            if (title != null && !title.isEmpty()) {
                activeTitle = title;
            } else if (pendingMetadataLabel != null && Math.abs(nowMs - pendingMetadataAtMs) <= 2_500L) {
                activeTitle = pendingMetadataLabel;
                pendingMetadataLabel = null;
            } else {
                activeTitle = shortUrnLabel(urn);
            }
            activeAccumulatedMs = 0L;
            activeCountedPlay = false;
            playing = true;
            segmentStartMs = nowMs;
            sessionTracks++;
        }
    }

    /** Updates the active track label when {@code MediaService} publishes real {@code MediaMetadataCompat}. */
    public static void updateActiveTrackMetadata(String title, String artist) {
        if (title == null || title.trim().isEmpty()) return;
        String cleanTitle = title.trim();
        String label = (artist != null && !artist.trim().isEmpty())
                ? (cleanTitle + " — " + artist.trim())
                : cleanTitle;
        synchronized (LOCK) {
            if (activeUrn != null) {
                activeTitle = label;
            } else {
                pendingMetadataLabel = label;
                pendingMetadataAtMs = System.currentTimeMillis();
            }
        }
    }

    /** Injection point at BaseExoPlayer$exoPlayerEventListener$1.onPlayerStateChanged(ZI)V. */
    public static void onPlayerState(boolean playWhenReady, int playbackState) {
        onPlayerStateAt(playWhenReady, playbackState, System.currentTimeMillis());
    }

    public static void onPlayerStateAt(boolean playWhenReady, int playbackState, long nowMs) {
        if (!SoundCloudSettings.isActive("listening_stats")) return;
        boolean nowPlaying = playWhenReady && playbackState == STATE_READY;
        synchronized (LOCK) {
            if (activeUrn == null) return;
            if (playing && !nowPlaying) {
                accumulateLocked(nowMs);
                playing = false;
            } else if (!playing && nowPlaying) {
                segmentStartMs = nowMs;
                playing = true;
            }
            if (playbackState == STATE_ENDED) {
                flushActiveLocked(nowMs);
            }
        }
    }

    private static void accumulateLocked(long nowMs) {
        if (!playing || segmentStartMs <= 0L) return;
        long delta = Math.max(0L, Math.min(nowMs - segmentStartMs, 30 * 60_000L));
        activeAccumulatedMs += delta;
        sessionMs += delta;
        segmentStartMs = nowMs;
    }

    private static void flushActiveLocked(long nowMs) {
        if (activeUrn == null) return;
        if (playing) accumulateLocked(nowMs);
        if (activeAccumulatedMs >= 1000L) {
            boolean countedPlay = !activeCountedPlay && activeAccumulatedMs >= PLAY_THRESHOLD_MS;
            if (countedPlay) activeCountedPlay = true;
            persistListen(activeUrn, activeTitle, activeAccumulatedMs, countedPlay);
        }
        activeUrn = null;
        activeTitle = null;
        activeAccumulatedMs = 0L;
        activeCountedPlay = false;
        playing = false;
        segmentStartMs = 0L;
    }

    private static void persistListen(String urn, String title, long listenedMs, boolean addPlay) {
        long totalMs = SoundCloudSettings.getLong(KEY_TOTAL_MS, 0L) + listenedMs;
        int totalPlays = SoundCloudSettings.getInt(KEY_TOTAL_PLAYS, 0) + (addPlay ? 1 : 0);
        SoundCloudSettings.putLong(KEY_TOTAL_MS, totalMs);
        SoundCloudSettings.putInt(KEY_TOTAL_PLAYS, totalPlays);

        Map<String, TrackStat> map = loadTrackMap();
        TrackStat existing = map.get(urn);
        if (existing == null) {
            existing = new TrackStat(urn, title, addPlay ? 1 : 0, listenedMs);
            map.put(urn, existing);
        } else {
            if (title != null && !title.isEmpty() && !title.startsWith("Track #")) {
                existing.title = title;
            }
            existing.listenedMs += listenedMs;
            if (addPlay) existing.plays++;
        }
        saveTrackMap(map);
    }

    public static long getTotalListenedMs() {
        synchronized (LOCK) {
            long live = playing && segmentStartMs > 0L
                    ? Math.max(0L, Math.min(System.currentTimeMillis() - segmentStartMs, 30 * 60_000L))
                    : 0L;
            return SoundCloudSettings.getLong(KEY_TOTAL_MS, 0L) + activeAccumulatedMs + live;
        }
    }

    public static int getTotalPlays() {
        return SoundCloudSettings.getInt(KEY_TOTAL_PLAYS, 0);
    }

    public static int getSessionTrackCount() {
        return sessionTracks;
    }

    public static List<TrackStat> getTopTracks(int limit) {
        List<TrackStat> list = new ArrayList<>(loadTrackMap().values());
        Collections.sort(list, (a, b) -> {
            int cmp = Integer.compare(b.plays, a.plays);
            return cmp != 0 ? cmp : Long.compare(b.listenedMs, a.listenedMs);
        });
        return list.size() > limit ? list.subList(0, limit) : list;
    }

    public static String formatDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long hours = totalSec / 3600L;
        long mins = (totalSec % 3600L) / 60L;
        long secs = totalSec % 60L;
        if (hours > 0) return String.format(Locale.ROOT, "%dh %02dm", hours, mins);
        if (mins > 0) return String.format(Locale.ROOT, "%dm %02ds", mins, secs);
        return secs + "s";
    }

    public static void clearAll() {
        synchronized (LOCK) {
            activeUrn = null;
            activeTitle = null;
            activeAccumulatedMs = 0L;
            activeCountedPlay = false;
            playing = false;
            segmentStartMs = 0L;
            sessionTracks = 0;
            sessionMs = 0L;
        }
        SoundCloudSettings.putLong(KEY_TOTAL_MS, 0L);
        SoundCloudSettings.putInt(KEY_TOTAL_PLAYS, 0);
        SoundCloudSettings.putString(KEY_TOP_TRACKS_JSON, "[]");
    }

    private static Map<String, TrackStat> loadTrackMap() {
        Map<String, TrackStat> out = new LinkedHashMap<>();
        String raw = SoundCloudSettings.getString(KEY_TOP_TRACKS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String urn = o.optString("u", "");
                if (urn.isEmpty()) continue;
                out.put(urn, new TrackStat(
                        urn,
                        o.optString("t", shortUrnLabel(urn)),
                        o.optInt("p", 0),
                        o.optLong("m", 0L)
                ));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveTrackMap(Map<String, TrackStat> map) {
        List<TrackStat> list = new ArrayList<>(map.values());
        Collections.sort(list, (a, b) -> Long.compare(b.listenedMs, a.listenedMs));
        JSONArray arr = new JSONArray();
        for (int i = 0; i < Math.min(MAX_STORED_TRACKS, list.size()); i++) {
            TrackStat s = list.get(i);
            try {
                JSONObject o = new JSONObject();
                o.put("u", s.urn);
                o.put("t", s.title);
                o.put("p", s.plays);
                o.put("m", s.listenedMs);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        SoundCloudSettings.putString(KEY_TOP_TRACKS_JSON, arr.toString());
    }

    private static String shortUrnLabel(String urn) {
        int idx = urn.lastIndexOf(':');
        return idx >= 0 && idx + 1 < urn.length() ? "Track #" + urn.substring(idx + 1) : urn;
    }
}
