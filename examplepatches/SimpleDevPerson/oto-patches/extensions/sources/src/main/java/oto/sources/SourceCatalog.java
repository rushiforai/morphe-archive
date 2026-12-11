package oto.sources;

import android.os.SystemClock;
import android.util.LruCache;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import oto.catalog.MusicBrainzRequests;

final class SourceCatalog {
    static final String AURA_CANVAS = "https://canvas.auramusic.site/api/canvas";
    private static final String MUSICBRAINZ = "https://musicbrainz.org/ws/2/recording";
    private static final int MAX_RESPONSE = 384 * 1024;
    private static final long CACHE_MS = 15 * 60 * 1000;
    private static final LruCache<Track, SpotifyLink> SPOTIFY_LINKS = new LruCache<>(64);
    private static final LruCache<String, CanvasResult> CANVASES = new LruCache<>(64);

    static final class Track {
        final String title;
        final String artist;
        final String album;
        final String path;
        final long length;

        Track(String title, String artist, String album, String path, long length) {
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.path = path;
            this.length = length;
        }

        String query() { return (title + " " + artist).trim(); }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Track)) return false;
            Track track = (Track) other;
            return length == track.length && title.equals(track.title) && artist.equals(track.artist)
                    && album.equals(track.album) && path.equals(track.path);
        }

        @Override public int hashCode() {
            return java.util.Objects.hash(title, artist, album, path, length);
        }
    }

    private static final class CanvasResult {
        final String video;
        final long expiresAt;

        CanvasResult(String video) {
            this.video = video;
            expiresAt = SystemClock.elapsedRealtime() + (video.isEmpty() ? 60_000 : CACHE_MS);
        }
    }

    private static final class SpotifyLink {
        final String address;
        final long fetchedAt = SystemClock.elapsedRealtime();

        SpotifyLink(String address) {
            this.address = address;
        }
    }

    private SourceCatalog() {}

    // Called on the resolver's single background thread.
    static String resolveSpotify(Track track) throws IOException, JSONException {
        SpotifyLink cached = SPOTIFY_LINKS.get(track);
        if (cached != null && SystemClock.elapsedRealtime() - cached.fetchedAt < CACHE_MS) return cached.address;
        String result = "";
        if (!track.title.trim().isEmpty() && !track.artist.trim().isEmpty()) {
            String query = "recording:" + MusicBrainzRequests.phrase(track.title) + " AND artist:" + MusicBrainzRequests.phrase(track.artist);
            JSONArray entries = musicBrainz(MUSICBRAINZ + "?fmt=json&limit=18&query=" + CatalogLinks.encode(query))
                    .optJSONArray("recordings");
            Set<String> spotify = new LinkedHashSet<>();
            for (String id : candidates(entries, track)) {
                JSONArray relations = musicBrainz(MUSICBRAINZ + "/" + id + "?fmt=json&inc=url-rels")
                        .optJSONArray("relations");
                if (relations == null) continue;
                for (int i = 0; i < relations.length(); i++) {
                    JSONObject relation = relations.optJSONObject(i);
                    JSONObject url = relation == null ? null : relation.optJSONObject("url");
                    if (url == null || relation.optBoolean("ended")) continue;
                    addIfPresent(spotify, CatalogLinks.spotifyTrack(url.optString("resource")));
                }
            }
            result = unique(spotify);
        }
        SPOTIFY_LINKS.put(track, new SpotifyLink(result));
        return result;
    }

    static String canvas(String endpoint, String spotify) throws IOException, JSONException {
        String trackId = CatalogLinks.spotifyTrackId(spotify);
        return trackId.isEmpty() ? "" : requestCanvas(endpoint + "?trackId=" + trackId, trackId);
    }

    static String searchAuraCanvas(Track track) throws IOException, JSONException {
        if (track.title.trim().isEmpty() || track.artist.trim().isEmpty()) return "";
        String address = AURA_CANVAS + "?song=" + CatalogLinks.encode(track.title.trim())
                + "&artist=" + CatalogLinks.encode(track.artist.trim());
        if (!track.album.trim().isEmpty()) address += "&album=" + CatalogLinks.encode(track.album.trim());
        if (track.length > 0) address += "&durationMs=" + track.length;
        return requestCanvas(address, "");
    }

    private static String requestCanvas(String address, String trackId) throws IOException, JSONException {
        CanvasResult cached = CANVASES.get(address);
        if (cached != null && SystemClock.elapsedRealtime() < cached.expiresAt) return cached.video;
        String video = canvasResponse(json(address, true), trackId);
        CANVASES.put(address, new CanvasResult(video));
        return video;
    }

    static String canvasResponse(JSONObject response, String trackId) {
        if (trackId.isEmpty()) {
            trackId = response.optString("trackId");
            if (!CatalogLinks.isSpotifyId(trackId)
                    || !("spotify:track:" + trackId).equals(response.optString("trackUri"))) return "";
        }
        JSONObject data = response.optJSONObject("data");
        JSONArray canvases = data == null ? null : data.optJSONArray("canvasesList");
        if (canvases == null) return "";
        for (int i = 0; i < canvases.length(); i++) {
            JSONObject item = canvases.optJSONObject(i);
            if (item == null || !("spotify:track:" + trackId).equals(item.optString("trackUri"))) continue;
            String video = CatalogLinks.canvasVideo(item.optString("canvasUrl"));
            if (!video.isEmpty()) return video;
        }
        return "";
    }

    private static List<String> candidates(JSONArray entries, Track track) {
        List<String> best = new ArrayList<>();
        long bestDelta = Long.MAX_VALUE;
        for (int i = 0; entries != null && i < entries.length(); i++) {
            JSONObject entry = entries.optJSONObject(i);
            if (entry == null) continue;
            long length = entry.optLong("length");
            if (!CatalogLinks.matches(track.title, track.artist, track.length,
                    entry.optString("title"), MusicBrainzRequests.credits(entry), length)) continue;
            String id;
            try { id = UUID.fromString(entry.optString("id")).toString(); }
            catch (IllegalArgumentException error) { continue; }
            long delta = track.length > 0 && length > 0 ? Math.abs(track.length - length) : 5000;
            if (delta < bestDelta) {
                bestDelta = delta;
                best.clear();
            }
            if (delta == bestDelta && !best.contains(id)) best.add(id);
        }
        // An ambiguous recording should fall back to an explicit search on each service.
        return best.size() <= 2 ? best : Collections.emptyList();
    }

    private static void addIfPresent(Set<String> links, String link) {
        if (!link.isEmpty()) links.add(link);
    }

    private static String unique(Set<String> links) {
        return links.size() == 1 ? links.iterator().next() : "";
    }

    private static JSONObject musicBrainz(String url) throws IOException, JSONException {
        try {
            MusicBrainzRequests.awaitStart();
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IOException("Catalog request canceled", stopped);
        }
        return json(url);
    }

    private static JSONObject json(String address) throws IOException, JSONException {
        return json(address, false);
    }

    private static JSONObject json(String address, boolean allowNotFound) throws IOException, JSONException {
        if (Thread.currentThread().isInterrupted()) throw new IOException("Catalog request canceled");
        URI uri = CatalogLinks.https(address);
        if (uri == null) throw new IOException("HTTPS URL required");
        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "OtoTrackSources/1.0 (https://github.com/SimpleDevPerson/oto-patches)");
        try {
            int status = connection.getResponseCode();
            if (allowNotFound && status == HttpURLConnection.HTTP_NOT_FOUND) return new JSONObject();
            if (status != HttpURLConnection.HTTP_OK) throw new IOException("Catalog request failed: HTTP " + status);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int size; (size = input.read(buffer)) != -1; ) {
                    if (output.size() + size > MAX_RESPONSE) throw new IOException("Catalog response is too large");
                    output.write(buffer, 0, size);
                }
                return new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }
}
