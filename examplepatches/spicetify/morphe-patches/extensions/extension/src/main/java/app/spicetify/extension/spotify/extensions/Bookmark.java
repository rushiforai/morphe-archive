package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Bookmark, after khanhas's desktop extension: bookmark a song from its menu, or the playing one with where it
 * is, then play or delete the bookmarks from its sheet. Playing one plays the playlist or album it was in from
 * that song, then moves to the saved time. Desktop also bookmarks pages, albums, artists and shows.
 */
final class Bookmark extends Port {
    static final String ID = "bookmark";
    private static final int MAX = 500;
    /** Each bookmark apart, as on desktop, so a song can have several. */
    static final LocalData BOOKMARKS = new LocalData(ID, MAX, false);
    private static final String URI = "uri";
    private static final String NAME = "name";
    private static final String BY = "by";
    private static final String LIST = "list";
    private static final String AT = "at";
    /** How long a bookmarked song gets to start before its time is given up on. */
    private static final long START_MILLIS = 15_000;
    /** The bridge streams the player state only while something listens, and the menu reads it. */
    private final PlayerBridge.StateListener keepAlive = state -> {};

    Bookmark() {
        super(ID, "spicetify/cli/Extensions/bookmark.js", "Bookmark",
                "Bookmark songs from their menu, with where the playing one is, and play or delete them here.");
    }

    /** Synchronized, so an on from Spotify's start can't add the listener after the switch's off removed it. */
    @Override
    synchronized void onSwitch(Context context, boolean on) {
        if (!on) {
            PlayerBridge.removeStateListener(keepAlive);
        } else if (Extensions.isOn(context, ID)) {
            PlayerBridge.addStateListener(keepAlive);
        }
    }

    @Override
    List<Action> trackActions(String uri) {
        if (!(uri.startsWith("spotify:track:") || uri.startsWith("spotify:episode:") || uri.startsWith("spotify:local:"))) {
            return Collections.emptyList();
        }
        Esperanto.PlayerState state = Seeks.playing(uri);
        String list = state == null ? null : list(state.contextUri);
        // A local file only plays inside a list.
        if (list == null && uri.startsWith("spotify:local:")) return Collections.emptyList();
        List<Action> actions = new ArrayList<>();
        actions.add(new Action("Bookmark this song", activity -> add(activity, uri, list, -1)));
        if (state != null) {
            long at = state.positionAt(System.currentTimeMillis());
            actions.add(new Action("Bookmark at " + Seeks.clock(at), activity -> add(activity, uri, list, at)));
        }
        return actions;
    }

    /** The list to play a bookmark in: a playlist, an album or Liked Songs, else null to play the song alone. */
    private static String list(String context) {
        if (context == null) return null;
        return context.startsWith("spotify:playlist:") || context.startsWith("spotify:album:")
                || Esperanto.isLikedSongs(context) ? context : null;
    }

