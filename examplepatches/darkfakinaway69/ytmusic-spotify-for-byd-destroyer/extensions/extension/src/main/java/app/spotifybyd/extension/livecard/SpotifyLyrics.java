package app.spotifybyd.extension.livecard;

import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Spotify's own lyrics on the Live card (Spotify 9.2 and 8.9, "Live card: Now playing support"). Runs in Spotify.
 * <p>
 * Once Maps has connected, the lyrics of the song Spotify plays are asked from Spotify's own lyrics service, the one
 * its lyrics screen uses (color-lyrics, with Spotify's own sign-in), and put with the line being sung into the extras
 * of Spotify's media session, under the same keys the patched YouTube Music uses, where Maps reads them.
 * <p>
 * The patch provides: Spotify's media session (its setMetadata and setExtras calls go through here; setExtras keeps
 * these keys), Spotify's app component ({@link #component}), and {@link #createService} to make the lyrics service
 * the way Spotify does. Response classes are read by their types (com.spotify.lyrics...LyricsV3Response, in 8.9
 * LyricsResponse: a list of lines, each with its start in ms and its words).
 * <p>
 * Logcat tag: {@code MapsNowPlaying}.
 */
@SuppressWarnings("unused")
public final class SpotifyLyrics {
    private static final String TAG = "MapsNowPlaying";

    // The keys and values of the Maps patches' YouTubeMusicSupport: Maps' Live card reads them, so they keep their
    // app.mapsvoice names.
    private static final String KEY_STATE = "app.mapsvoice.nowplaying.LYRICS_STATE";
    private static final String KEY_LINE = "app.mapsvoice.nowplaying.LYRICS_LINE";
    private static final String KEY_TITLE = "app.mapsvoice.nowplaying.TITLE";
    private static final String KEY_ARTIST = "app.mapsvoice.nowplaying.ARTIST";
    private static final String KEY_LINES = "app.mapsvoice.nowplaying.LYRICS_LINES";
    private static final String KEY_TIMES = "app.mapsvoice.nowplaying.LYRICS_TIMES";
    private static final String KEY_LYRICS_ID = "app.mapsvoice.nowplaying.LYRICS_ID";
    private static final String KEY_INDEX = "app.mapsvoice.nowplaying.LYRICS_INDEX";
    private static final String[] KEYS = {KEY_STATE, KEY_LINE, KEY_TITLE, KEY_ARTIST, KEY_LINES, KEY_TIMES,
            KEY_LYRICS_ID, KEY_INDEX};
    private static final String LOADING = "loading", NONE = "none", UNSYNCED = "unsynced", SYNCED = "synced";

