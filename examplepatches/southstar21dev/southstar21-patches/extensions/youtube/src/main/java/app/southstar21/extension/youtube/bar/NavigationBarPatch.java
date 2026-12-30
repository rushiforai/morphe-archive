package app.southstar21.extension.youtube.bar;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.FloatingBar;
import app.southstar21.extension.youtube.YouTubeHooks;
import app.southstar21.extension.youtube.compat.Compatibility;

/**
 * What YouTube asks while it builds and moves its bar. YouTube can lay its pages out behind its own
 * bar, which it does for some accounts, by server flags. These turn that on for everyone, and make its
 * bar as high as ours: the room at the end of lists, the mini player's place and how far the bar slides
 * out of the way all come from that height.
 */
@SuppressWarnings("unused")
public final class NavigationBarPatch {
    /**
     * Whether this start has our bar, decided once: YouTube reads the flags below all through its
     * run, and pages laid out by different answers wouldn't fit each other.
     */
    static volatile Boolean active;
    /** Ours failed and YouTube's bar is back. The flags stay as they were: its pages are laid out by them. */
    private static boolean stopped;
    /** For the height, which is asked for without one. */
    private static Context context;
    /** Whether the page on screen goes on behind the bar. Shorts doesn't. */
    private static boolean pagesBehind = true;

    private NavigationBarPatch() {
    }

    /** Returns true once the patch is applied. */
    public static boolean isIncluded() {
        return false;
    }

    /** Decides whether our bar is in, before YouTube reads any of the flags. */
    public static void decide(Context activity) {
        if (active != null) return;
        context = activity.getApplicationContext();
        active = isIncluded() && BarSettings.ON.get() && !Compatibility.barYields(activity);
        if (!active) Log.i(YouTubeHooks.TAG, "Navigation bar: YouTube's is left alone");
    }

    /** Whether our bar is in. False until decided: a flag read before the main screen stays as it is. */
    static boolean active() {
        Boolean decided = active;
        return decided != null && decided;
    }

    // region Flags, each with YouTube's (or Morphe Patches') own answer

    /** Pages end at the bottom of the screen, with the bar's room as padding in their lists. */
    public static boolean pagesBehindBar(boolean original) {
        return active() || original;
    }

    /** The bar tells the pages they can be seen through it, which the flag above needs. */
    public static boolean translucentStyle(boolean original) {
        return active() || original;
    }

    /**
     * YouTube's own blurred background, which draws the whole page a second time for every frame
     * of the bar. Ours takes its place, and the style above does without it.
     */
    public static boolean frostedBackground(boolean original) {
        return !active() && original;
    }

    /**
     * The bar and the pages leave the room for Android's navigation buttons themselves. Only right
     * when the window goes on behind those: always from Android 15 on, before that as YouTube says.
     */
    public static boolean coversSystemButtons(boolean original) {
        return original || (active() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM);
    }

    // endregion

    /** The bar's height wherever YouTube asks for its own, without the navigation bar under it. */
    public static int barHeight(int original) {
        try {
            if (active() && !stopped) return Math.max(original, FloatingBar.height(context));
        } catch (Throwable t) {
            Log.e(YouTubeHooks.TAG, "The bar's height is unknown", t);
        }
        return original;
    }

    // region Hiding while scrolling: ours decides while its Shrink while scrolling is on

    /** Whether scrolling is our bar's: YouTube and Morphe Patches leave theirs where it is then. */
    private static boolean decidesOnScroll() {
        return active() && !stopped && BarSettings.SHRINK_ON_SCROLL.get() && YouTubeNavBar.isUp();
    }

    /** How far a feed scrolls at once before YouTube slides its bar away, for the accounts where it does. */
    public static int hidesAfter(int original) {
        try {
            return decidesOnScroll() ? Integer.MAX_VALUE : original;
        } catch (Throwable t) {
            return original;
        }
    }

    /**
     * What Morphe Patches, which slide the bar away on their own, hear of a list that scrolled by
     * {@code dy}: nothing while ours decides. If they have it away from before that, far enough back
     * for them to bring it in again.
     */
    public static int scrolledBy(int dy) {
        try {
            if (!decidesOnScroll()) return dy;
            return YouTubeNavBar.isSlidAway() ? -FAR : 0;
        } catch (Throwable t) {
            return dy;
        }
    }

    /** Any list of the app scrolled by {@code dy} px, more than 0 towards its end. 0 as it is laid out. */
    public static void onListScrolled(View list, int dy) {
        try {
            if (decidesOnScroll()) YouTubeNavBar.onListScrolled(list, dy);
        } catch (Throwable t) {
            Log.e(YouTubeHooks.TAG, "The bar doesn't follow the list", t);
        }
    }

    /** Further than any touch slop, in px. */
    private static final int FAR = 10_000;

    // endregion

    // region What stands above the bar: the mini player and messages

    /** YouTube's lists of what is at the bottom of the screen and how high, each with the bar's own height there. */
    private static final Map<Object, Integer> bottomHeights = new WeakHashMap<>();
    private static Enum<?> barAtBottom;
    private static boolean away;

    /** YouTube notes how high something at the bottom of the screen is. The bar has no height while ours is hidden. */
    public static int bottomHeight(Object heights, Enum<?> what, int height) {
        try {
            if (what != barAtBottom) {
                if (what == null || !"PIVOT_BAR".equals(what.name())) return height;
                barAtBottom = what;
            }
            bottomHeights.put(heights, height);
            return away ? 0 : height;
        } catch (Throwable t) {
            return height;
        }
    }

    /** Our bar hid itself, or is on its way back: what stands on it goes down and up with it. */
    static void setAway(boolean gone) {
        if (away == gone) return;
        away = gone;
        if (barAtBottom == null) return;
        // Noted again as it's set, through the method above.
        for (Map.Entry<Object, Integer> one : new ArrayList<>(bottomHeights.entrySet())) {
            if (one.getKey() != null) setBottomHeight(one.getKey(), barAtBottom, one.getValue());
        }
    }

    /** Notes a height as YouTube does. The patch fills this in. */
    static void setBottomHeight(Object heights, Enum<?> what, int height) {
    }

    // endregion

    /** Gives YouTube's bar another height, without the navigation bar under it. The patch fills this in. */
    static void setBarHeight(View bar, int height) {
    }

    /** Called whenever YouTube gives the bar's room on to the pages, the mini player and the messages above the bar. */
    public static void onRoom(int height, boolean behind) {
        // Without the bar there is nothing to be behind of: what it was counts until it's back.
        if (height > 0) pagesBehind = behind;
    }

    /** Whether the page on screen can be seen through the bar, or ends above it, as Shorts does. */
    static boolean pagesBehind() {
        return pagesBehind;
    }

    /** False for a touch on YouTube's bar, which nobody sees: it's for what is behind it. */
    public static boolean takesTouches(View bar) {
        try {
            return !YouTubeNavBar.replaces(bar);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void onMainActivityReady(Activity activity) {
        if (active() && !stopped) YouTubeNavBar.putUp(activity);
    }

    static void onStopped() {
        stopped = true;
        setAway(false);
    }
}
