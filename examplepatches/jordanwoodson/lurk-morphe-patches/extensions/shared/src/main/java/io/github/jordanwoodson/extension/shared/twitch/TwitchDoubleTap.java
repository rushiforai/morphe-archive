package io.github.jordanwoodson.extension.shared.twitch;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Double tap to seek: a double tap on the left or right third of a past broadcast skips back or forward, and each
 * further tap there skips again.
 *
 * The classic player's presenter for videos has this built in, with everything around it (the sides, further taps,
 * the wait before a single tap shows the controls), but only for signed-in accounts in an experiment that also
 * changes other gestures and the player's layout. The patch marks the three places that ask for the double tap
 * (ask), and the experiment's answer there becomes yes while the switch is on (gestures). Everything else that asks
 * keeps Twitch's answer, and the double tap in the middle and on live streams still changes the chat mode.
 */
@SuppressWarnings("unused")
public final class TwitchDoubleTap {
    static final String KEY = "double_tap_seek";

    /** Whether the next question about the experiment is about the double tap. Main thread, as everything here. */
    private static boolean asked;
    /** Whether the last double tap was allowed by Lurk alone: Twitch then shows nothing on the video. */
    private static boolean alone;

    private TwitchDoubleTap() {
    }

    private static boolean on() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    /** Injection point: right before the presenter asks whether its video gestures apply, for a tap. */
    public static void ask() {
        asked = true;
    }

    /** Injection point: Twitch's answer whether this account has the video gestures. */
    public static boolean gestures(boolean twitch) {
        boolean tap = asked;
        asked = false;
        if (!tap) return twitch;
        alone = !twitch && on();
        return twitch || alone;
    }

    /**
     * Injection point: the seconds skipped by the taps in a row on one side, in place of Twitch's 10 more for each.
     *
     * @param before the seconds before this tap
     * @param side   Twitch's enum constant, LEFT or RIGHT
     */
    public static int total(int before, Object side) {
        boolean back = side instanceof Enum && "LEFT".equals(((Enum<?>) side).name());
        int total = before + step(back);
        if (alone) show(back, total);
        return total;
    }

    /** One tap's seconds: the VOD skip interval, or Twitch's own for its buttons (its double tap has 10 for both). */
    static int step(boolean back) {
        if (!on()) return 10;
        return back ? -TwitchPlayer.seekBack(-10) : TwitchPlayer.seekForward(alone ? 30 : 10);
    }

    private static void show(boolean back, int seconds) {
        try {
            Activity activity = Settings.resumedActivity();
            if (activity == null || !(activity.getWindow().getDecorView() instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View video = TwitchPlayer.largestVideo(decor, null);
            if (video == null) return;
            Rect side = TwitchPlayer.rectIn(decor, video);
            int third = side.width() / 3;
            if (back) side.right = side.left + third;
            else side.left = side.right - third;
            String text = back ? Strings.format("-%d s", seconds) : Strings.format("+%d s", seconds);
            // As long as Twitch counts further taps.
            TwitchPlayer.showIndicatorBriefly(activity.getWindow(), video, text, side, 800);
        } catch (RuntimeException e) {
            Logger.d("double tap: " + e);
        }
    }
}
