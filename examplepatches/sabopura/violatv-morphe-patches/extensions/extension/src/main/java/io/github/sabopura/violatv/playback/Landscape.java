package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ActivityInfo;
import android.view.View;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D11. Twitch opens a stream upright, with the chat under the video. While the switch is on, the
 * player that takes its place on the stream screen turns the screen to landscape, either way the phone is
 * held; when that player leaves, the screen goes back as it was, unless something else (Twitch's own rotate
 * button) changed it meanwhile.
 */
final class Landscape {
    private static final int FEATURE = Features.PLAYBACK_LANDSCAPE;
    static final int TURNED = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
    /** The screen this feature turned, and the orientation it asked for before, until the player leaves (see tick). */
    private static WeakReference<Activity> turned = new WeakReference<>(null);
    private static int before;

    private Landscape() {
    }

    /** The player on screen took its view (see OnScreen). */
    static void turn(View shown) {
        try {
            if (!on()) return;
            Activity activity = activityOf(shown.getContext());
            if (activity == null) return;
            int before = activity.getRequestedOrientation();
            if (before == TURNED) return;
            activity.setRequestedOrientation(TURNED);
            Landscape.turned = new WeakReference<>(activity);
            Landscape.before = before;
            shown.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View view) {
                }

                /**
                 * The player left: the screen goes back, unless this turn was given back already (switched off, see
                 * tick), so a landscape the viewer chose since with Twitch's own button stays (G6, QA 1.1.0, Q6-W5).
                 */
                @Override
                public void onViewDetachedFromWindow(View view) {
                    view.removeOnAttachStateChangeListener(this);
                    try {
                        if (turned.get() != activity) return;
                        turned = new WeakReference<>(null);
                        if (activity.getRequestedOrientation() == TURNED) activity.setRequestedOrientation(before);
                    } catch (Throwable error) {
                        Guard.failed(FEATURE, error);
                    }
                }
            });
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Each tick of the player on screen: switched off (or ViolaTV paused, or the feature stopped by a failure) while the
     * stream it turned is still open, the screen turns as Twitch has it again, at once rather than when the viewer
     * leaves the stream (G6, QA 1.1.0, Q6-V3).
     */
    static void tick() {
        try {
            Activity activity = turned.get();
            if (activity == null || on()) return;
            turned = new WeakReference<>(null);
            if (activity.getRequestedOrientation() == TURNED) activity.setRequestedOrientation(before);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
