package io.github.sabopura.violatv.playback;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D7. A live stream that stalls stays stalled until the viewer leaves and comes back. While the
 * switch is on, a long press on the live video (which Twitch leaves unused; on videos it holds 2x) or the
 * row in the player's settings reloads it the way Twitch's own Retry does, and a live stream buffering for
 * [STALL_MILLIS] is reloaded the same way, at most once every [REST_MILLIS]. Videos are left alone, since
 * the retry starts them over.
 */
public final class Reload {
    private static final int FEATURE = Features.PLAYBACK_RELOAD;
    static final long STALL_MILLIS = 12_000;
    static final long REST_MILLIS = 30_000;
    private static long bufferingSince = -1;
    private static long lastReload = -REST_MILLIS;

    private Reload() {
    }

    /** A new player is on screen: its stalls count from now. */
    static void reset() {
        bufferingSince = -1;
    }

    /** Each tick of the player on screen: reloads a live stream buffering too long. */
    static void tick(Object player, View shown) {
        try {
            if (on() && OnScreen.live(player) && "BUFFERING".equals(String.valueOf(PlayerEvents.stateOf(OnScreen.media(player))))) {
                long now = SystemClock.uptimeMillis();
                if (bufferingSince < 0) bufferingSince = now;
                if (now - bufferingSince >= STALL_MILLIS && now - lastReload >= REST_MILLIS) reload(player, shown);
            } else {
                bufferingSince = -1;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Hook (SkipIf at the entry of the video gesture listener's long press): reloads a live stream while on, for a
     * press on the player on screen (the listener also serves other screens). Twitch uses the long press only on
     * videos (2x while held), so on live nothing of Twitch's is lost.
     */
    public static boolean longPress(Object listener, MotionEvent event) {
        try {
            Object player = OnScreen.presenter();
            View shown = OnScreen.view();
            if (!on() || player == null || shown == null || event == null || !within(shown, event.getRawX(), event.getRawY())) return false;
            if (!OnScreen.live(player)) return false;
            reload(player, shown);
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** The row in the player's settings (see PlayerMenu): reloads the player on screen. */
    static void fromMenu() {
        Object player = OnScreen.presenter();
        View shown = OnScreen.view();
        if (player != null && shown != null) reload(player, shown);
    }

    /** Whether the screen point (x, y) falls on [view]. */
    static boolean within(View view, float x, float y) {
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return x >= at[0] && x < at[0] + view.getWidth() && y >= at[1] && y < at[1] + view.getHeight();
    }

    static void reload(Object player, View shown) {
        lastReload = SystemClock.uptimeMillis();
        bufferingSince = -1;
        PlayerEvents.retry(player, 0, true);
        Notice.show(shown.getContext(), "Reloading the stream", "配信を読み込み直しています");
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
