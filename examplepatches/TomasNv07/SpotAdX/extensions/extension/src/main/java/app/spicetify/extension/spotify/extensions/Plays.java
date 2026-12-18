package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONException;

/**
 * The songs as they play, for SkipStats and Session Stats: how long each is listened to, and whether the
 * user leaves it early. The auto-skip engine and Trash Bin skip through {@link #skipNext}, so a skip of
 * theirs isn't taken for the user's.
 * <p>
 * The state stream only sends changes, so what was heard is added up when the next one arrives, or when
 * {@link #catchUp} asks. Threading: states arrive on the bridge thread, and switches and sheets call
 * from the UI thread, so the methods that touch the play are synchronized on this class.
 */
final class Plays {
    /** A song one of our skips leaves within this long was ours. A refused skip leaves it playing longer. */
    private static final long OUR_SKIP_MILLIS = 10_000;
    /** A song heard for this long counts among a session's different songs. */
    private static final long HEARD_MILLIS = 30_000;

    private static final PlayerBridge.StateListener LISTENER = state -> onState(state, System.currentTimeMillis());
    /** The plays we asked Spotify to skip, with when. Guarded by itself. */
    private static final Map<String, Long> OURS = new LinkedHashMap<String, Long>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > 20;
        }
    };

    // The play being watched, guarded by Plays.class.
    private static Esperanto.PlayerState last; // its latest state
    private static long lastAt; // when that arrived
    private static String before; // the play before it, to tell going back from skipping
    private static long listened; // how long it had been heard for by then
    private static boolean played; // it's a song, and it was seen playing

    private Plays() {}

    /** Skips the song of {@code state} for the auto-skip engine or Trash Bin. */
    static void skipNext(Esperanto.PlayerState state, PlayerBridge.Result result) {
        synchronized (OURS) {
            OURS.put(key(state), System.currentTimeMillis());
        }
        PlayerBridge.call(Esperanto.CONTEXT_PLAYER, "SkipNext", Esperanto.skipNext(), result);
    }

    /**
     * Watches while SkipStats or Session Stats is on. {@code afresh} takes the playing song up again from
     * now, for Session Stats turning on, so nothing heard before then counts in its session.
     */
    static synchronized void switched(Context context, boolean afresh) {
        boolean watching = Extensions.isOn(context, SkipStats.ID) || Extensions.isOn(context, SessionStats.ID);
        if (afresh || !watching) {
            last = null;
            before = null;
        }
        if (!watching) {
            PlayerBridge.removeStateListener(LISTENER);
            return;
        }
        PlayerBridge.addStateListener(LISTENER);
        // The stream may be open for another listener, and then no state comes until something changes.
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (last == null && state != null) onState(state, System.currentTimeMillis());
    }

    /** Adds up what's been heard until now, for a sheet that shows it. */
    static synchronized void catchUp() {
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (last != null && state != null) onState(state, System.currentTimeMillis());
    }

    static synchronized void onState(Esperanto.PlayerState state, long now) {
        Context context = Extensions.appContext();
        if (context == null || state.trackUri == null) return;
        try {
            boolean session = Extensions.isOn(context, SessionStats.ID);
            if (last != null && !last.paused) {
                // It played on until now, or until the song ended if no state has said anything since.
                long until = Math.max(lastAt, Math.min(now, lastAt + left(last, lastAt)));
                listened += until - lastAt;
                if (session) SessionStats.listening(context, lastAt, until);
                if (session && played && listened >= HEARD_MILLIS) SessionStats.heard(context, last.trackUri);
            }
            if (last == null || !key(state).equals(key(last))) {
                if (last != null) ended(context, state, now);
                before = last == null ? null : key(last);
                listened = 0;
                played = false;
            }
            last = state;
            lastAt = now;
            if (state.paused) return;
            if (session && SessionStats.listening(context, now, now)) played = false; // a new session counts it too
            if (!played && !state.advertisement && !state.episode) {
                played = true;
                if (session) SessionStats.add(context, SessionStats.STARTED);
            }
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't count the song", e);
            for (String id : new String[] {SkipStats.ID, SessionStats.ID}) {
                if (Extensions.isOn(context, id)) Extensions.status(id, "Couldn't count the song: " + e);
            }
        }
    }

    /** {@code next} replaces the play being watched: that one finished, was skipped, or neither. */
    private static void ended(Context context, Esperanto.PlayerState next, long now) throws JSONException {
        if (!played || last.duration <= 0) return; // never played, such as one loaded paused, or can't tell
        boolean session = Extensions.isOn(context, SessionStats.ID);
        long end = last.duration - Skips.END_MARGIN_MILLIS;
        // Heard in full counts too: a song that ended with nothing after it can sit paused back at its start.
        if (last.positionAt(now) >= end || listened >= end) {
            if (session) SessionStats.add(context, SessionStats.FINISHED);
        } else if (!key(next).equals(before) && !ours(key(last), now)) { // going back isn't skipping
            if (session) SessionStats.add(context, SessionStats.SKIPPED);
            if (Extensions.isOn(context, SkipStats.ID)) SkipStats.count(context, last);
        }
    }

    private static boolean ours(String key, long now) {
        synchronized (OURS) {
            Long at = OURS.remove(key);
            return at != null && now - at < OUR_SKIP_MILLIS;
        }
    }

    /** How much longer, in ms, the song could play from {@code at}; an hour when its length is unknown. */
    private static long left(Esperanto.PlayerState state, long at) {
        if (state.duration <= 0) return 3_600_000;
        double speed = state.playbackSpeed > 0 ? state.playbackSpeed : 1;
        return Math.max(0, (long) ((state.duration - state.positionAt(at)) / speed));
    }

    private static String key(Esperanto.PlayerState state) {
        return state.trackUri + " " + state.trackUid;
    }
}
