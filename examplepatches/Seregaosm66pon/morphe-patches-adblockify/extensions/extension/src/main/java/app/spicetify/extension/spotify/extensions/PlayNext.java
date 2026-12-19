package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import java.util.Collections;
import java.util.List;

/**
 * Play Next, after daksh2k's desktop extension: a song's menu puts it first in the queue, which Spotify's core
 * does itself with {@code PlayAsNextInQueue}. Desktop also offers it for playlists, albums and several songs.
 */
final class PlayNext extends Port {
    static final String ID = "play_next";
    private static final String TITLE = "Play next";
    /** The bridge streams the player state only while something listens, and adding checks what it allows. */
    private final PlayerBridge.StateListener keepAlive = state -> {};

    PlayNext() {
        super(ID, "daksh2k/Spicetify-stuff/Extensions/Wrappers/playNextWrapper.js", "Play Next",
                "Play next, in a song's menu, puts it first in the queue.");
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
        if (!uri.startsWith("spotify:track:") && !uri.startsWith("spotify:local:")) return Collections.emptyList();
        return Collections.singletonList(new Action(TITLE, activity -> add(activity.getApplicationContext(), uri)));
    }

    private static void add(Context app, String uri) {
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state == null || state.trackUri == null) {
            RandomSong.tell(app, ID, "Play a song first, then add songs to play next");
            return;
        }
        String name = ExtensionMenus.label(uri)[0];
        String why = PlayerCommand.playNext(state, Collections.singletonList(uri), PlayerCommand.answer(
                () -> RandomSong.tell(app, ID, name + " plays next"),
                reason -> RandomSong.tell(app, ID, "Couldn't add it to the queue: " + reason)));
        if (why != null) RandomSong.tell(app, ID, why);
    }
}
