package io.github.jordanwoodson.extension.shared.rumble;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Force landscape for Rumble: when a video opens, or the mini player opens into the page again, Lurk presses the
 * player's full screen button, which asks the display for landscape. Leaving full screen and closing the page are
 * Rumble's own from there. A page that stays open keeps the orientation the viewer gave it, also when autoplay moves
 * to the next video. On a tablet or an unfolded foldable that button doesn't turn anything, so it isn't pressed.
 */
@SuppressWarnings("unused")
public final class RumbleOrientation {
    static final String KEY = "force_landscape";
    /** The smallest width, in dp, from which Rumble treats a device as a tablet. */
    private static final int TABLET = 600;

    /** How long the page may take to settle after a move. */
    private static final long SETTLE_MILLIS = 500;
    /** How often Lurk looks whether the page has the opened video, and how many times. */
    private static final long LOOK_MILLIS = 100;
    private static final int LOOKS = 100;

    private static final Runnable TURN = RumbleOrientation::turn;
    /** The main thread's handler, made when the first page opens. */
    private static Handler main;
    /** The video that was tapped and whose page hasn't opened yet. */
    private static volatile Object opening;
    /** The page that opened and is about to turn, and its video. Main thread. */
    private static WeakReference<Object> page = new WeakReference<>(null);
    private static Object video;
    private static int looks;

    private RumbleOrientation() {
    }

    /** Injection point: the start of opening a video from a list, a link or the page's related videos. */
    public static void onOpen(Object video) {
        opening = on() ? video : null;
    }

    /**
     * Injection point: the start of the video page's move to a place: gone, the mini player or open. Returns the
     * place to move to. When the display is about to turn, the page opens at once instead of growing out of the mini
     * player, as Rumble opens it for a phone that is held sideways: turning in the middle of that closes it again.
     */
    public static Object onPlace(Object moving, Object place) {
        try {
            if (moving == null) return place;
            if (!expanded(place)) {
                forget();
                return place;
            }
            Object opened = opening;
            opening = null;
            if (opened == null && expanded(place(moving))) {
                // Rumble says so again when the page has settled, and again leaves the orientation to the phone.
                if (video != null) after(0);
                return place;
            }
            forget();
            if (!on() || !uprightPhone()) return place;
            Object target = opened != null ? opened : video(moving);
            if (target == null || vertical(target)) return place;
            page = new WeakReference<>(moving);
            video = target;
            looks = LOOKS;
            after(SETTLE_MILLIS);
            return expandedAtOnce();
        } catch (Throwable t) {
            Logger.d("orientation: " + t);
            return place;
        }
    }

    private static void after(long millis) {
        if (main == null) main = new Handler(Looper.getMainLooper());
        main.removeCallbacks(TURN);
        main.postDelayed(TURN, millis);
    }

    private static void forget() {
        if (main != null) main.removeCallbacks(TURN);
        page = new WeakReference<>(null);
        video = null;
    }

    private static void turn() {
        try {
            Object open = page.get();
            if (open == null || !on() || !expanded(place(open)) || !uprightPhone()) {
                forget();
                return;
            }
            // The page opens before it has the tapped video, and Rumble's button does nothing useful without one.
            Object shown = video(open);
            if (shown == null || !String.valueOf(id(video)).equals(id(shown))) {
                if (looks-- > 0) after(LOOK_MILLIS);
                else forget();
                return;
            }
            forget();
            Logger.d("orientation: full screen for a video");
            enterFullScreen(open);
        } catch (Throwable t) {
            Logger.d("orientation: " + t);
        }
    }

    private static boolean on() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    private static boolean uprightPhone() {
        Context context = Settings.appContext();
        if (context == null) return false;
        Configuration configuration = context.getResources().getConfiguration();
        return configuration.orientation == Configuration.ORIENTATION_PORTRAIT && configuration.smallestScreenWidthDp < TABLET;
    }

    // ---------------------------------------------------------------------------------------------
    // Replaced at patch time with reads and calls of the video page's view model.

    /** Where the page is now. */
    private static Object place(Object page) {
        return null;
    }

    /** Whether a place is the open page. */
    private static boolean expanded(Object place) {
        return false;
    }

    /** The open page, reached without an animation. */
    private static Object expandedAtOnce() {
        return null;
    }

    /** The page's video, or null until it has one. */
    private static Object video(Object page) {
        return null;
    }

    /** The video's id as its address has it. */
    private static String id(Object video) {
        return null;
    }

    private static boolean vertical(Object video) {
        return false;
    }

    /** What the player's full screen button does. */
    private static void enterFullScreen(Object page) {
    }
}
