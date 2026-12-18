package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * WhoAdded: which playlist is playing, and who added a song to it, read from Spotify's core. The
 * desktop one shows that for the playing song, beside it in the player bar.
 */
final class WhoAdded extends Port {
    static final String ID = "who_added";
    private static final String TITLE = "Who added this";
    private static final int PAGE = 500;
    /** As Shuffle+'s: the bridge keeps the last state only while something listens. */
    private static final PlayerBridge.StateListener KEEP_ALIVE = state -> {};

    WhoAdded() {
        super(ID, "GentlyTech/spicetify-extensions/WhoAdded/who-added.js", "WhoAdded",
                "Shows which playlist is playing and who added a song to it, from the Spicetify item in its menu.");
    }

    @Override
    synchronized void onSwitch(Context context, boolean on) {
        if (!on) {
            PlayerBridge.removeStateListener(KEEP_ALIVE);
        } else if (Extensions.isOn(context, ID)) {
            PlayerBridge.addStateListener(KEEP_ALIVE);
        }
    }

    @Override
    List<Action> trackActions(String uri) {
        if (Links.id(uri, Links.TRACK) == null) return Collections.emptyList();
        return Collections.singletonList(new Action(TITLE, activity -> find(activity, uri)));
    }

    private static void find(Activity activity, String track) {
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state == null) {
            RandomSong.tell(activity, ID, "Spotify hasn't said what's playing yet; try again in a moment");
        } else if (Links.id(state.contextUri, Links.PLAYLIST) == null) {
            RandomSong.tell(activity, ID, "Spotify isn't playing from a playlist");
        } else {
            PlayerBridge.post(() -> read(activity, state.contextUri, track, 0, RandomSong.LOADING_RETRIES));
        }
    }

    /**
     * On the bridge thread: reads {@code playlist} a page at a time from {@code start} until
     * {@code track} turns up or the list ends. A page still loading is asked again later.
     */
    private static void read(Activity activity, String playlist, String track, int start, int retries) {
        PlayerBridge.call(Esperanto.PLAYLIST, "Get", Esperanto.playlistAdders(playlist, start, PAGE),
                RandomSong.step(body -> {
                    Esperanto.PlaylistPage page = Esperanto.parsePlaylistGet(body);
                    if (page.loading) {
                        if (retries == 0) throw new IOException("the playlist is still loading");
                        PlayerBridge.postDelayed(() -> read(activity, playlist, track, start, retries - 1),
                                RandomSong.LOADING_RETRY_MILLIS);
                        return;
                    }
                    int found = page.uris.indexOf(track);
                    int next = start + page.uris.size();
                    if (found < 0 && !page.uris.isEmpty() && next < page.length) {
                        read(activity, playlist, track, next, retries);
                    } else {
                        show(activity, playlist, page, found);
                    }
                }, (reason, e) -> {
                    Log.w("Spicetify", "WhoAdded failed: " + reason, e);
                    RandomSong.tell(activity, ID, "Couldn't read the playlist: " + reason);
                }));
    }

    /** The playlist, which a tap opens, and who added the song at {@code found} in {@code page}, or -1. */
    private static void show(Activity activity, String playlist, Esperanto.PlaylistPage page, int found) {
        List<InfoSheet.Row> rows = new ArrayList<>();
        rows.add(new InfoSheet.Row(TextUtils.isEmpty(page.name) ? "This playlist" : page.name, "Playing from", playlist));
        Esperanto.User user = found < 0 ? null : page.addedBy.get(found);
        String name = user == null ? null : TextUtils.isEmpty(user.name) ? user.username : user.name;
        if (found < 0) {
            rows.add(new InfoSheet.Row("This song isn't in it", null, null));
        } else if (TextUtils.isEmpty(name)) {
            rows.add(new InfoSheet.Row("Spotify doesn't say who added it", null, null));
        } else {
            String profile = user.link != null && user.link.startsWith("spotify:user:") ? user.link : null;
            rows.add(new InfoSheet.Row(name, "Added by", profile));
        }
        InfoSheet.show(activity, ID, TITLE, rows);
    }
}
