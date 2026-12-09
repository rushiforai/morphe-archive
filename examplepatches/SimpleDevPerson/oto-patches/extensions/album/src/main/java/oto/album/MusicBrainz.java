package oto.album;

import android.os.SystemClock;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class MusicBrainz {
    private static final String API = "https://musicbrainz.org/ws/2/release";
    private static final String AGENT = "OtoAlbumTracks/1.0 (https://github.com/SimpleDevPerson/oto-patches)";
    private static long nextRequest;

    private MusicBrainz() {}

    static List<Tracklist.CatalogTrack> find(String album, String artist, int year, int trackTotal,
            List<Tracklist.LocalTrack> local, BooleanSupplier canceled) throws IOException, JSONException, InterruptedException {
        String query = "release:" + phrase(album) + " AND artist:" + phrase(artist);
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
        JSONObject search = get(API + "/?fmt=json&limit=18&query=" + encoded, canceled);
        JSONArray results = search.optJSONArray("releases");
        if (results == null) return List.of();
        int discCount = local.stream().mapToInt(track -> track.disc).max().orElse(1);
        List<Release> choices = releases(results, new Tracklist.Credit(album, artist), year, trackTotal, Math.max(1, discCount));
        List<Tracklist.CatalogTrack> best = List.of();
        int bestOverlap = 0;
        for (int i = 0; i < Math.min(choices.size(), 3); i++) {
            if (canceled.getAsBoolean()) break;
            JSONObject detail;
            try {
                detail = get(API + "/" + choices.get(i).id + "?fmt=json&inc=recordings+artist-credits", canceled);
            } catch (HttpError error) {
                if (error.status == 404 || error.status == 410) continue;
                throw error;
            }
            List<Tracklist.CatalogTrack> tracks = tracks(detail, artist);
            int overlap = Tracklist.overlap(tracks, local);
            if (overlap > bestOverlap) {
                best = tracks;
                bestOverlap = overlap;
                if (overlap == local.size()) return best;
            }
        }
        return best;
    }

    private static List<Release> releases(JSONArray results, Tracklist.Credit wanted, int year, int trackTotal, int discCount) {
        List<Release> choices = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < results.length(); i++) {
            JSONObject candidate = results.optJSONObject(i);
            if (candidate == null) continue;
            Tracklist.Credit key = new Tracklist.Credit(candidate.optString("title"), credits(candidate));
            if (!key.equals(wanted)) continue;
            String id;
            try { id = UUID.fromString(candidate.optString("id")).toString(); }
            catch (IllegalArgumentException ignored) { continue; }
            if (!seen.add(id)) continue;
            int count = candidate.optInt("track-count");
            int priority = candidate.optString("status").equals("Official") ? 4 : 0;
            if (year > 0 && candidate.optString("date").startsWith(Integer.toString(year))) priority += 2;
            JSONArray media = candidate.optJSONArray("media");
            if (media != null && media.length() == discCount) priority += 3;
            if (trackTotal > 0 && count == trackTotal) priority += 8;
            choices.add(new Release(id, priority, count));
        }
        choices.sort(Comparator.comparingInt((Release release) -> -release.priority)
                .thenComparingInt(release -> release.tracks > 0 ? release.tracks : Integer.MAX_VALUE));
        return choices;
    }

    private static List<Tracklist.CatalogTrack> tracks(JSONObject release, String albumArtist) {
        List<Tracklist.CatalogTrack> tracks = new ArrayList<>();
        JSONArray discs = release.optJSONArray("media");
        if (discs == null) return tracks;
        for (int i = 0; i < discs.length(); i++) {
            JSONObject disc = discs.optJSONObject(i);
            if (disc == null) continue;
            JSONArray entries = disc.optJSONArray("tracks");
            if (entries == null) continue;
            for (int j = 0; j < entries.length(); j++) {
                JSONObject entry = entries.optJSONObject(j);
                if (entry == null) continue;
                JSONObject recording = entry.optJSONObject("recording");
                String title = entry.optString("title");
                if (title.isEmpty() && recording != null) title = recording.optString("title");
                if (title.isEmpty()) continue;
                String artist = credits(entry);
                if (artist.isEmpty() && recording != null) artist = credits(recording);
                if (artist.isEmpty()) artist = albumArtist;
                long duration = entry.optLong("length");
                if (duration <= 0 && recording != null) duration = recording.optLong("length");
                tracks.add(new Tracklist.CatalogTrack(title, artist, disc.optInt("position", i + 1),
                        entry.optInt("position", j + 1), duration));
            }
        }
        return tracks;
    }

    private static String credits(JSONObject item) {
        JSONArray credits = item.optJSONArray("artist-credit");
        if (credits == null) return "";
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < credits.length(); i++) {
            JSONObject credit = credits.optJSONObject(i);
            if (credit == null) continue;
            String name = credit.optString("name");
            JSONObject artist = credit.optJSONObject("artist");
            if (name.isEmpty() && artist != null) name = artist.optString("name");
            text.append(name).append(credit.optString("joinphrase"));
        }
        return text.toString();
    }

    private static String phrase(String input) {
        return '"' + input.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    private static JSONObject get(String address, BooleanSupplier canceled)
            throws IOException, JSONException, InterruptedException {
        for (int attempt = 0; ; attempt++) {
            if (canceled.getAsBoolean()) return new JSONObject();
            try {
                return request(address);
            } catch (HttpError error) {
                if (attempt > 0 || !error.temporary()) throw error;
            } catch (IOException error) {
                if (attempt > 0) throw error;
            }
        }
    }

    private static JSONObject request(String address) throws IOException, JSONException, InterruptedException {
        long delay = nextRequest - SystemClock.elapsedRealtime();
        if (delay > 0) Thread.sleep(delay);
        nextRequest = SystemClock.elapsedRealtime() + 1050;
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestProperty("User-Agent", AGENT);
        connection.setRequestProperty("Accept", "application/json");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(6000);
        try {
            int status = connection.getResponseCode();
            if (status != 200) {
                HttpError error = new HttpError(status);
                if (error.temporary()) {
                    int wait = 2;
                    try { wait = Math.max(wait, Integer.parseInt(connection.getHeaderField("Retry-After"))); }
                    catch (NumberFormatException ignored) {}
                    nextRequest = SystemClock.elapsedRealtime() + wait * 1000L;
                }
                throw error;
            }
            try (InputStream input = connection.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (bytes.size() + count > 2_000_000) throw new IOException("Risposta MusicBrainz troppo grande");
                    bytes.write(buffer, 0, count);
                }
                return new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }

    static final class HttpError extends IOException {
        final int status;

        HttpError(int status) { this.status = status; }

        boolean temporary() { return status == 408 || status == 429 || status >= 500 && status <= 504; }
    }

    private static final class Release {
        final String id;
        final int priority, tracks;

        Release(String id, int priority, int tracks) {
            this.id = id;
            this.priority = priority;
            this.tracks = tracks;
        }
    }
}