    private static final String TRACK = "spotify:track:";
    private static final long MIN_MS = 50, SLOW_MS = 1000, RETRY_MS = 30_000;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MapsLyrics");
        t.setDaemon(true);
        return t;
    });

    private static volatile Object component;
    private static Object service;
    private static Method lyricsCall;

    private static volatile boolean running;
    private static volatile MediaSession session;
    private static String title, artist;

    /** The song (track id) the lyrics are for, and its lyrics. Main thread. */
    private static String trackId, lyricsTrack;
    private static String state = NONE;
    private static String[] lines;
    private static long[] times;
    private static int lyricsCount, lastIndex = -2;
    private static String lastState, lastLine;
    private static long failedAt;

    private SpotifyLyrics() {
    }

    // Provided by the patch.

    /**
     * Injection point: the end of the constructor of Spotify's app component (its dependency graph), made when Spotify
     * starts. It provides the Retrofit of Spotify's web services.
     */
    public static void component(Object c) {
        if (c != null) component = c;
    }

    /** Makes Spotify's lyrics service from its app [component]; the patch replaces this method's body. */
    public static Object createService(Object component) {
        return null;
    }

    /** Injection point: replaces Spotify's MediaSession.setMetadata calls. */
    public static void setMetadata(MediaSession s, MediaMetadata metadata) {
        s.setMetadata(metadata);
        try {
            session = s;
            if (metadata == null) return;
            String id = metadata.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
            final String track = id != null && id.startsWith(TRACK) ? id.substring(TRACK.length()) : null;
            final String songTitle = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
            final String songArtist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
            main.post(() -> {
                title = songTitle;
                artist = songArtist;
                if (!Objects.equals(track, trackId)) {
                    trackId = track;
                    if (running) load();
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "Spotify lyrics: metadata", t);
        }
    }

    /** Injection point: replaces Spotify's MediaSession.setExtras calls; keeps the lyrics keys for Maps. */
    public static void setExtras(MediaSession s, Bundle extras) {
        try {
            session = s;
            Bundle current = s.getController().getExtras();
            if (running && current != null && current.containsKey(KEY_STATE)) {
                Bundle merged = extras == null ? new Bundle() : new Bundle(extras);
                for (String key : KEYS) {
                    if (current.containsKey(key) && !merged.containsKey(key)) merged.putAll(pick(current, key));
                }
                extras = merged;
            }
        } catch (Throwable t) {
            Log.w(TAG, "Spotify lyrics: extras", t);
        }
        s.setExtras(extras);
    }

    private static Bundle pick(Bundle from, String key) {
        Bundle one = new Bundle();
        Object value = from.get(key);
        if (value instanceof String) one.putString(key, (String) value);
        else if (value instanceof String[]) one.putStringArray(key, (String[]) value);
        else if (value instanceof long[]) one.putLongArray(key, (long[]) value);
        else if (value instanceof Integer) one.putInt(key, (Integer) value);
        return one;
    }

    /** Called when Maps connects to Spotify's player (SpotifySupport) or Music widgets start: lyrics from now on. */
    public static void start() {
        if (running) return;
        running = true;
        main.post(() -> {
            Log.i(TAG, "Spotify lyrics: on for Maps");
            load();
            tick();
        });
    }

    // Lookup.

    /** Looks up the lyrics of the song playing (main thread). */
    private static void load() {
        final String track = trackId;
        lines = null;
        times = null;
        lyricsTrack = null;
        if (track == null) {
            state = NONE;
            return;
        }
        state = LOADING;
        failedAt = 0;
        worker.execute(() -> {
            String[] foundLines = null;
            long[] foundTimes = null;
            boolean ok = false;
            try {
                Object response = fetch(track);
                Object[] parsed = parse(response);
                if (parsed != null) {
                    foundLines = (String[]) parsed[0];
                    foundTimes = (long[]) parsed[1];
                }
                ok = true;
                Log.i(TAG, "Spotify lyrics: " + (foundLines == null ? "none for this song"
                        : foundLines.length + " lines" + (synced(foundTimes) ? ", timed" : "")));
            } catch (Throwable t) {
                Log.w(TAG, "Spotify lyrics: lookup failed (" + describe(t) + ")");
            }
            final String[] l = foundLines;
            final long[] tm = foundTimes;
            final boolean success = ok;
            main.post(() -> {
                if (!Objects.equals(track, trackId)) return;   // another song since
                if (!success) {
                    state = NONE;
                    failedAt = SystemClock.uptimeMillis();
                    return;
                }
                lines = l;
                times = tm;
                lyricsTrack = track;
                lyricsCount++;
                state = l == null ? NONE : synced(tm) ? SYNCED : UNSYNCED;
            });
        });
    }

    private static boolean synced(long[] t) {
        if (t == null) return false;
        for (long v : t) if (v > 0) return true;
        return false;
    }

    /** Spotify's lyrics response for the track (worker thread). */
    private static Object fetch(String track) throws Exception {
        if (service == null) {
            Object c = component;
            if (c == null) throw new IllegalStateException("Spotify's web services aren't ready yet");
            service = createService(c);
            if (service == null) throw new IllegalStateException("no lyrics service");
            for (Class<?> type : service.getClass().getInterfaces()) {
                for (Method m : type.getMethods()) {
                    if (arguments(m, "") != null) lyricsCall = m;
                }
            }
            if (lyricsCall == null) throw new IllegalStateException("no lyrics call");
        }
        Object single = lyricsCall.invoke(service, arguments(lyricsCall, track));
        if (single == null) return null;
        return single.getClass().getMethod("blockingGet").invoke(single);
    }

    /** What Spotify's lyrics call is given for the track, or null when it isn't that call. */
    private static Object[] arguments(Method call, String track) {
        String language = Locale.getDefault().getLanguage();
        Class<?>[] p = call.getParameterTypes();
        // 9.2: track, vocal removal, language, preview, syllables.
        if (Arrays.equals(p, new Class<?>[]{String.class, boolean.class, String.class, boolean.class, Boolean.class})) {
            return new Object[]{track, false, language, false, null};
        }
        // 8.9: track, vocal removal, syllables, language, preview.
        if (Arrays.equals(p, new Class<?>[]{String.class, boolean.class, boolean.class, String.class, boolean.class})) {
            return new Object[]{track, false, false, language, false};
        }
        return null;
    }

    /** [lines, times] from Spotify's LyricsWrapperResponse (8.9: ColorLyricsResponse), or null (no lyrics). */
    private static Object[] parse(Object wrapper) throws Exception {
        if (wrapper == null) return null;
        Object v3 = fieldOfType(wrapper, "LyricsV3Response");
        if (v3 == null) v3 = fieldOfType(wrapper, "LyricsResponse");
        if (v3 == null) return null;
        List<?> list = null;
        for (Field f : fields(v3.getClass())) {
            if (List.class.isAssignableFrom(f.getType())) {
                Object value = f.get(v3);
                if (value instanceof List && !((List<?>) value).isEmpty()
                        && ((List<?>) value).get(0).getClass().getName().endsWith("$LyricsLine")) {
                    list = (List<?>) value;
                    break;
                }
            }
        }
        if (list == null || list.isEmpty()) return null;
        String[] text = new String[list.size()];
        long[] start = new long[list.size()];
        for (int i = 0; i < text.length; i++) {
            Object line = list.get(i);
            String words = null;
            long ms = -1;
            for (Field f : fields(line.getClass())) {
                if (f.getType() == String.class && words == null) words = (String) f.get(line);
                else if (f.getType() == long.class && ms < 0) ms = f.getLong(line);
            }
            text[i] = words == null ? "" : words.trim();
            start[i] = ms;
        }
        return new Object[]{text, start};
    }

    private static Object fieldOfType(Object from, String simpleName) throws Exception {
        for (Field f : fields(from.getClass())) {
            if (f.getType().getName().endsWith("." + simpleName)) return f.get(from);
        }
        return null;
    }

    private static java.util.ArrayList<Field> fields(Class<?> type) {
        java.util.ArrayList<Field> found = new java.util.ArrayList<>();
        for (Field f : type.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            found.add(f);
        }
        return found;
    }

    // Into the session's extras.

    private static void tick() {
        long next = SLOW_MS;
        try {
            next = publish();
        } catch (Throwable t) {
            Log.w(TAG, "Spotify lyrics: publish", t);
        }
        main.postDelayed(SpotifyLyrics::tick, next);
    }

    private static long publish() {
        MediaSession s = session;
        if (s == null) return SLOW_MS;
        if (NONE.equals(state) && failedAt != 0 && SystemClock.uptimeMillis() - failedAt > RETRY_MS) load();

        PlaybackState playback = s.getController().getPlaybackState();
        boolean playing = playback != null && playback.getState() == PlaybackState.STATE_PLAYING;
        long pos = position(playback);
        int index = SYNCED.equals(state) ? indexAt(pos) : -1;
        long next = playing && SYNCED.equals(state) ? whenNext(index, pos) : SLOW_MS;
        String line = index >= 0 && lines != null ? lines[index] : SYNCED.equals(state) ? "" : null;

        Bundle current = s.getController().getExtras();
        boolean ours = current != null && current.containsKey(KEY_STATE);
        String id = lines == null ? null : lyricsTrack + ":" + lyricsCount;
        if (ours && state.equals(lastState) && Objects.equals(line, lastLine) && index == lastIndex
                && Objects.equals(current.getString(KEY_LYRICS_ID), id)) {
            return next;
        }
        Bundle extras = current == null ? new Bundle() : new Bundle(current);
        extras.putString(KEY_STATE, state);
        extras.putString(KEY_LINE, line);
        extras.putString(KEY_TITLE, title);
        extras.putString(KEY_ARTIST, artist);
        extras.putStringArray(KEY_LINES, lines);
        extras.putLongArray(KEY_TIMES, times);
        extras.putString(KEY_LYRICS_ID, id);
        extras.putInt(KEY_INDEX, index);
        s.setExtras(extras);
        lastState = state;
        lastLine = line;
        lastIndex = index;
        return next;
    }

    /**
     * When to look again while timed lyrics play: just as the next line starts, so it changes on time, and at most a
     * second away (a jump in the song is noticed within a second). Was five times a second.
     */
    private static long whenNext(int index, long pos) {
        if (times == null || pos < 0) return SLOW_MS;
        for (int i = index + 1; i < times.length; i++) {
            if (times[i] < 0 || times[i] <= pos) continue;
            return Math.max(MIN_MS, Math.min(SLOW_MS, times[i] - pos + 15));
        }
        return SLOW_MS;
    }


    private static long position(PlaybackState p) {
        if (p == null) return 0;
        long position = p.getPosition();
        if (p.getState() == PlaybackState.STATE_PLAYING) {
            long since = SystemClock.elapsedRealtime() - p.getLastPositionUpdateTime();
            position += (long) (since * p.getPlaybackSpeed());
        }
        return Math.max(0, position);
    }

    /** The last line that has started at [pos]. */
    private static int indexAt(long pos) {
        if (times == null) return -1;
        int found = -1;
        for (int i = 0; i < times.length; i++) {
            if (times[i] < 0) continue;
            if (times[i] <= pos) found = i;
            else break;
        }
        return found;
    }

    private static String describe(Throwable t) {
        while (t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null) t = t.getCause();
        return t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
    }
}
