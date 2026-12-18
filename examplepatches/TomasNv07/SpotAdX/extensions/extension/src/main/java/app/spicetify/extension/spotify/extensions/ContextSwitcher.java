package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import java.util.Collections;
import java.util.List;

/**
 * Context Switcher, after Konsl's desktop extension: a playlist's menu keeps the playing song and has
 * that list follow it, with the same {@code UpdateContext} command as the desktop client.
 */
final class ContextSwitcher extends Port {
    static final String ID = "context_switcher";
    private static final String TITLE = "Play after this song";
    /** The bridge streams the player state only while something listens, and a switch names its session. */
    private final PlayerBridge.StateListener keepAlive = state -> {};

    ContextSwitcher() {
        super(ID, "Konsl/spicetify-extensions/context-switcher/dist/context-switcher.js", "Context Switcher",
                "Play after this song, in a playlist's menu, plays that list once the song that's playing ends.");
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
    List<Action> playlistActions(String uri) {
        return Collections.singletonList(new Action(TITLE, activity -> switchTo(activity.getApplicationContext(), uri)));
    }

    private static void switchTo(Context app, String contextUri) {
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state == null || state.trackUri == null || state.sessionId == null) {
            RandomSong.tell(app, ID, "Play a song first, then choose what plays after it");
            return;
        }
        PlayerCommand.send(app, ID, "UpdateContext", Esperanto.updateContext(state.sessionId, contextUri),
                "Couldn't switch the list", () -> RandomSong.tell(app, ID, "It plays after this song"));
    }
}
