package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.res.Configuration;
import android.view.View;
import android.view.ViewParent;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D12. On a phone longer than 16:9, Twitch shows a landscape stream with black bars at the sides, and
 * keeps the screen's camera cutout empty. While the switch is on and the stream fills the screen in landscape,
 * the player is fitted the way Twitch's own "crop" display fits it (the video covers the screen, cutting a little
 * at the top and bottom), and the stream screen is no longer padded for the cutout, so the video reaches it.
 * Upright, beside the chat, in picture in picture and in feed previews, Twitch's own fit stays.
 */
public final class Fill {
    private static final int FEATURE = Features.PLAYBACK_FILL_SCREEN;
    /** The player counts as filling the screen when it is at least this share of the screen's width. */
    static final float FULL = 0.9f;

    private Fill() {
    }

    /** Hook (ReplaceReturn of the player view's display type): Twitch's crop while the player fills the landscape screen. */
    public static Object mode(Object mode, Object playerView) {
        try {
            if (on() && fills(PlayerEvents.viewOf(playerView))) {
                Object crop = forceCrop();
                if (crop != null) return crop;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return mode;
    }

    /**
     * Hook (ReplaceCalls of setPadding in Twitch's full-screen insets listener): no side padding for the cutout around
     * a filling player. The padding is set once; its error goes on to Twitch as it would without ViolaTV.
     */
    public static void pad(View view, int left, int top, int right, int bottom) {
        boolean padding = false;
        try {
            boolean fill = on() && holdsFillingPlayer(view);
            padding = true;
            view.setPadding(fill ? 0 : left, top, fill ? 0 : right, bottom);
        } catch (Throwable error) {
            // An error of the padding is Twitch's; one before it, of the check, is ViolaTV's, and Twitch's padding follows.
            if (padding) throw error;
            Guard.failed(FEATURE, error);
            view.setPadding(left, top, right, bottom);
        }
    }

    /** Whether [player] (a player's view) fills the screen in landscape, on the stream screen, out of picture in picture. */
    static boolean fills(View player) {
        if (player == null || !OnScreen.inTheatre(player)) return false;
        if (player.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE) return false;
        Activity activity = Landscape.activityOf(player.getContext());
        if (activity != null && activity.isInPictureInPictureMode()) return false;
        int screen = player.getRootView().getWidth();
        return screen > 0 && player.getWidth() >= screen * FULL;
    }

    static boolean holdsFillingPlayer(View view) {
        View player = OnScreen.view();
        if (player == null || !fills(player)) return false;
        for (ViewParent parent = player.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == view) return true;
        }
        return false;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of Twitch's "crop" display type. */
    static Object forceCrop() {
        return null;
    }
}
