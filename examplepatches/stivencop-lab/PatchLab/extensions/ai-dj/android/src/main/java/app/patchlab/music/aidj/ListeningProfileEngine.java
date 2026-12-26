package app.patchlab.music.aidj;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Dynamic, time-decayed persistent listening profile stored privately on-device.
 * Differentiates consolidated favorites, emerging tastes, forgotten throwbacks,
 * explicit exclusions, and listening time-of-day patterns.
 * Never treats a single skip as permanent rejection; exports only compact structured summaries to LLMs.
 */
public final class ListeningProfileEngine {

    private static final String PROFILE_FILE = "patchlab_aidj_profile_v2.json";
    private static final double HALF_LIFE_DAYS = 14.0;
    private static final int MAX_ARTISTS = 120;
    private static final int MAX_TRACKS = 250;

    public static final class ArtistStats {
        public String name;
        public double affinityScore;
        public int plays;
        public int completes;
        public int earlySkips;
        public long firstSeenMs;
        public long lastPlayedMs;

        public double decayedScore(long nowMs) {
            double days = Math.max(0.0, (nowMs - lastPlayedMs) / 86_400_000.0);
            double decay = Math.pow(0.5, days / HALF_LIFE_DAYS);
            return affinityScore * (0.35 + 0.65 * decay); // preserves consolidated baseline while weighting recency
        }
    }

    public static final class TrackStats {
        public String videoId;
        public String title;
        public String artist;
        public int plays;
        public double avgCompletion;
        public long firstSeenMs;
        public long lastPlayedMs;
        public boolean wasDiscovery;
        public boolean discoveryAccepted;
    }

    private final File storageFile;
    private final Map<String, ArtistStats> artists = new HashMap<>();
    private final Map<String, TrackStats> tracks = new HashMap<>();
    private final Set<String> excludedArtists = new HashSet<>();
    private final Set<String> excludedTracks = new HashSet<>();
    private final int[] hourBuckets = new int[4]; // morning, afternoon, evening, late_night

    public ListeningProfileEngine(Context ctx) {
        File dir = (ctx != null && ctx.getFilesDir() != null) ? ctx.getFilesDir() : new File("/tmp");
        this.storageFile = new File(dir, PROFILE_FILE);
        load();
    }

    public ListeningProfileEngine(File customFile) {
        this.storageFile = customFile;
        load();
    }

    public synchronized void recordListenOutcome(
            String videoId, String title, String artist,
            double completionRatio, boolean wasDiscovery
    ) {
        if (!DjSettings.isMemoryEnabled()) return;
        String cleanTitle = DjSecurity.sanitizeMetadata(title, 120);
        String cleanArtist = DjSecurity.sanitizeMetadata(artist, 100);
        if (cleanTitle.isEmpty()) return;

        long now = System.currentTimeMillis();
        double ratio = Math.max(0.0, Math.min(1.0, completionRatio));
        boolean completed = ratio >= 0.72;
        boolean earlySkip = ratio > 0.0 && ratio < 0.22;

        // Track stats
        String tKey = (videoId != null && !videoId.isEmpty()) ? videoId : (cleanTitle + "|" + cleanArtist).toLowerCase(Locale.ROOT);
        TrackStats ts = tracks.get(tKey);
        if (ts == null) {
            ts = new TrackStats();
            ts.videoId = videoId == null ? "" : videoId;
            ts.title = cleanTitle;
            ts.artist = cleanArtist;
            ts.firstSeenMs = now;
            tracks.put(tKey, ts);
        }
        ts.plays++;
        ts.avgCompletion = ((ts.avgCompletion * (ts.plays - 1)) + ratio) / ts.plays;
        ts.lastPlayedMs = now;
        if (wasDiscovery) {
            ts.wasDiscovery = true;
            if (completed) ts.discoveryAccepted = true;
        }

        // Artist stats (a single skip gives only a gentle -0.35 nudge, NEVER permanent ban)
        if (!cleanArtist.isEmpty()) {
            String aKey = cleanArtist.toLowerCase(Locale.ROOT);
            ArtistStats as = artists.get(aKey);
            if (as == null) {
                as = new ArtistStats();
                as.name = cleanArtist;
                as.firstSeenMs = now;
                artists.put(aKey, as);
            }
            as.plays++;
            as.lastPlayedMs = now;
            if (completed) {
                as.completes++;
                as.affinityScore += 2.0;
            } else if (earlySkip) {
                as.earlySkips++;
                as.affinityScore = Math.max(-3.0, as.affinityScore - 0.35);
            } else {
                as.affinityScore += 0.8;
            }
        }

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int b = (hour >= 5 && hour < 12) ? 0 : (hour < 18 ? 1 : (hour < 22 ? 2 : 3));
        hourBuckets[b]++;

        pruneIfNeeded();
        save();
    }

