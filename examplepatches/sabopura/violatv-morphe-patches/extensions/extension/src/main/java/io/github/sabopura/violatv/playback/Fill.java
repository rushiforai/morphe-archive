package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.os.Build;
import android.view.View;
import android.view.ViewParent;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Features D12 (Fill the screen in landscape) and "Use the camera cutout area in landscape".
 * On a phone longer than 16:9, Twitch shows a landscape stream with black bars at the sides, and keeps the
 * screen's camera cutout empty.
 *  - While "Fill the screen in landscape" is on and the stream fills the screen in landscape, the player uses
 *    Twitch's own "crop" display (covering the screen, cutting a little at the top and bottom) and the stream
 *    screen drops its cutout padding.
 *  - While "Use the camera cutout area in landscape" is on, the stream screen drops its cutout padding in any
 *    landscape stream layout (including beside the chat), without cropping the video.
 * Upright, in picture in picture, in split screen and in feed previews, Twitch's own layout stays.
 */
public final class Fill {
    private static final int FEATURE = Features.PLAYBACK_FILL_SCREEN;
    private static final int CUTOUT = Features.PLAYBACK_IGNORE_CUTOUT;
    /** The player counts as filling the screen when it is at least this share of the screen's width. */
    static final float FULL = 0.9f;
    static int sdk = Build.VERSION.SDK_INT;
    private static boolean lastCut;
    private static WeakReference<View> lastPlayer = new WeakReference<>(null);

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
     * Hook (ReplaceCalls of setPadding in Twitch's full-screen insets listener): removes the camera cutout's side
     * padding around a landscape stream (or a filling player when only Fill screen is on), keeping any system bar
     * or keyboard inset. The padding is set once; its error goes on to Twitch as it would without ViolaTV.
     */
    public static void pad(View view, int left, int top, int right, int bottom) {
        boolean padding = false;
        int padLeft = left;
        int padRight = right;
        try {
            if (holdsCutoutPlayer(view)) {
                padLeft = keepBars(view, left, true);
                padRight = keepBars(view, right, false);
            }
            padding = true;
            view.setPadding(padLeft, top, padRight, bottom);
        } catch (Throwable error) {
            // An error of the padding is Twitch's; one before it, of the check, is ViolaTV's, and Twitch's padding follows.
            if (padding) throw error;
            Guard.failed(cutoutOn() ? CUTOUT : FEATURE, error);
            view.setPadding(left, top, right, bottom);
        }
    }

    /**
     * Re-applies the stream screen's insets when the switch, orientation or chat layout changes after the screen
     * was already laid out, so toggling takes effect without a restart or rotation.
     */
    static void sync(View player) {
        try {
            boolean want = wantsCutout(player);
            if (want != lastCut || (want && lastPlayer.get() != player)) {
                lastCut = want;
                lastPlayer = new WeakReference<>(player);
                player.requestApplyInsets();
            }
        } catch (Throwable error) {
            Guard.failed(cutoutOn() ? CUTOUT : FEATURE, error);
        }
    }

    /** Resets the tracked cutout state once the player leaves the window. */
    static void left() {
        lastCut = false;
        lastPlayer = new WeakReference<>(null);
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

    /**
     * Whether [player] is a landscape stream screen (full screen or beside the chat), out of picture in picture,
     * split screen and the mini player.
     */
    static boolean inLandscapeStream(View player) {
        if (player == null || !OnScreen.inTheatre(player)) return false;
        if (player.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE) return false;
        Activity activity = Landscape.activityOf(player.getContext());
        if (activity != null && (activity.isInPictureInPictureMode() || activity.isInMultiWindowMode())) return false;
        View root = player.getRootView();
        int width = root.getWidth();
        int height = root.getHeight();
        return (width > 0 && 2 * player.getWidth() >= width) || (height > 0 && 2 * player.getHeight() >= height);
    }

    static boolean wantsCutout(View player) {
        if (cutoutOn() && inLandscapeStream(player)) return true;
        return on() && fills(player);
    }

    static boolean holdsCutoutPlayer(View view) {
        View player = OnScreen.view();
        if (player == null || !isAncestor(view, player)) return false;
        boolean cut = wantsCutout(player);
        lastCut = cut;
        lastPlayer = new WeakReference<>(player);
        return cut;
    }

    private static boolean isAncestor(View view, View child) {
        for (ViewParent parent = child.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == view) return true;
        }
        return false;
    }

    /** Drops only the camera cutout part of [side], keeping any system bar, keyboard or caption bar inset on API 30+. */
    static int keepBars(View view, int side, boolean left) {
        if (side <= 0) return 0;
        if (sdk >= Build.VERSION_CODES.R) {
            WindowInsets root = view.getRootWindowInsets();
            if (root != null) {
                Insets bars = root.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime() | WindowInsets.Type.captionBar());
                return Math.min(side, left ? bars.left : bars.right);
            }
        }
        return 0;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    static boolean cutoutOn() {
        return Settings.enabled(CUTOUT) && !Guard.failed(CUTOUT);
    }

    /** A bridge: the patch fills this with a read of Twitch's "crop" display type. */
    static Object forceCrop() {
        return null;
    }
}
