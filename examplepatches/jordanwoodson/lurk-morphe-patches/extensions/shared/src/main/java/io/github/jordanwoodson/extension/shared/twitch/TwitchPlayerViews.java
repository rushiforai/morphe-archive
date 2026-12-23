package io.github.jordanwoodson.extension.shared.twitch;

import android.view.View;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * The one hook on native player presenters attaching their player view, shared by Refresh stream (which
 * player a long-press is on), VOD chapters (which video an overlay belongs to), Latency badge (which player
 * to read) and Force landscape (when the theatre's player shows). Each gets the view only when its patch is included.
 */
@SuppressWarnings("unused")
public final class TwitchPlayerViews {
    private TwitchPlayerViews() {
    }

    /** Injection point: a native player presenter attaching its player view. */
    public static void attached(Object presenter, View view) {
        // Each on its own: every live stream and video opens through here.
        if (Settings.isRegistered("refresh_stream")) {
            Guarded.run("refresh: player view", () -> TwitchPlayer.playerView(presenter, view));
        }
        if (Settings.isRegistered("vod_chapters")) {
            Guarded.run("vod chapters: player view", () -> TwitchVod.playerView(presenter, view));
        }
        if (Settings.isRegistered(TwitchLatency.KEY)) {
            Guarded.run("latency: player view", () -> TwitchLatency.playerView(presenter, view));
        }
        if (Settings.isRegistered(TwitchOrientation.KEY)) {
            Guarded.run("orientation: player view", () -> TwitchOrientation.playerView(presenter, view));
        }
    }
}
