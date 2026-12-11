package oto.album;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;

final class TracklistCache {
    private static final long MAX_AGE = 30L * 24 * 60 * 60 * 1000;

    private TracklistCache() {}

    static List<Tracklist.CatalogTrack> read(SharedPreferences preferences, Tracklist.Credit album) {
        try {
            String saved = preferences.getString(key(album), null);
            if (saved == null) return Collections.emptyList();
            JSONArray value = new JSONArray(saved);
            long age = System.currentTimeMillis() - value.getLong(0);
            if (age < 0 || age > MAX_AGE) return Collections.emptyList();
            List<Tracklist.CatalogTrack> tracks = new ArrayList<>(value.length() - 1);
            for (int i = 1; i < value.length(); i++) {
                JSONArray track = value.getJSONArray(i);
                tracks.add(new Tracklist.CatalogTrack(track.getString(0), track.getString(1),
                        track.getInt(2), track.getInt(3), track.getLong(4)));
            }
            return tracks;
        } catch (JSONException | ClassCastException ignored) {
            return Collections.emptyList();
        }
    }

    static void write(SharedPreferences preferences, Tracklist.Credit album, List<Tracklist.CatalogTrack> tracks, int limit) {
        String key = key(album);
        JSONArray value = new JSONArray().put(System.currentTimeMillis());
        for (Tracklist.CatalogTrack track : tracks) {
            value.put(new JSONArray().put(track.title).put(track.artist).put(track.disc).put(track.number).put(track.duration));
        }
        Map<String, ?> entries = preferences.getAll();
        SharedPreferences.Editor editor = preferences.edit();
        if (!entries.containsKey(key) && entries.size() >= limit) {
            String oldest = null;
            long oldestTime = Long.MAX_VALUE;
            for (Map.Entry<String, ?> entry : entries.entrySet()) {
                long time = 0;
                try { time = new JSONArray((String) entry.getValue()).getLong(0); }
                catch (JSONException | ClassCastException ignored) {}
                if (time < oldestTime) {
                    oldest = entry.getKey();
                    oldestTime = time;
                }
            }
            if (oldest != null) editor.remove(oldest);
        }
        editor.putString(key, value.toString()).apply();
    }

    private static String key(Tracklist.Credit album) {
        return new JSONArray().put(album.title).put(album.artist).toString();
    }
}
