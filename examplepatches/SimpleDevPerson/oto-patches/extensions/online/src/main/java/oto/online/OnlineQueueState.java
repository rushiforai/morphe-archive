package oto.online;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONException;
import org.json.JSONObject;
import oto.catalog.OnlineSource;

public final class OnlineQueueState {
    private static volatile Context context;

    private OnlineQueueState() {}

    static void initialize(Context app) {
        context = app.getApplicationContext();
    }

    public static void capture(List<?> playing, List<?> original) {
        Context app = context;
        if (app == null) return;
        SharedPreferences store = preferences(app);
        Map<String, ?> previous = store.getAll();
        Map<String, String> queued = new HashMap<>();
        try {
            captureRows(playing, previous, queued);
            captureRows(original, previous, queued);
        } catch (ReflectiveOperationException | JSONException | RuntimeException error) {
            Log.w("OtoOnline", "Salvataggio dei brani YouTube Music: " + error.getClass().getSimpleName());
            return;
        }
        SharedPreferences.Editor edit = store.edit();
        for (String id : previous.keySet()) if (!queued.containsKey(id)) edit.remove(id);
        for (Map.Entry<String, String> entry : queued.entrySet()) {
            if (!entry.getValue().equals(previous.get(entry.getKey()))) edit.putString(entry.getKey(), entry.getValue());
        }
        edit.apply();
    }

    private static void captureRows(List<?> rows, Map<String, ?> previous, Map<String, String> queued)
            throws ReflectiveOperationException, JSONException {
        for (Object row : rows) {
            Object song = Model.SONG.invoke(row);
            long id = (long) Model.ID.invoke(song);
            if (!OnlineTrack.hasOnlineId(id)) continue;
            String key = Long.toString(id);
            if (queued.containsKey(key)) continue;
            String video = OnlineSource.videoId((String) Model.PATH.invoke(song));
            if (video == null) continue;
            OnlineTrack track = OnlineMetadata.cachedTrack(video);
            if (track == null) track = decode(id, previous.get(key));
            JSONObject item = new JSONObject()
                    .put("video", video)
                    .put("title", Model.TITLE.invoke(song))
                    .put("artist", Model.ARTIST.invoke(song))
                    .put("seconds", (long) Model.DURATION.invoke(song) / 1000)
                    .put("artwork", track == null ? "" : track.artwork);
            queued.put(key, item.toString());
        }
    }

    public static Map<?, ?> restore(List<? extends Number> playing, List<? extends Number> original, Map<?, ?> local) {
        Context app = context;
        if (app == null) return local;
        Set<Long> ids = new HashSet<>();
        addOnlineIds(ids, playing);
        addOnlineIds(ids, original);
        if (ids.isEmpty()) return local;
        String authority = OnlineSearch.authority(app);
        if (authority == null) return local;
        SharedPreferences store = preferences(app);
        Map<Object, Object> combined = new HashMap<>();
        combined.putAll(local);
        for (long id : ids) {
            OnlineTrack track = decode(id, store.getString(Long.toString(id), ""));
            if (track == null) continue;
            try {
                String video = track.youtubeUrl.substring(track.youtubeUrl.length() - 11);
                combined.put(id, OnlineSearch.modelTrack(track, video, authority));
            } catch (ReflectiveOperationException | RuntimeException error) {
                Log.w("OtoOnline", "Ripristino brano YouTube Music: " + error.getClass().getSimpleName());
            }
        }
        return combined;
    }

    static OnlineTrack track(String video) {
        Context app = context;
        if (app == null) return null;
        long id = OnlineTrack.stableId(video);
        return decode(id, preferences(app).getString(Long.toString(id), ""));
    }

    private static void addOnlineIds(Set<Long> ids, List<? extends Number> timeline) {
        for (Number entry : timeline) {
            long id = entry.longValue();
            if (OnlineTrack.hasOnlineId(id)) ids.add(OnlineTrack.baseId(id));
        }
    }

    private static OnlineTrack decode(long id, Object json) {
        if (!(json instanceof String) || ((String) json).isEmpty()) return null;
        try {
            JSONObject item = new JSONObject((String) json);
            String video = item.getString("video");
            if (!video.matches("[A-Za-z0-9_-]{11}") || OnlineTrack.stableId(video) != id) return null;
            return new OnlineTrack(item.getString("title"), item.getString("artist"), item.getLong("seconds"),
                    "https://www.youtube.com/watch?v=" + video, item.optString("artwork"));
        } catch (JSONException invalid) {
            return null;
        }
    }

    private static SharedPreferences preferences(Context app) {
        return app.getSharedPreferences("oto_online_queue", Context.MODE_PRIVATE);
    }

    private static final class Model {
        static final Method SONG, ID, PATH, TITLE, ARTIST, DURATION;

        static {
            try {
                Class<?> song = Class.forName("com.piyush.music.models.Song");
                SONG = Class.forName("com.piyush.music.models.QueueSong").getMethod("getSong");
                ID = song.getMethod("getId");
                PATH = song.getMethod("getPath");
                TITLE = song.getMethod("getTitle");
                ARTIST = song.getMethod("getDisplayArtistName");
                DURATION = song.getMethod("getDuration");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Modello della coda YouTube Music", error);
            }
        }
    }
}
