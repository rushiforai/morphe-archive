package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.format.DateUtils;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Session Stats, after bojanraic's desktop {@code sesh-stats.js}: the listening time, session length,
 * songs started, finished and skipped, and different songs of the current session. Desktop's session is
 * one run of the app. Android restarts Spotify as it likes, so here a session is saved and ends after
 * {@link #GAP_MILLIS} with nothing playing. Desktop's History tab isn't ported.
 */
final class SessionStats extends Port {
    static final String ID = "session_stats";
    static final long GAP_MILLIS = 30 * 60_000;
    static final String STARTED = "started";
    static final String FINISHED = "finished";
    static final String SKIPPED = "skipped";
    private static final String LISTENED = "listened";
    private static final String START = "start";
    /** When something was last playing. */
    private static final String LAST = "last";
    private static final String SONGS = "songs";
    private static final int MAX_SONGS = 2000;
    private static final String SESSION = "session";

    SessionStats() {
        super(ID, "bojanraic/spicetify-extensions/sesh-stats/dist/sesh-stats.js", "Session Stats",
                "See how long you've listened this session and which songs you finished or skipped."
                        + " A session ends after 30 minutes with nothing playing.");
    }

    @Override
    void onSwitch(Context context, boolean on) {
        Plays.switched(context, on);
    }

    /** Something played from {@code from} to {@code to}. True when that began a new session. */
    static synchronized boolean listening(Context context, long from, long to) throws JSONException {
        JSONObject session = session(context);
        boolean fresh = session == null || from - session.optLong(LAST) > GAP_MILLIS;
        if (fresh) session = new JSONObject().put(START, from);
        session.put(LAST, Math.max(to, session.optLong(LAST)));
        session.put(LISTENED, session.optLong(LISTENED) + to - from);
        save(context, session);
        return fresh;
    }

    /** One more song {@link #STARTED}, {@link #FINISHED} or {@link #SKIPPED} in the session. */
    static synchronized void add(Context context, String what) throws JSONException {
        JSONObject session = session(context);
        if (session != null) save(context, session.put(what, session.optInt(what) + 1));
    }

    /** The song {@code uri} was heard long enough to count among the different songs. */
    static synchronized void heard(Context context, String uri) throws JSONException {
        JSONObject session = session(context);
        if (session == null) return;
        JSONObject songs = session.optJSONObject(SONGS);
        if (songs == null) songs = new JSONObject();
        if (songs.has(uri) || songs.length() >= MAX_SONGS) return;
        save(context, session.put(SONGS, songs.put(uri, true)));
    }

    static synchronized void clear(Context context) {
        preferences(context).edit().remove(SESSION).apply();
    }

    /** The session as it's saved, or null when there's none. */
    static synchronized JSONObject session(Context context) {
        String saved = preferences(context).getString(SESSION, null);
        if (saved == null) return null;
        try {
            return new JSONObject(saved);
        } catch (JSONException malformed) {
            Log.w("Spicetify", "Couldn't read the session's stats", malformed);
            return null;
        }
    }

    private static void save(Context context, JSONObject session) {
        preferences(context).edit().putString(SESSION, session.toString()).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences("spicetify_" + ID, Context.MODE_PRIVATE);
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        LinearLayout stats = SpotifyStyle.column(rows.getContext());
        rows.addView(stats);
        draw(stats);
    }

    private static void draw(LinearLayout stats) {
        Context context = stats.getContext();
        stats.removeAllViews();
        Plays.catchUp();
        JSONObject session = session(context);
        if (session == null) {
            SpotifyStyle.infoRow(stats, "No session yet", "Play something while this is on.");
            return;
        }
        long now = System.currentTimeMillis();
        boolean running = now - session.optLong(LAST) <= GAP_MILLIS;
        long start = session.optLong(START);
        SpotifyStyle.infoRow(stats, running ? "This session" : "Your last session",
                "Started " + DateUtils.getRelativeTimeSpanString(start, now, DateUtils.MINUTE_IN_MILLIS));
        SpotifyStyle.infoRow(stats, "Listening time", Skips.time(session.optLong(LISTENED) / 1000));
        SpotifyStyle.infoRow(stats, "Session length",
                Skips.time(((running ? now : session.optLong(LAST)) - start) / 1000));
        SpotifyStyle.infoRow(stats, "Songs started", String.valueOf(session.optInt(STARTED)));
        SpotifyStyle.infoRow(stats, "Songs finished", String.valueOf(session.optInt(FINISHED)));
        SpotifyStyle.infoRow(stats, "Songs you skipped", String.valueOf(session.optInt(SKIPPED)));
        JSONObject songs = session.optJSONObject(SONGS);
        SpotifyStyle.infoRow(stats, "Different songs",
                (songs == null ? 0 : songs.length()) + " heard for 30 seconds or more");
        LocalData.clearRow(stats, ID, "Start over", "This session's numbers will be cleared.", () -> {
            Plays.catchUp(); // what played until now belongs to the session being cleared
            clear(context);
            draw(stats);
        });
    }
}