    public synchronized void recordExplicitPositive(String artist, String title) {
        if (artist == null || artist.trim().isEmpty()) return;
        String clean = DjSecurity.sanitizeMetadata(artist, 100);
        String key = clean.toLowerCase(Locale.ROOT);
        excludedArtists.remove(key);
        ArtistStats as = artists.get(key);
        long now = System.currentTimeMillis();
        if (as == null) {
            as = new ArtistStats();
            as.name = clean;
            as.firstSeenMs = now;
            artists.put(key, as);
        }
        as.affinityScore += 3.5;
        as.lastPlayedMs = now;
        save();
    }

    public synchronized void excludeArtist(String artist) {
        if (artist == null || artist.trim().isEmpty()) return;
        excludedArtists.add(DjSecurity.sanitizeMetadata(artist, 100).toLowerCase(Locale.ROOT));
        save();
    }

    public synchronized void excludeTrack(String videoId, String title, String artist) {
        if (videoId != null && !videoId.trim().isEmpty()) {
            excludedTracks.add(videoId.trim());
        } else if (title != null && !title.trim().isEmpty()) {
            excludedTracks.add((title.trim() + "|" + (artist == null ? "" : artist.trim())).toLowerCase(Locale.ROOT));
        }
        save();
    }

    public synchronized boolean isArtistExcluded(String artist) {
        return artist != null && excludedArtists.contains(artist.trim().toLowerCase(Locale.ROOT));
    }

    public synchronized boolean isTrackExcluded(String videoId, String title, String artist) {
        if (videoId != null && excludedTracks.contains(videoId.trim())) return true;
        if (title != null && excludedTracks.contains((title.trim() + "|" + (artist == null ? "" : artist.trim())).toLowerCase(Locale.ROOT))) {
            return true;
        }
        return isArtistExcluded(artist);
    }

    public synchronized List<String> getExcludedArtistsList() {
        List<String> list = new ArrayList<>(excludedArtists);
        Collections.sort(list);
        return list;
    }

    public synchronized void clearExclusions() {
        excludedArtists.clear();
        excludedTracks.clear();
        save();
    }

    public synchronized double getArtistAffinity(String artist) {
        if (artist == null || artist.isEmpty()) return 0.0;
        ArtistStats as = artists.get(artist.trim().toLowerCase(Locale.ROOT));
        return as == null ? 0.0 : as.decayedScore(System.currentTimeMillis());
    }

