package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.content.Context;
import android.widget.LinearLayout;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * One extension: its row in the table, and the hooks it can override. A new port is a subclass in
 * this package, added by one line in {@link Extensions}. Its constructor and static fields should do
 * no work, since they run when {@link Extensions} loads.
 * <p>
 * Whatever a hook or an action throws is caught and logged, and becomes the port's status. A
 * callback of its own, such as a state listener or a view's click, catches for itself.
 */
class Port {
    final String id;
    /** The desktop extension it ports, as owner/repo/main, or null when it has none. */
    final String source;
    final String title;
    /** What it does on Android. */
    final String description;

    Port(String id, String source, String title, String description) {
        this.id = id;
        this.source = source;
        this.title = title;
        this.description = description;
    }

    /** As {@link Extensions.SwitchListener#onSwitch}. */
    void onSwitch(Context context, boolean on) {}

    /**
     * What the Spicetify item of the song {@code uri}'s menu offers. Asked only while the port is on,
     * on any thread: when the menu is built, and again when the item is tapped.
     */
    List<Action> trackActions(String uri) {
        return Collections.emptyList();
    }

    /** As {@link #trackActions}, for an artist's menu. */
    List<Action> artistActions(String uri) {
        return Collections.emptyList();
    }

    /** As {@link #trackActions}, for a playlist's menu. Liked Songs is always {@link Esperanto#LIKED_SONGS}. */
    List<Action> playlistActions(String uri) {
        return Collections.emptyList();
    }

    /**
     * Its own rows in its settings sheet, under its switch: add them to {@code rows}, or to
     * {@code whileOn}, which shows only while it's on. Build them with SpotifyStyle; their context is
     * the settings page.
     */
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {}

    /** One menu action: its title, and what a tap does, on the main thread, with Spotify's Activity. */
    static final class Action {
        final String title;
        final Consumer<Activity> run;

        Action(String title, Consumer<Activity> run) {
            this.title = title;
            this.run = run;
        }
    }
}
