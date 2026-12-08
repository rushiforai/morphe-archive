// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudListeningStats.java
// Java / Android API 26+ / 100% local on-device listening statistics (zero network upload)
// Inspired by Allvoid/arsound ListeningStats (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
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

    public static final class ArtistStat {
        public final String artist;
        public int plays;
        public long listenedMs;

        public ArtistStat(String artist, int plays, long listenedMs) {
            this.artist = artist;
            this.plays = plays;
            this.listenedMs = listenedMs;
        }
    }

    private static final Object LOCK = new Object();
    private static String activeUrn;
    private static String activeTitle;
    private static String activeArtist;
    private static String pendingMetadataLabel;
    private static String pendingMetadataArtist;
    private static long pendingMetadataAtMs;
    private static boolean playing;
    private static long segmentStartMs;
    private static long activeAccumulatedMs;
    private static boolean activeCountedPlay;
    private static int sessionTracks;
    private static long sessionMs;

    private SoundCloudListeningStats() {
    }

    private static long monotonicNowMs() {
        try {
            long e = SystemClock.elapsedRealtime();
            if (e > 0L) return e;
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    public static void onPlaybackItem(String urn, String title) {
        onPlaybackItemAt(urn, title, monotonicNowMs());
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
            activeArtist = null;
            if (title != null && !title.isEmpty()) {
                activeTitle = title;
                activeArtist = extractArtistFromLabel(title);
            } else if (pendingMetadataLabel != null && Math.abs(nowMs - pendingMetadataAtMs) <= 2_500L) {
                activeTitle = pendingMetadataLabel;
                activeArtist = pendingMetadataArtist;
                pendingMetadataLabel = null;
                pendingMetadataArtist = null;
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
        String cleanArtist = artist != null ? artist.trim() : "";
        String label = !cleanArtist.isEmpty()
                ? (cleanTitle + " — " + cleanArtist)
                : cleanTitle;
        synchronized (LOCK) {
            if (activeUrn != null) {
                activeTitle = label;
                if (!cleanArtist.isEmpty()) activeArtist = cleanArtist;
            } else {
                pendingMetadataLabel = label;
                pendingMetadataArtist = cleanArtist.isEmpty() ? null : cleanArtist;
                pendingMetadataAtMs = monotonicNowMs();
            }
        }
        if (!cleanArtist.isEmpty()) {
            SoundCloudPlaybackSpeed.onLiveTrackMetadata(cleanTitle, cleanArtist);
        }
    }

    /** Injection point at BaseExoPlayer$exoPlayerEventListener$1.onPlayerStateChanged(ZI)V. */
    public static void onPlayerState(boolean playWhenReady, int playbackState) {
        onPlayerStateAt(playWhenReady, playbackState, monotonicNowMs());
    }

    public static void onPlayerStateAt(boolean playWhenReady, int playbackState, long nowMs) {
        boolean nowPlaying = playWhenReady && playbackState == STATE_READY;
        SoundCloudEarHealthGuard.onPlaybackStateChanged(nowPlaying);
        if (!SoundCloudSettings.isActive("listening_stats")) return;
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
            String artist = activeArtist != null ? activeArtist : extractArtistFromLabel(activeTitle);
            persistListen(activeUrn, activeTitle, artist, activeAccumulatedMs, countedPlay);
        }
        activeUrn = null;
        activeTitle = null;
        activeArtist = null;
        activeAccumulatedMs = 0L;
        activeCountedPlay = false;
        playing = false;
        segmentStartMs = 0L;
    }

    private static void persistListen(String urn, String title, String artist, long listenedMs, boolean addPlay) {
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

        if (artist != null && !artist.trim().isEmpty()) {
            String cleanArtist = artist.trim();
            Map<String, ArtistStat> aMap = loadArtistMap();
            ArtistStat ae = aMap.get(cleanArtist);
            if (ae == null) {
                ae = new ArtistStat(cleanArtist, addPlay ? 1 : 0, listenedMs);
                aMap.put(cleanArtist, ae);
            } else {
                ae.listenedMs += listenedMs;
                if (addPlay) ae.plays++;
            }
            saveArtistMap(aMap);
        }

        try {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            if (hour >= 0 && hour < 24) {
                long[] hourly = loadHourlyBuckets();
                hourly[hour] += listenedMs;
                saveHourlyBuckets(hourly);
            }
        } catch (Throwable ignored) {
        }
    }

    public static long getTotalListenedMs() {
        synchronized (LOCK) {
            long live = playing && segmentStartMs > 0L
                    ? Math.max(0L, Math.min(monotonicNowMs() - segmentStartMs, 30 * 60_000L))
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

    public static List<ArtistStat> getTopArtists(int limit) {
        List<ArtistStat> list = new ArrayList<>(loadArtistMap().values());
        Collections.sort(list, (a, b) -> {
            int cmp = Long.compare(b.listenedMs, a.listenedMs);
            return cmp != 0 ? cmp : Integer.compare(b.plays, a.plays);
        });
        return list.size() > limit ? list.subList(0, limit) : list;
    }

    /** Returns peak local listening hour (0..23), or -1 if no hourly data recorded yet. */
    public static int getPeakHour() {
        long[] buckets = loadHourlyBuckets();
        int bestHour = -1;
        long bestMs = 0L;
        for (int h = 0; h < 24; h++) {
            if (buckets[h] > bestMs) {
                bestMs = buckets[h];
                bestHour = h;
            }
        }
        return bestHour;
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
            activeArtist = null;
            pendingMetadataLabel = null;
            pendingMetadataArtist = null;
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
        SoundCloudSettings.putString(SoundCloudSettings.KEY_STATS_TOP_ARTISTS_JSON, "[]");
        SoundCloudSettings.putString(SoundCloudSettings.KEY_STATS_HOURLY_JSON, "[]");
        SoundCloudSilenceSkipper.resetSilenceSavedStats();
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

    private static String extractArtistFromLabel(String label) {
        if (label == null) return null;
        int sep = label.lastIndexOf(" — ");
        if (sep > 0 && sep + 3 < label.length()) {
            String candidate = label.substring(sep + 3).trim();
            return candidate.isEmpty() ? null : candidate;
        }
        return null;
    }

    private static Map<String, ArtistStat> loadArtistMap() {
        Map<String, ArtistStat> out = new LinkedHashMap<>();
        String raw = SoundCloudSettings.getString(SoundCloudSettings.KEY_STATS_TOP_ARTISTS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String a = o.optString("a", "").trim();
                if (a.isEmpty()) continue;
                out.put(a, new ArtistStat(a, o.optInt("p", 0), o.optLong("m", 0L)));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveArtistMap(Map<String, ArtistStat> map) {
        List<ArtistStat> list = new ArrayList<>(map.values());
        Collections.sort(list, (a, b) -> Long.compare(b.listenedMs, a.listenedMs));
        JSONArray arr = new JSONArray();
        for (int i = 0; i < Math.min(MAX_STORED_TRACKS, list.size()); i++) {
            ArtistStat s = list.get(i);
            try {
                JSONObject o = new JSONObject();
                o.put("a", s.artist);
                o.put("p", s.plays);
                o.put("m", s.listenedMs);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        SoundCloudSettings.putString(SoundCloudSettings.KEY_STATS_TOP_ARTISTS_JSON, arr.toString());
    }

    private static long[] loadHourlyBuckets() {
        long[] out = new long[24];
        String raw = SoundCloudSettings.getString(SoundCloudSettings.KEY_STATS_HOURLY_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < Math.min(24, arr.length()); i++) {
                out[i] = Math.max(0L, arr.optLong(i, 0L));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveHourlyBuckets(long[] buckets) {
        JSONArray arr = new JSONArray();
        for (int i = 0; i < 24; i++) arr.put(buckets[i]);
        SoundCloudSettings.putString(SoundCloudSettings.KEY_STATS_HOURLY_JSON, arr.toString());
    }
}
