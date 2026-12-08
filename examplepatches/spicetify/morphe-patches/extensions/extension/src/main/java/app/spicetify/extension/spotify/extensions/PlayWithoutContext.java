package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import java.util.Collections;
import java.util.List;

/**
 * Play without Context, after Aimarekin's desktop {@code play-without-context.js}: a song's menu plays
 * it on its own, with the song itself as the context, so none of its playlist or album follows.
 */
final class PlayWithoutContext extends Port {
    static final String ID = "play_without_context";
    private static final String TITLE = "Play without context";

    PlayWithoutContext() {
        super(ID, "Aimarekin/Aimarekins-Spicetify-Extensions/_dist/play-without-context.js", "Play without Context",
                "Play without context, in a song's menu, plays that song on its own, outside its playlist or album.");
    }

    /** Local files are left out: Android has no context for one on its own. */
    @Override
    List<Action> trackActions(String uri) {
        if (!uri.startsWith("spotify:track:") && !uri.startsWith("spotify:episode:")) return Collections.emptyList();
        return Collections.singletonList(new Action(TITLE, activity -> play(activity, uri)));
    }

    private static void play(Context context, String uri) {
        PlayerCommand.send(context, ID, "Play", Esperanto.playContext(uri, null), "Couldn't play it",
                () -> Extensions.status(ID, "Played " + uri + " on its own"));
    }
}
