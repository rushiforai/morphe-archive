package app.morphe.extension.syncforreddit.ui.glass;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.StateListAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The glass look's movement: things sinking a little as they are pressed and springing back, and
 * posts drifting up into place as they arrive on the screen.
 *
 * <p>Pressing is a {@link StateListAnimator}, which follows the view's own pressed state, so it
 * never takes a touch from Sync and needs no listener. Arriving is only ever started on a row
 * that nothing else is moving, so Sync's own animations of a feed being loaded or changed, and
 * this bundle's animation of a thread folding, are never fought over.
 */
final class GlassMotion {
    private static final long PRESS_MS = 110;
    private static final long RELEASE_MS = 260;

    /** How far below its place a post starts, how long it takes, and how far apart in a cascade. */
    private static final float ARRIVE_FROM_DP = 28;
    private static final float ARRIVE_SCALE = 0.96f;
    private static final long ARRIVE_MS = 380;
    private static final long CASCADE_MS = 45;
    private static final int CASCADE_MOST = 6;

    /** Material's emphasized deceleration, the curve modern Android settles things with. */
    private static final PathInterpolator SETTLE =
            new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    /** What was given each view, so it is given once, and so it can be taken back. */
    private static final Map<View, StateListAnimator> pressing = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, StateListAnimator> theirs = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The generation of the settings each view's press was made for. */
    private static final Map<View, Integer> madeFor = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** A length of time at the chosen speed. */
    private static long ms(long normal) {
        return Math.round(normal * GlassConfig.speed);
    }

    /** The rows each list was showing on the last frame, to tell the ones that have just arrived. */
    private static final Map<ViewGroup, Set<View>> showing = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private GlassMotion() {}

    /** Makes a view sink a little while it is pressed. */
    static void pressable(View view) {
        if (!GlassConfig.motion || !GlassConfig.press) {
            unpressable(view);
            return;
        }
        if (pressing.containsKey(view) && view.getStateListAnimator() == pressing.get(view)
                && Integer.valueOf(GlassConfig.generation).equals(madeFor.get(view))) {
            return;
        }
        madeFor.put(view, GlassConfig.generation);
        if (!pressing.containsKey(view)) {
            theirs.put(view, view.getStateListAnimator());
        }
        StateListAnimator press = new StateListAnimator();
        press.addState(new int[] {android.R.attr.state_pressed},
                scale(view, GlassConfig.pressedScale, ms(PRESS_MS), new DecelerateInterpolator()));
        press.addState(new int[0],
                scale(view, 1f, ms(RELEASE_MS), new OvershootInterpolator(2.2f)));
        pressing.put(view, press);
        view.setStateListAnimator(press);
    }

    static void unpressable(View view) {
        if (!pressing.containsKey(view)) {
            return;
        }
        pressing.remove(view);
        view.setStateListAnimator(theirs.remove(view));
        view.setScaleX(1f);
        view.setScaleY(1f);
    }

    private static AnimatorSet scale(View view, float to, long ms,
            android.animation.TimeInterpolator curve) {
        AnimatorSet set = new AnimatorSet();
        set.playTogether(ObjectAnimator.ofFloat(view, View.SCALE_X, to),
                ObjectAnimator.ofFloat(view, View.SCALE_Y, to));
        set.setDuration(ms);
        set.setInterpolator(curve);
        return set;
    }

    /**
     * Sends the rows of a list that were not there on the last frame up into place. Rows that
     * arrive together arrive a beat apart, top first, so a feed opening reads as a cascade.
     */
    static void arrive(ViewGroup list, float density) {
        if (!GlassConfig.motion || !GlassConfig.arrive) {
            forget(list);
            return;
        }
        Set<View> before = showing.get(list);
        Set<View> now = Collections.newSetFromMap(new WeakHashMap<>());
        int[] wereAt = tops.get(list);
        int[] nowAt = new int[list.getChildCount()];
        int arriving = 0;
        for (int at = 0; at < list.getChildCount(); at++) {
            View row = list.getChildAt(at);
            now.add(row);
            nowAt[at] = row.getTop();
            if (before == null || before.contains(row)) {
                continue;
            }
            // A row Sync has made again where one already stood, which it does to a row whose
            // preview starts playing, has not arrived: it grew out of its own place.
            if (stoodThere(wereAt, row.getTop())) {
                continue;
            }
            // Something else is already moving it: Sync's own animation of a change to the
            // feed, or a drag. Leave it be.
            if (row.getAlpha() != 1f || row.getTranslationY() != 0f
                    || row.getTranslationX() != 0f) {
                continue;
            }
            long delay = ms(Math.min(arriving, CASCADE_MOST) * CASCADE_MS);
            arriving++;
            String style = GlassConfig.arrival;
            boolean rise = style.startsWith("rise");
            boolean grow = style.equals("scale") || style.endsWith("scale");
            row.setTranslationY(rise ? ARRIVE_FROM_DP * density : 0f);
            row.setScaleX(grow ? ARRIVE_SCALE : 1f);
            row.setScaleY(grow ? ARRIVE_SCALE : 1f);
            row.setAlpha(0f);
            row.animate().translationY(0f).scaleX(1f).scaleY(1f).alpha(1f)
                    .setStartDelay(delay).setDuration(ms(ARRIVE_MS)).setInterpolator(SETTLE)
                    .withEndAction(() -> {
                        row.setTranslationY(0f);
                        row.setScaleX(1f);
                        row.setScaleY(1f);
                        row.setAlpha(1f);
                    })
                    .start();
        }
        // The first look at a list only takes note of what is there: a list already full when
        // first seen is one being come back to. One first seen empty cascades as it is filled.
        showing.put(list, now);
        tops.put(list, nowAt);
    }

    /** Where each list's rows stood on the last frame. */
    private static final java.util.Map<ViewGroup, int[]> tops = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static boolean stoodThere(int[] wereAt, int top) {
        if (wereAt == null) return false;
        for (int was : wereAt) {
            if (Math.abs(was - top) <= 2) return true;
        }
        return false;
    }

    /** Forgets a list, so the next time it is filled it cascades in again. */
    static void forget(ViewGroup list) {
        showing.remove(list);
        tops.remove(list);
    }
}
