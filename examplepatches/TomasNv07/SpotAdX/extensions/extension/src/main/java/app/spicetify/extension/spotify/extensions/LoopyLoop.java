package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Loopy Loop, after khanhas's desktop extension: mark a start and an end in the playing song from its menu, and
 * it loops between them until you clear them. They're kept for each song. Desktop marks them on the progress bar.
 */
final class LoopyLoop extends Seeks.Rule {
    static final String ID = "loopy_loop";
    private static final int MAX = 500;
    static final LocalData LOOPS = new LocalData(ID, MAX, false);
    private static final String START = "start";
    private static final String END = "end";
    private static final String NAME = "name";
    /** The shortest loop: a shorter one would seek too often to be worth hearing. */
    private static final long SHORTEST_MILLIS = 3000;
    /** A loop that ends with the song jumps back this much early, before the next song starts. */
    private static final long END_MILLIS = 1000;

    LoopyLoop() {
        super(ID, "spicetify/cli/Extensions/loopyLoop.js", "Loopy Loop",
                "Mark a start and an end in the playing song from its menu, and it loops between them.");
    }

    @Override
    List<long[]> moves(Context context, Esperanto.PlayerState state) {
        JSONObject loop = LOOPS.get(context, state.trackUri);
        if (loop == null || !loop.has(START) || !loop.has(END)) return Collections.emptyList();
        long start = loop.optLong(START);
        long end = loop.optLong(END);
        if (state.duration > 0) end = Math.min(end, state.duration - END_MILLIS);
        if (end <= start) return Collections.emptyList();
        return Collections.singletonList(new long[] {end, Long.MAX_VALUE, start});
    }

    @Override
    List<Action> trackActions(String uri) {
        Context context = Extensions.appContext();
        if (context == null) return Collections.emptyList();
        List<Action> actions = new ArrayList<>();
        Esperanto.PlayerState state = Seeks.playing(uri);
        if (state != null) {
            long at = state.positionAt(System.currentTimeMillis());
            actions.add(new Action("Set loop start at " + Seeks.clock(at), activity -> mark(activity, uri, START, at)));
            actions.add(new Action("Set loop end at " + Seeks.clock(at), activity -> mark(activity, uri, END, at)));
        }
        if (LOOPS.get(context, uri) != null) {
            actions.add(new Action("Clear loop", activity -> {
                LOOPS.remove(activity, uri);
                RandomSong.tell(activity, ID, "Cleared the loop");
                Seeks.again();
            }));
        }
        return actions;
    }

    private static void mark(Context context, String uri, String point, long at) {
        String line;
        try {
            JSONObject kept = LOOPS.get(context, uri);
            JSONObject loop = kept == null ? new JSONObject() : new JSONObject(kept.toString());
            loop.put(point, at);
            boolean whole = loop.has(START) && loop.has(END);
            if (whole && loop.getLong(END) - loop.getLong(START) < SHORTEST_MILLIS) {
                RandomSong.tell(context, ID, "A loop must end at least 3 seconds after it starts");
                return;
            }
            loop.put(NAME, ExtensionMenus.label(uri)[0]);
            if (!LOOPS.put(context, uri, loop)) {
                RandomSong.tell(context, ID, "You have loops for " + MAX + " songs, the most this keeps. Remove some first.");
                return;
            }
            line = whole ? "Looping " + Seeks.clock(loop.getLong(START)) + " to " + Seeks.clock(loop.getLong(END))
                    : "Now set the loop's " + (START.equals(point) ? "end" : "start") + " from the same menu";
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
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
        Map<String, JSONObject> loops = LOOPS.all(context);
        if (loops.isEmpty()) {
            SpotifyStyle.infoRow(holder, "No loops yet", "Mark one from the playing song's menu.");
            return;
        }
        for (Map.Entry<String, JSONObject> entry : loops.entrySet()) {
            JSONObject loop = entry.getValue();
            LocalData.removeRow(holder, ID, loop.optString(NAME), shown(loop, START) + " to " + shown(loop, END), () -> {
                LOOPS.remove(context, entry.getKey());
                draw(holder);
                Seeks.again();
            });
        }
        LocalData.clearRow(holder, ID, "Remove all loops", "No song will loop.", () -> {
            LOOPS.clear(context);
            draw(holder);
            Seeks.again();
        });
    }

    private static String shown(JSONObject loop, String point) {
        return loop.has(point) ? Seeks.clock(loop.optLong(point)) : "not set";
    }
}
