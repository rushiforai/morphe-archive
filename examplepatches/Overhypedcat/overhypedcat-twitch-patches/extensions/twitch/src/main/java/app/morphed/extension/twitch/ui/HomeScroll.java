package app.morphed.extension.twitch.ui;

import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;

import java.lang.ref.WeakReference;

import app.morphed.extension.twitch.App;
import app.morphed.extension.twitch.patches.DebugLog;

/**
 * Home's lists stay under the finger: for a while after a list there got its content, Twitch's script answers each
 * scroll of it with a jump back to the top, so a scroll begun right after the app's start was fought and its fling cut
 * off. Such a jump is dropped while the list is moving. An animated one (to the top on purpose) goes through.
 */
public final class HomeScroll {
    /** Around the lists of all of Home's tabs (discovery-feed-screen, the page's own id, is beside them). */
    static final String HOME = "home-tabs-pager";
    /** How long after a list's last move a jump still answers it (Twitch's script runs behind while the app starts). */
    static final long ANSWER_MS = 500;
    private static final long LOG_GAP_MS = 5_000;

    private static WeakReference<View> moving = new WeakReference<>(null);
    private static long movedAt;
    private static long loggedAt = Long.MIN_VALUE / 2;

    private HomeScroll() {
    }

    /** Injected: a list moves by a finger, or flung by one (main thread, each frame). */
    public static void moved(View list) {
        if (moving.get() != list) moving = new WeakReference<>(list);
        movedAt = SystemClock.uptimeMillis();
    }

    /** Injected: Twitch's script sends a list somewhere (main thread). Whether to leave it where it is. */
    public static boolean drop(View list, boolean animated) {
        try {
            long now = SystemClock.uptimeMillis();
            if (!answers(animated, moving.get() == list, now - movedAt) || !onHome(list)) return false;
            if (now - loggedAt >= LOG_GAP_MS) {
                loggedAt = now;
                DebugLog.log("Home: Twitch's jumps in a list being scrolled are dropped");
            }
            return true;
        } catch (Throwable t) {
            Log.e(App.TAG, "Checking a list's jump failed", t);
            return false; // (as Twitch does it)
        }
    }

    /** Whether a jump answers the list's own scrolling. */
    static boolean answers(boolean animated, boolean sameList, long sinceMoved) {
        return !animated && sameList && sinceMoved < ANSWER_MS;
    }

    private static boolean onHome(View list) {
        for (ViewParent parent = list.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (HOME.equals(InterfaceTweaks.testId(list.getContext(), (View) parent))) return true;
        }
        return false;
    }
}
