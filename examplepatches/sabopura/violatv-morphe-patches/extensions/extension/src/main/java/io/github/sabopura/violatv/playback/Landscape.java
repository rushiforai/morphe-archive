package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ActivityInfo;
import android.view.View;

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
            shown.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View view) {
                }

                @Override
                public void onViewDetachedFromWindow(View view) {
                    view.removeOnAttachStateChangeListener(this);
                    try {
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
