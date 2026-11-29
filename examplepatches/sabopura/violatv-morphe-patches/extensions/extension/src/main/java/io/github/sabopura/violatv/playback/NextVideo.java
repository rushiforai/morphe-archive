package io.github.sabopura.violatv.playback;

import android.view.View;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D3. When a video ends, the player shows the next recommended video with a countdown; when
 * the countdown runs out, its view sends the player an "automatic" event, and the player starts the
 * video. The view hides the card just before. While the switch is on, that one event is not sent and
 * the card stays, so the next video is still there to tap; a tap sends its own event and plays it.
 */
public final class NextVideo {
    private static final int FEATURE = Features.PLAYBACK_NEXT_VIDEO;

    private NextVideo() {
    }

    /** Hook (ReplaceCalls of the view's event send in the countdown's end): sends [event] unless it is the automatic one. */
    public static void send(Object view, Object event) {
        boolean drop = false;
        try {
            drop = event != null && Settings.enabled(FEATURE) && !Guard.failed(FEATURE) && event == automatic();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!drop) {
            emit(view, event);
            return;
        }
        try {
            ((View) card(view)).setVisibility(View.VISIBLE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** A bridge: the patch fills this with a read of the view's card. */
    static Object card(Object view) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the recommendation's "automatic" event. */
    static Object automatic() {
        return null;
    }

    /** A bridge: the patch fills this with a call of the view's event send. */
    static void emit(Object view, Object event) {
    }
}