    public synchronized List<String> getTopArtists(int limit) {
        long now = System.currentTimeMillis();
        List<ArtistStats> list = new ArrayList<>();
        for (ArtistStats as : artists.values()) {
            if (!excludedArtists.contains(as.name.toLowerCase(Locale.ROOT)) && as.affinityScore > 0) {
                list.add(as);
            }
        }
        Collections.sort(list, (a, b) -> Double.compare(b.decayedScore(now), a.decayedScore(now)));
        List<String> out = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, list.size()); i++) out.add(list.get(i).name);
        return out;
    }

    public synchronized List<String> getEmergingArtists(int limit) {
        long now = System.currentTimeMillis();
        long sevenDaysAgo = now - 7L * 86_400_000L;
        List<ArtistStats> list = new ArrayList<>();
        for (ArtistStats as : artists.values()) {
            if (as.firstSeenMs >= sevenDaysAgo && as.affinityScore > 1.2 && !excludedArtists.contains(as.name.toLowerCase(Locale.ROOT))) {
                list.add(as);
            }
        }
        Collections.sort(list, (a, b) -> Double.compare(b.affinityScore, a.affinityScore));
        List<String> out = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, list.size()); i++) out.add(list.get(i).name);
        return out;
    }

    public synchronized List<TrackStats> getThrowbackTracks(int limit) {
        long now = System.currentTimeMillis();
        long tenDaysAgo = now - 10L * 86_400_000L;
        List<TrackStats> list = new ArrayList<>();
        for (TrackStats ts : tracks.values()) {
            if (ts.plays >= 2 && ts.avgCompletion >= 0.65 && ts.lastPlayedMs < tenDaysAgo
                    && !isTrackExcluded(ts.videoId, ts.title, ts.artist)) {
                list.add(ts);
            }
        }
        Collections.sort(list, Comparator.comparingInt((TrackStats t) -> t.plays).reversed());
        return list.subList(0, Math.min(limit, list.size()));
    }

    public synchronized List<TrackStats> getFavoriteTracks(int limit) {
        List<TrackStats> list = new ArrayList<>();
        for (TrackStats ts : tracks.values()) {
            if (ts.plays >= 1 && ts.avgCompletion >= 0.65 && !isTrackExcluded(ts.videoId, ts.title, ts.artist)) {
                list.add(ts);
            }
        }
        Collections.sort(list, (a, b) -> Double.compare(b.plays * b.avgCompletion, a.plays * a.avgCompletion));
        return list.subList(0, Math.min(limit, list.size()));
    }

    public synchronized boolean hasHeardTrack(String videoId, String title, String artist) {
        if (videoId != null && !videoId.isEmpty() && tracks.containsKey(videoId)) return true;
        String k = (title + "|" + (artist == null ? "" : artist)).toLowerCase(Locale.ROOT);
        return tracks.containsKey(k);
    }

    /**
     * Compact, token-efficient summary for LLM prompts (never sends raw full history).
     */
    public synchronized JSONObject buildCompactSummaryForLlm() {
        JSONObject o = new JSONObject();
        try {
            if (!DjSettings.isShareProfileWithLlm()) {
                o.put("profile_sharing", "disabled_by_user");
                return o;
            }
            o.put("top_artists", new JSONArray(getTopArtists(6)));
            o.put("emerging_artists", new JSONArray(getEmergingArtists(3)));
            o.put("excluded_artists", new JSONArray(getExcludedArtistsList().subList(0, Math.min(8, excludedArtists.size()))));
            o.put("known_tracks_count", tracks.size());
            o.put("known_artists_count", artists.size());
            int discAcc = 0;
            for (TrackStats ts : tracks.values()) if (ts.discoveryAccepted) discAcc++;
            o.put("accepted_discoveries", discAcc);
        } catch (Throwable ignored) {}
        return o;
    }

    public synchronized String buildHumanSummary() {
        List<String> top = getTopArtists(5);
        List<String> em = getEmergingArtists(3);
        return DjI18n.t("Artistas conocidos: ", "Known artists: ") + artists.size()
                + DjI18n.t(" · Canciones registradas: ", " · Recorded tracks: ") + tracks.size() + "\n"
                + DjI18n.t("Favoritos: ", "Favorites: ")
                + (top.isEmpty() ? DjI18n.t("(aprendiendo...)", "(learning...)") : String.join(", ", top)) + "\n"
                + DjI18n.t("Emergentes: ", "Emerging: ")
                + (em.isEmpty() ? DjI18n.t("(ninguno aún)", "(none yet)") : String.join(", ", em)) + "\n"
                + DjI18n.t("Artistas excluidos: ", "Excluded artists: ")
                + (excludedArtists.isEmpty() ? DjI18n.t("(ninguno)", "(none)") : String.join(", ", getExcludedArtistsList()));
    }

    public synchronized void resetProfile() {
        artists.clear();
        tracks.clear();
        excludedArtists.clear();
        excludedTracks.clear();
        for (int i = 0; i < 4; i++) hourBuckets[i] = 0;
        if (storageFile.exists()) storageFile.delete();
    }

    private void pruneIfNeeded() {
        long now = System.currentTimeMillis();
        if (artists.size() > MAX_ARTISTS) {
            List<Map.Entry<String, ArtistStats>> list = new ArrayList<>(artists.entrySet());
            list.sort((a, b) -> Double.compare(a.getValue().decayedScore(now), b.getValue().decayedScore(now)));
            for (int i = 0; i < list.size() - MAX_ARTISTS; i++) artists.remove(list.get(i).getKey());
        }
        if (tracks.size() > MAX_TRACKS) {
            List<Map.Entry<String, TrackStats>> list = new ArrayList<>(tracks.entrySet());
            list.sort(Comparator.comparingLong(e -> e.getValue().lastPlayedMs));
            for (int i = 0; i < list.size() - MAX_TRACKS; i++) tracks.remove(list.get(i).getKey());
        }
    }

    private synchronized void save() {
        try {
            JSONObject root = new JSONObject();
            JSONObject aObj = new JSONObject();
            for (Map.Entry<String, ArtistStats> e : artists.entrySet()) {
                ArtistStats s = e.getValue();
                aObj.put(e.getKey(), new JSONObject()
                        .put("n", s.name).put("s", s.affinityScore).put("p", s.plays)
                        .put("c", s.completes).put("k", s.earlySkips)
                        .put("f", s.firstSeenMs).put("l", s.lastPlayedMs));
            }
            JSONObject tObj = new JSONObject();
            for (Map.Entry<String, TrackStats> e : tracks.entrySet()) {
                TrackStats s = e.getValue();
                tObj.put(e.getKey(), new JSONObject()
                        .put("v", s.videoId).put("t", s.title).put("a", s.artist)
                        .put("p", s.plays).put("r", s.avgCompletion)
                        .put("f", s.firstSeenMs).put("l", s.lastPlayedMs)
                        .put("d", s.wasDiscovery).put("da", s.discoveryAccepted));
            }
            root.put("artists", aObj);
            root.put("tracks", tObj);
            root.put("ex_artists", new JSONArray(excludedArtists));
            root.put("ex_tracks", new JSONArray(excludedTracks));
            try (FileOutputStream fos = new FileOutputStream(storageFile)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {}
    }

    private synchronized void load() {
        if (!storageFile.isFile()) return;
        try (FileInputStream fis = new FileInputStream(storageFile)) {
            byte[] data = new byte[(int) Math.min(storageFile.length(), 1024 * 1024)];
            int read = fis.read(data);
            if (read <= 0) return;
            JSONObject root = new JSONObject(new String(data, 0, read, StandardCharsets.UTF_8));
            JSONObject aObj = root.optJSONObject("artists");
            if (aObj != null) {
                Iterator<String> it = aObj.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    JSONObject o = aObj.optJSONObject(k);
                    if (o == null) continue;
                    ArtistStats s = new ArtistStats();
                    s.name = o.optString("n", k);
                    s.affinityScore = o.optDouble("s", 0.0);
                    s.plays = o.optInt("p", 0);
                    s.completes = o.optInt("c", 0);
                    s.earlySkips = o.optInt("k", 0);
                    s.firstSeenMs = o.optLong("f", 0L);
                    s.lastPlayedMs = o.optLong("l", 0L);
                    artists.put(k, s);
                }
            }
            JSONObject tObj = root.optJSONObject("tracks");
            if (tObj != null) {
                Iterator<String> it = tObj.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    JSONObject o = tObj.optJSONObject(k);
                    if (o == null) continue;
                    TrackStats s = new TrackStats();
                    s.videoId = o.optString("v", "");
                    s.title = o.optString("t", "");
                    s.artist = o.optString("a", "");
                    s.plays = o.optInt("p", 0);
                    s.avgCompletion = o.optDouble("r", 0.0);
                    s.firstSeenMs = o.optLong("f", 0L);
                    s.lastPlayedMs = o.optLong("l", 0L);
                    s.wasDiscovery = o.optBoolean("d", false);
                    s.discoveryAccepted = o.optBoolean("da", false);
                    tracks.put(k, s);
                }
            }
            JSONArray ea = root.optJSONArray("ex_artists");
            if (ea != null) for (int i = 0; i < ea.length(); i++) excludedArtists.add(ea.optString(i));
            JSONArray et = root.optJSONArray("ex_tracks");
            if (et != null) for (int i = 0; i < et.length(); i++) excludedTracks.add(et.optString(i));
        } catch (Throwable ignored) {}
    }
}
