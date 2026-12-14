package oto.online;

import android.net.Uri;
import android.os.Looper;
import android.os.SystemClock;
import android.util.LruCache;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import org.json.JSONArray;
import oto.catalog.TrackText;
import oto.catalog.OnlineSource;
import org.json.JSONException;
import org.json.JSONObject;

public final class OnlineMetadata {
    private static final LruCache<String, OnlineTrack> TRACKS = new LruCache<>(128);
    private static final LruCache<String, byte[]> IMAGES = new LruCache<>(8 * 1024 * 1024) {
        @Override protected int sizeOf(String key, byte[] value) { return value.length; }
    };
    private static final LruCache<String, Lyrics> LYRICS = new LruCache<>(48);
    private static final int MAX_IMAGE = 2 * 1024 * 1024;
    private static final String AGENT = "OtoTrackSources/1.0 (https://github.com/SimpleDevPerson/oto-patches)";

    private OnlineMetadata() {}

    static void remember(String video, OnlineTrack track) { TRACKS.put(video, track); }

    static OnlineTrack cachedTrack(String video) { return TRACKS.get(video); }

    public static InputStream artwork(String path) {
        OnlineTrack track = track(path);
        if (track == null || track.artwork.isEmpty()) return null;
        byte[] cached = IMAGES.get(track.artwork);
        if (cached != null) return new ByteArrayInputStream(cached);
        try {
            URI uri = URI.create(track.artwork);
            if (!"https".equals(uri.getScheme()) || uri.getUserInfo() != null || !imageHost(uri.getHost())) return null;
            String fullSize = OnlineArtwork.fullSize(uri);
            cached = downloadImage(fullSize);
            if (cached == null && !fullSize.equals(track.artwork)) cached = downloadImage(track.artwork);
            if (cached == null) return null;
            IMAGES.put(track.artwork, cached);
            return new ByteArrayInputStream(cached);
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    private static byte[] downloadImage(String address) {
        try {
            HttpURLConnection connection = connect(address);
            try {
                if (connection.getResponseCode() != 200) return null;
                try (InputStream input = connection.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[8192];
                    for (int count; (count = input.read(buffer)) != -1;) {
                        if (bytes.size() + count > MAX_IMAGE) return null;
                        bytes.write(buffer, 0, count);
                    }
                    return bytes.size() == 0 ? null : bytes.toByteArray();
                }
            } finally {
                connection.disconnect();
            }
        } catch (IOException error) {
            return null;
        }
    }

    public static String lyrics(String path) {
        OnlineTrack track = track(path);
        if (track == null) return "";
        Lyrics cached = LYRICS.get(track.youtubeUrl);
        long now = SystemClock.elapsedRealtime();
        if (cached != null && cached.expires > now) return cached.text;
        if (Looper.getMainLooper().isCurrentThread()) return "";
        try {
            String artist = track.artist.replaceFirst("(?i)\\s+-\\s+topic$", "");
            Uri.Builder base = Uri.parse("https://lrclib.net/api/search").buildUpon()
                    .appendQueryParameter("track_name", track.title).appendQueryParameter("artist_name", artist);
            HttpURLConnection connection = connect(base.build().toString());
            try {
                if (connection.getResponseCode() != 200) return "";
                JSONArray results = new JSONArray(YouTubeMusic.read(connection.getInputStream()));
                String text = selectLyrics(results, track, artist);
                LYRICS.put(track.youtubeUrl, new Lyrics(text, now + (text.isEmpty() ? 5 : 60) * 60 * 1000));
                return text;
            } finally {
                connection.disconnect();
            }
        } catch (IOException | JSONException error) {
            return "";
        }
    }

    private static String selectLyrics(JSONArray results, OnlineTrack track, String artist) {
        String titleKey = TrackText.key(track.title);
        String artistKey = TrackText.key(artist);
        String chosen = "";
        double best = Double.POSITIVE_INFINITY;
        for (int i = 0; i < results.length(); i++) {
            JSONObject row = results.optJSONObject(i);
            if (row == null || row.optBoolean("instrumental") || !titleKey.equals(TrackText.key(row.optString("trackName")))
                    || !artistKey.equals(TrackText.key(row.optString("artistName")))) continue;
            double delta = Math.abs(row.optDouble("duration") - track.seconds);
            if (!(delta <= 4)) continue;
            String synced = row.isNull("syncedLyrics") ? "" : row.optString("syncedLyrics");
            String plain = row.isNull("plainLyrics") ? "" : row.optString("plainLyrics");
            String text = synced.trim().isEmpty() ? plain : synced;
            double rank = delta + (synced.trim().isEmpty() ? 5 : 0);
            if (!text.trim().isEmpty() && rank < best) {
                best = rank;
                chosen = text;
            }
        }
        return chosen;
    }

    private static OnlineTrack track(String path) {
        String id = OnlineSource.videoId(path);
        if (id == null) return null;
        OnlineTrack track = TRACKS.get(id);
        return track == null ? OnlineQueueState.track(id) : track;
    }

    private static boolean imageHost(String host) {
        return host != null && (host.endsWith(".googleusercontent.com") || host.endsWith(".ggpht.com")
                || host.endsWith(".ytimg.com"));
    }

    private static HttpURLConnection connect(String address) throws IOException {
        HttpURLConnection connection = YouTubeMusic.connect(address);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("User-Agent", AGENT);
        return connection;
    }

    private static final class Lyrics {
        final String text;
        final long expires;

        Lyrics(String text, long expires) {
            this.text = text;
            this.expires = expires;
        }
    }
}