    private static void add(Context context, String uri, String list, long at) {
        String[] label = ExtensionMenus.label(uri);
        try {
            JSONObject bookmark = new JSONObject().put(URI, uri).put(NAME, label[0]).put(BY, label[1]).put(LIST, list);
            if (at >= 0) bookmark.put(AT, at);
            boolean kept = BOOKMARKS.put(context, uri + " " + System.currentTimeMillis(), bookmark);
            RandomSong.tell(context, ID, !kept ? "You have " + MAX + " bookmarks, the most this keeps. Delete some first."
                    : "Bookmarked " + label[0] + (at < 0 ? "" : " at " + Seeks.clock(at)));
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static void play(Context context, JSONObject bookmark) {
        Context app = context.getApplicationContext();
        String uri = bookmark.optString(URI);
        String list = bookmark.optString(LIST, null);
        long at = bookmark.optLong(AT, 0);
        Esperanto.PlayerState before = PlayerBridge.lastState();
        byte[] previous = before == null ? null : before.playbackId;
        byte[] request = list == null ? Esperanto.playContext(uri, null) : Esperanto.playContext(list, uri);
        PlayerCommand.send(app, ID, "Play", request, "Couldn't play the bookmark", () -> {
            if (at > 0) seekOnceItStarts(app, uri, previous, at);
        });
    }

    /**
     * On the bridge thread, once Spotify took the play: moves to {@code at} when a new playback of {@code uri}
     * starts, if the player allows seeking then.
     */
    private static void seekOnceItStarts(Context app, String uri, byte[] previous, long at) {
        boolean[] done = {false}; // only the bridge thread uses it
        PlayerBridge.StateListener[] listener = new PlayerBridge.StateListener[1];
        listener[0] = state -> {
            boolean old = previous != null && previous.length > 0 && Arrays.equals(previous, state.playbackId);
            if (done[0] || old || !uri.equals(state.trackUri)) return;
            done[0] = true;
            PlayerBridge.removeStateListener(listener[0]);
            String why = PlayerCommand.seek(state, at, PlayerCommand.answer(
                    () -> Extensions.status(ID, "Played from " + Seeks.clock(at)),
                    reason -> RandomSong.tell(app, ID, "Couldn't move to " + Seeks.clock(at) + ": " + reason)));
            if (why != null) RandomSong.tell(app, ID, why);
        };
        PlayerBridge.addStateListener(listener[0]);
        Esperanto.PlayerState now = PlayerBridge.lastState();
        if (now != null) listener[0].onState(now);
        PlayerBridge.postDelayed(() -> {
            if (done[0]) return;
            done[0] = true;
            PlayerBridge.removeStateListener(listener[0]);
            RandomSong.tell(app, ID, "The song didn't start, so it wasn't moved to " + Seeks.clock(at));
        }, START_MILLIS);
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        LinearLayout holder = SpotifyStyle.column(rows.getContext());
        rows.addView(holder);
        draw(holder);
    }

    /** The bookmarks, newest first, as desktop lists them. */
    private static void draw(LinearLayout holder) {
        Context context = holder.getContext();
        holder.removeAllViews();
        List<Map.Entry<String, JSONObject>> kept = new ArrayList<>(BOOKMARKS.all(context).entrySet());
        Collections.reverse(kept);
        if (kept.isEmpty()) {
            SpotifyStyle.infoRow(holder, "No bookmarks yet", "Bookmark a song from its menu.");
            return;
        }
        for (Map.Entry<String, JSONObject> entry : kept) {
            JSONObject bookmark = entry.getValue();
            SpotifyStyle.actionRow(holder, bookmark.optString(NAME), detail(bookmark), view -> Skips.tap(ID, () ->
                    open(context, entry.getKey(), bookmark, () -> draw(holder))));
            LocalData.describeLastRow(holder, bookmark.optString(NAME), detail(bookmark));
        }
        LocalData.clearRow(holder, ID, "Delete all bookmarks", "None of them can be brought back.", () -> {
            BOOKMARKS.clear(context);
            draw(holder);
        });
    }

    private static void open(Context context, String key, JSONObject bookmark, Runnable changed) {
        SpotifySheet sheet = new SpotifySheet(context, bookmark.optString(NAME), detail(bookmark));
        LinearLayout rows = SpotifyStyle.column(sheet.getContext());
        SpotifyStyle.actionRow(rows, "Delete bookmark", null, view -> Skips.tap(ID, () -> {
            sheet.dismiss();
            BOOKMARKS.remove(context, key);
            changed.run();
        }));
        sheet.view(rows).primary("Play", () -> {
            Skips.tap(ID, () -> play(context, bookmark));
            return true;
        }).secondary("Cancel").show();
    }

    private static String detail(JSONObject bookmark) {
        String by = bookmark.optString(BY);
        if (!bookmark.has(AT)) return by.isEmpty() ? null : by;
        String at = "At " + Seeks.clock(bookmark.optLong(AT));
        return by.isEmpty() ? at : at + " · " + by;
    }
}
