package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Skip song part, after Resxt's desktop extension: mark where a part of the playing song starts and ends from its
 * menu, and every play jumps over it. Desktop marks them with Alt+S.
 */
final class SkipSongPart extends Seeks.Rule {
    static final String ID = "skip_song_part";
    private static final int MAX = 500;
    /** Each song's parts, as {@code ranges}: [start, end] pairs in ms. */
    static final LocalData PARTS = new LocalData(ID, MAX, false);
    private static final String RANGES = "ranges";
    private static final String NAME = "name";
    private static final long SHORTEST_MILLIS = 1000;
    /** A part counts as passed this much before its end, so a seek that lands a little short doesn't repeat. */
    private static final long SLACK_MILLIS = 500;

    /** The song whose part's start is marked, and where, until its end is. */
    private static volatile String pendingUri;
    private static volatile long pendingStart;

    SkipSongPart() {
        super(ID, "Resxt/Spicetify-Extensions/skip-song-part/dist/skip-song-part.js", "Skip song part",
                "Mark parts of a song from its menu while it plays, and they're skipped every time.");
    }

    @Override
    List<long[]> moves(Context context, Esperanto.PlayerState state) {
        JSONObject song = PARTS.get(context, state.trackUri);
        JSONArray ranges = song == null ? null : song.optJSONArray(RANGES);
        if (ranges == null) return Collections.emptyList();
        List<long[]> moves = new ArrayList<>();
        for (int i = 0; i < ranges.length(); i++) {
            JSONArray range = ranges.optJSONArray(i);
            long end = range.optLong(1);
            if (state.duration > 0) end = Math.min(end, state.duration);
            moves.add(new long[] {range.optLong(0), end - SLACK_MILLIS, end});
        }
        return moves;
    }

    @Override
    List<Action> trackActions(String uri) {
        Context context = Extensions.appContext();
        if (context == null) return Collections.emptyList();
        List<Action> actions = new ArrayList<>();
        Esperanto.PlayerState state = Seeks.playing(uri);
        if (state != null) {
            long at = state.positionAt(System.currentTimeMillis());
            if (uri.equals(pendingUri)) {
                long start = Math.min(pendingStart, at);
                long end = Math.max(pendingStart, at);
                actions.add(new Action("Skip from " + Seeks.clock(start) + " to " + Seeks.clock(end),
                        activity -> add(activity, uri, start, end)));
                actions.add(new Action("Forget the skip start", activity -> {
                    pendingUri = null;
                    RandomSong.tell(activity, ID, "Forgot the skip start");
                }));
            } else {
                actions.add(new Action("Mark skip start at " + Seeks.clock(at), activity -> {
                    pendingStart = at;
                    pendingUri = uri;
                    RandomSong.tell(activity, ID, "Now mark where it should skip to, from the same menu");
                }));
            }
        }
        if (PARTS.get(context, uri) != null) {
            actions.add(new Action("Remove its skipped parts", activity -> {
                PARTS.remove(activity, uri);
                RandomSong.tell(activity, ID, "The song plays in full");
                Seeks.again();
            }));
        }
        return actions;
    }

    private static void add(Context context, String uri, long start, long end) {
        if (end - start < SHORTEST_MILLIS) {
            RandomSong.tell(context, ID, "A skipped part must be at least a second long");
            return;
        }
        try {
            JSONObject kept = PARTS.get(context, uri);
            JSONObject song = kept == null ? new JSONObject() : new JSONObject(kept.toString());
            JSONArray ranges = song.optJSONArray(RANGES);
            if (ranges == null) ranges = new JSONArray();
            ranges.put(new JSONArray().put(start).put(end));
            song.put(RANGES, ranges).put(NAME, ExtensionMenus.label(uri)[0]);
            if (!PARTS.put(context, uri, song)) {
                RandomSong.tell(context, ID, "You have parts for " + MAX + " songs, the most this keeps. Remove some first.");
                return;
            }
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
        pendingUri = null;
        String line = "It now skips " + Seeks.clock(start) + " to " + Seeks.clock(end);
        Esperanto.PlayerState state = Seeks.playing(uri);
        String why = state == null ? null : PlayerCommand.refused(state.noSeeking, "seeking");
        RandomSong.tell(context, ID, why == null ? line : line + ". " + why);
        Seeks.again();
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        LinearLayout holder = SpotifyStyle.column(rows.getContext());
        rows.addView(holder);
        draw(holder);
    }

    private static void draw(LinearLayout holder) {
        Context context = holder.getContext();
        holder.removeAllViews();
        Map<String, JSONObject> songs = PARTS.all(context);
        if (songs.isEmpty()) {
            SpotifyStyle.infoRow(holder, "Nothing to skip yet", "Mark parts from the playing song's menu.");
            return;
        }
        for (Map.Entry<String, JSONObject> entry : songs.entrySet()) {
            JSONArray ranges = entry.getValue().optJSONArray(RANGES);
            for (int i = 0; ranges != null && i < ranges.length(); i++) {
                JSONArray range = ranges.optJSONArray(i);
                int index = i;
                LocalData.removeRow(holder, ID, entry.getValue().optString(NAME),
                        Seeks.clock(range.optLong(0)) + " to " + Seeks.clock(range.optLong(1)), () -> {
                            remove(context, entry.getKey(), index);
                            draw(holder);
                            Seeks.again();
                        });
            }
        }
        LocalData.clearRow(holder, ID, "Remove all skipped parts", "Songs will play in full.", () -> {
            PARTS.clear(context);
            draw(holder);
            Seeks.again();
        });
    }

    private static void remove(Context context, String uri, int index) {
        try {
            JSONObject song = new JSONObject(PARTS.get(context, uri).toString());
            JSONArray ranges = song.getJSONArray(RANGES);
            ranges.remove(index);
            if (ranges.length() == 0) PARTS.remove(context, uri);
            else PARTS.put(context, uri, song);
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
