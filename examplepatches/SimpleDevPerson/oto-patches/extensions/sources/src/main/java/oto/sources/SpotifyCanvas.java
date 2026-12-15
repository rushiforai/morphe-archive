package oto.sources;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class SpotifyCanvas {
    private static final String ENDPOINT = "https://api-partner.spotify.com/pathfinder/v2/query";
    private static final String CANVAS = "575138ab27cd5c1b3e54da54d0a7cc8d85485402de26340c2145f0f6bb5e7a9f";
    private static final String[] SEARCH = {
            "0dff51c99e552b992377a2a6f40d213dc42b62db86ca0bcf16cf3934aec1aae6",
            "75bbf6bfcfdf85b8fc828417bfad92b7cd66bf7f556d85670f4da8292373ebec"
    };
    private static final int LIMIT = 384 * 1024;

    private SpotifyCanvas() {}

    static String find(SpotifyCredentials credentials, SourceCatalog.Track track, String spotify)
            throws IOException, JSONException {
        String id = CatalogLinks.spotifyTrackId(spotify);
        if (!spotify.isEmpty() && id.isEmpty()) return "";
        if (id.isEmpty()) {
            if (track.title.trim().isEmpty() || track.artist.trim().isEmpty()) return "";
            JSONObject variables = new JSONObject().put("searchTerm", track.query()).put("limit", 5)
                    .put("numberOfTopResults", 5).put("offset", 0);
            for (String hash : SEARCH) {
                id = matchingId(request(credentials, "searchDesktop", hash, variables), track);
                if (!id.isEmpty()) break;
            }
        }
        if (id.isEmpty()) return "";
        return canvasUrl(request(credentials, "canvas", CANVAS,
                new JSONObject().put("trackUri", "spotify:track:" + id)));
    }

    static String canvasUrl(JSONObject response) {
        JSONObject data = response.optJSONObject("data");
        JSONObject track = data == null ? null : data.optJSONObject("trackUnion");
        JSONObject canvas = track == null ? null : track.optJSONObject("canvas");
        return canvas == null ? "" : CatalogLinks.canvasVideo(canvas.optString("url"));
    }

    static String matchingId(JSONObject response, SourceCatalog.Track track) {
        JSONObject data = response.optJSONObject("data");
        if (data == null) return "";
        JSONObject search = data.optJSONObject("searchV2");
        if (search == null) search = data.optJSONObject("search");
        JSONObject tracks = search == null ? null : search.optJSONObject("tracks");
        JSONArray items = tracks == null ? null : tracks.optJSONArray("items");
        for (int i = 0; items != null && i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            JSONObject hit = item.optJSONObject("data");
            if (hit == null) hit = item.optJSONObject("track");
            if (hit == null) hit = item;
            String id = hit.optString("id");
            if (!CatalogLinks.isSpotifyId(id)) id = CatalogLinks.spotifyTrackId(hit.optString("uri"));
            if (id.isEmpty()) continue;
            JSONObject duration = hit.optJSONObject("trackDuration");
            long milliseconds = duration == null ? 0 : duration.optLong("totalMilliseconds");
            if (track.length > 0 && milliseconds <= 0) continue;
            String title = hit.optString("name");
            List<String> artists = artists(hit);
            if (CatalogLinks.matches(track.title, track.artist, track.length, title,
                    String.join(", ", artists), milliseconds)) return id;
            for (String artist : artists) {
                if (CatalogLinks.matches(track.title, track.artist, track.length, title, artist, milliseconds)) return id;
            }
        }
        return "";
    }

    private static List<String> artists(JSONObject track) {
        List<String> result = new ArrayList<>();
        JSONArray entries = track.optJSONArray("artists");
        JSONObject connection = track.optJSONObject("artists");
        if (entries == null && connection != null) {
            entries = connection.optJSONArray("items");
            if (entries == null) entries = connection.optJSONArray("edges");
        }
        for (int i = 0; entries != null && i < entries.length(); i++) {
            JSONObject entry = entries.optJSONObject(i);
            if (entry == null) continue;
            JSONObject artist = entry.optJSONObject("profile");
            if (artist == null) artist = entry.optJSONObject("node");
            if (artist == null) artist = entry;
            String name = artist.optString("name");
            if (!name.isEmpty()) result.add(name);
        }
        if (result.isEmpty() && !track.optString("artist").isEmpty()) result.add(track.optString("artist"));
        return result;
    }

    private static JSONObject request(SpotifyCredentials credentials, String operation, String hash, JSONObject variables)
            throws IOException, JSONException {
        if (Thread.currentThread().isInterrupted()) throw new IOException("Spotify request canceled");
        byte[] body = new JSONObject().put("operationName", operation).put("variables", variables)
                .put("extensions", new JSONObject().put("persistedQuery",
                        new JSONObject().put("version", 1).put("sha256Hash", hash)))
                .toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection connection = (HttpURLConnection) URI.create(ENDPOINT).toURL().openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(8000);
        connection.setDoOutput(true);
        connection.setRequestProperty("Authorization", "Bearer " + credentials.accessToken);
        connection.setRequestProperty("client-token", credentials.clientToken);
        connection.setRequestProperty("app-platform", "WebPlayer");
        connection.setRequestProperty("spotify-app-version", "1.2.57.183.g8c1b7eb0");
        connection.setRequestProperty("Origin", "https://open.spotify.com");
        connection.setRequestProperty("Referer", "https://open.spotify.com/");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setFixedLengthStreamingMode(body.length);
        try {
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            int status = connection.getResponseCode();
            if (status == 401 || status == 403) throw new TokenRejected();
            if (status != 200) throw new IOException("Spotify HTTP " + status);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream response = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int size; (size = input.read(buffer)) != -1; ) {
                    if (Thread.currentThread().isInterrupted()) throw new IOException("Spotify request canceled");
                    if (response.size() + size > LIMIT) throw new IOException("Spotify response too large");
                    response.write(buffer, 0, size);
                }
                return new JSONObject(new String(response.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }

    static final class TokenRejected extends IOException {}
}
