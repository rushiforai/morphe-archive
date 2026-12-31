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
            if (on() && live(player) && "BUFFERING".equals(String.valueOf(PlayerEvents.stateOf(OnScreen.media(player))))) {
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
            if (player == null || shown == null || event == null) return false;
            boolean menu = PlayerHold.owns(shown);
            if ((!menu && !on()) || !within(shown, event.getRawX(), event.getRawY())) return false;
            if (menu) return true;
            if (!live(player)) return false;
            reload(player, shown);
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** The row in the player's settings (see PlayerMenu): reloads the live stream on screen. */
    static void fromMenu() {
        Object player = OnScreen.presenter();
        View shown = OnScreen.view();
        if (player != null && shown != null && live(player)) reload(player, shown);
    }

    /**
     * Whether a live stream is on screen, so the row and Clear Stage's tool show: a video reloaded starts over at
     * 0:00 (QA 1.1.0, R1-24).
     */
    static boolean shown() {
        Object player = OnScreen.presenter();
        return player != null && live(player);
    }

    /**
     * Whether [player] is Twitch's live presenter, by its kind rather than by the length IVS knows: a video still loading
     * has no length yet, and a live stream that failed before IVS started has no IVS player at all, the moment Reload is
     * most needed (QA 1.1.0, Q6-V7). The kind is read through the live presenter's stream as the channel memory or the
     * stream rhythm reads it (a cast that fails for a presenter of another kind), whichever is in the app: a live stream
     * whose stream has not come yet is still live (Q6-W2). Reload adds no place of its own to find, so a Twitch where
     * that read is not found keeps Reload, told by the length IVS knows.
     */
    static boolean live(Object player) {
        try {
            if (PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)) {
                ChannelMemory.streamOf(player);
                return true;
            }
            if (PlayerEvents.applied(Features.PLAYBACK_STREAM_RHYTHM)) {
                StreamRhythm.streamOf(player);
                return true;
            }
        } catch (ClassCastException notLive) {
            return false;
        }
        return OnScreen.live(player);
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
