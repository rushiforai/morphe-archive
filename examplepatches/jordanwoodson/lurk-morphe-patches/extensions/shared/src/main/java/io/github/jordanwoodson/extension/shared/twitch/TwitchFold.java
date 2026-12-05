package io.github.jordanwoodson.extension.shared.twitch;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Tabletop;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Tabletop mode for Twitch ({@link Tabletop}): with a foldable half open, the stream stays on the half that
 * stands up and chat starts under the fold.
 *
 * Turned on its side, a foldable's inner screen gets the native theatre's landscape layout: the video over the
 * whole screen, so across the fold. Twitch's screens ask one helper whether the device is upright and lay
 * themselves out by its answer. In tabletop mode the helper says upright, which is the theatre's stacked layout
 * (the video across the top, chat below), and the main activity is told its configuration changed whenever
 * tabletop mode starts or ends, which is when Twitch asks.
 */
@SuppressWarnings("unused")
public final class TwitchFold implements Tabletop.App {
    static final String KEY = "tabletop_mode";

    private static final TwitchFold APP = new TwitchFold();
    private static WeakReference<Activity> main = new WeakReference<>(null);
    private static int theatreId = -1;
    private static int playerId = -1;

    private TwitchFold() {
    }

    /**
     * Injection point: the start of the main activity's onCreate. The content view exists once onCreate is done,
     * so the rest waits for the next turn of the main thread.
     */
    public static void attach(Activity activity) {
        if (activity == null) return;
        try {
            main = new WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!activity.isDestroyed()) Tabletop.attach(activity, APP);
            });
        } catch (RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }

    /** Injection point: the start of Twitch's "is the device upright" helper. True answers yes for it. */
    public static boolean portrait(Context context) {
        try {
            return Tabletop.active(main.get());
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Override
    public boolean enabled() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    /** The native theatre's player: the player pane inside the theatre's container, for a stream or a video. */
    @Override
    public View player(Activity activity) {
        if (theatreId == -1) {
            theatreId = activity.getResources().getIdentifier("video_presenter_container", "id", activity.getPackageName());
            playerId = activity.getResources().getIdentifier("player_pane", "id", activity.getPackageName());
        }
        if (theatreId == 0 || playerId == 0) return null;
        View theatre = activity.findViewById(theatreId);
        return theatre == null || !theatre.isShown() ? null : theatre.findViewById(playerId);
    }

    /**
     * On its side the theatre has one layout, the player over the whole window with chat laid over it or beside
     * it. That is the layout tabletop mode replaces, not a full screen mode to keep.
     */
    @Override
    public boolean keepsFullScreen() {
        return false;
    }

    /** Tabletop mode started or ended: Twitch lays the theatre out again, as it does after a turn. */
    @Override
    public void changed(Activity activity) {
        try {
            activity.onConfigurationChanged(new Configuration(activity.getResources().getConfiguration()));
        } catch (RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }
}
