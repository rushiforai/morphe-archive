package app.morphe.extension.syncforreddit.ui.haptics;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Haptics that follow a movement while it happens, rather than marking its end.
 *
 * <p>A drag is felt as detents spaced along it, the way a scroll wheel is: each step of the way
 * plays one. How fast the steps come decides how each sounds: a quick flick runs through crisp,
 * high ticks in a moment, and a slow pull spreads lower ones out, so a slow drag reads as heavy
 * and long and a fast one as light and short, from the same rule. A stretch is the opposite of a
 * detent run: the further it is pulled, the closer and stronger its ticks, as a band under tension.
 */
public final class Motion {
    /** How far a drag goes, as a share of the screen, between one detent and the next. */
    private static final float DRAG_STEP = 0.05f;

    /** Detents closer together than this are one, whatever the movement. */
    private static final long CLOSEST_MS = 20;

    /** Steps quicker than this read as a flick; slower than {@link #SLOW_MS}, as a pull. */
    private static final long QUICK_MS = 45;
    private static final long SLOW_MS = 110;

    private Motion() {}

    // ---- A drag to close: the post's swipe back, and the viewer's swipe away ----

    private static final class Drag {
        float last;
        long lastAt;
    }

    private static final Map<ViewGroup, Boolean> DRAGGABLE = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<ViewGroup, Drag> DRAGS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * One of Sync's drag-to-close layouts, as it is made: its first child is what is dragged,
     * sideways for a post and up or down for the viewer. It is watched every frame from the
     * moment it is on the screen.
     */
    public static void draggable(ViewGroup layout, boolean vertical) {
        if (!Haptics.isPatchIncluded() || layout == null) return;
        DRAGGABLE.put(layout, vertical);
        layout.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            private ViewTreeObserver.OnPreDrawListener listener;

            @Override
            public void onViewAttachedToWindow(View view) {
                listener = () -> {
                    frame(layout, vertical);
                    return true;
                };
                view.getViewTreeObserver().addOnPreDrawListener(listener);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                if (listener != null) {
                    view.getViewTreeObserver().removeOnPreDrawListener(listener);
                    listener = null;
                }
                DRAGS.remove(layout);
            }
        });
    }

    /** The post's swipe back, which drags sideways. */
    public static void draggableAcross(ViewGroup layout) {
        draggable(layout, false);
    }

    /** The viewer's swipe away, which drags up or down. */
    public static void draggableUpAndDown(ViewGroup layout) {
        draggable(layout, true);
    }

    private static void frame(ViewGroup layout, boolean vertical) {
        if (!Haptics.allows(vertical ? Haptics.SWIPE_AWAY : Haptics.SWIPE_BACK)
                || layout.getChildCount() == 0) {
            return;
        }
        View content = layout.getChildAt(0);
        float offset = vertical
                ? content.getTop() + content.getTranslationY() - layout.getScrollY()
                : content.getLeft() + content.getTranslationX() - layout.getScrollX();
        int size = vertical ? layout.getHeight() : layout.getWidth();
        if (size <= 0) return;
        moved(layout, Math.min(1f, Math.abs(offset) / size));
    }

    /** A drag at this share of the way to closed, on any frame. */
    static void moved(ViewGroup key, float fraction) {
        // Smooth where the phone can play it, detents where it cannot.
        if (Glide.can(key.getContext())) {
            Glide.drag(key.getContext(), key, fraction);
            return;
        }
        Drag drag = DRAGS.get(key);
        if (fraction < 0.01f) {
            // At rest, or put back: the next drag starts afresh.
            DRAGS.remove(key);
            return;
        }
        if (drag == null) {
            // The push begins: a light, crisp tick at once, so that even a flick, which is
            // gone within a frame or two, is felt as it happens.
            drag = new Drag();
            drag.lastAt = SystemClock.uptimeMillis();
            drag.last = fraction;
            DRAGS.put(key, drag);
            detent(key, 0, 0.4f);
            return;
        }
        if (fraction >= 0.98f) return;
        float step = fraction - drag.last;
        if (Math.abs(step) < DRAG_STEP) return;
        long now = SystemClock.uptimeMillis();
        long took = now - drag.lastAt;
        drag.last = fraction;
        drag.lastAt = now;
        if (step > 0) {
            // Further away: pushed harder the further it goes. Firm from the start, since a
            // finger dragging a whole screen across presses harder than a scroll.
            detent(key, took, 0.4f + 0.35f * fraction);
        } else {
            // Brought back: a lighter one, as the pressure comes off.
            detent(key, Math.max(took, SLOW_MS), 0.3f);
        }
    }

    /** One detent, its pitch chosen by how long the step took. */
    private static long lastDetent;

    private static void detent(View through, long took, float strength) {
        long now = SystemClock.uptimeMillis();
        if (now - lastDetent < CLOSEST_MS) return;
        lastDetent = now;
        // Clicks rather than ticks: a tick under a whole screen being dragged was not felt on a
        // Fold at any strength. A slow drag is a thud, the low, heavy one; anything quicker
        // is a click.
        int primitive = took >= SLOW_MS ? Shaped.THUD_ID : Shaped.CLICK_ID;
        play(through, primitive, Math.min(1f, strength));
    }

    @SuppressLint("NewApi")
    private static void play(View through, int primitive, float scale) {
        if (Shaped.single(through.getContext(), primitive, scale)) return;
        // A phone without the heavier primitives still gets something firmer than the plain
        // tick below.
        if (primitive != Shaped.CLICK_ID
                && Shaped.single(through.getContext(), Shaped.CLICK_ID, scale)) {
            return;
        }
        try {
            through.performHapticFeedback(Build.VERSION.SDK_INT >= 34
                    ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                    : HapticFeedbackConstants.CLOCK_TICK);
        } catch (Throwable ignored) {
            // Nothing to feel.
        }
    }

    // ---- A stretch: the predictive back gesture ----

    private static float stretchedTo;
    private static int stretchTicks;

    /** A back gesture begun. */
    public static void stretchStarted() {
        stretchedTo = 0f;
        stretchTicks = 0;
        Glide.ended(STRETCH);
    }

    /** What the back gesture's glide is kept under. */
    private static final Object STRETCH = new Object();

    /**
     * A back gesture pulled this far, from 0 to 1. The ticks come closer together and grow
     * stronger the further it is pulled, as a band does under tension.
     */
    public static void stretched(@Nullable View through, float progress) {
        if (!Haptics.allows(Haptics.BACK_GESTURE) || through == null) return;
        if (Glide.can(through.getContext())) {
            Glide.drag(through.getContext(), STRETCH, progress);
            if (progress > 0.02f) stretchTicks++;
            return;
        }
        // The gap to the next tick shrinks from a sixth of the way to a thirtieth.
        float gap = 0.16f - 0.13f * Math.min(1f, progress);
        if (progress < stretchedTo + gap) return;
        stretchedTo = progress;
        stretchTicks++;
        float scale = 0.3f + 0.45f * progress;
        play(through, progress < 0.5f ? Shaped.THUD_ID : Shaped.CLICK_ID, Math.min(1f, scale));
    }

    /** The gesture let go into closing: the band snaps. */
    public static void stretchReleased() {
        if (stretchTicks > 0) Haptics.felt(Haptics.SNAPPED, Haptics.BACK_GESTURE);
        stretchTicks = 0;
    }

    /** The gesture let go without closing: the band goes slack. */
    public static void stretchCancelled() {
        if (stretchTicks > 0) Haptics.felt(Haptics.SLACK, Haptics.BACK_GESTURE);
        stretchTicks = 0;
    }

    // ---- Scrolling past posts and comments ----

    private static final class Passing {
        WeakReference<View> under = new WeakReference<>(null);
    }

    private static final Map<View, Passing> LISTS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Boolean> WATCHED_WINDOWS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** When each window last looked for lists it had none of, so that looking stays cheap. */
    private static final Map<View, Long> LOOKED = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Watches a window's feeds and threads, so each post or comment passed is felt. */
    static void watchWindow(View decor) {
        if (decor == null || WATCHED_WINDOWS.containsKey(decor)) return;
        WATCHED_WINDOWS.put(decor, true);
        decor.getViewTreeObserver().addOnPreDrawListener(() -> {
            if (!hasListIn(decor)) {
                // A feed or a thread is made after its window, so it is looked for again
                // until it is there, twice a second at most.
                long now = SystemClock.uptimeMillis();
                Long last = LOOKED.get(decor);
                if (last == null || now - last > 500) {
                    LOOKED.put(decor, now);
                    findLists(decor);
                }
            }
            if (!LISTS.isEmpty()) scrolled(decor);
            return true;
        });
    }

    private static boolean hasListIn(View decor) {
        for (View list : LISTS.keySet()) {
            if (list.getRootView() == decor && list.isAttachedToWindow()) return true;
        }
        return false;
    }

    private static void findLists(View view) {
        if (view.getVisibility() != View.VISIBLE) return;
        String name = view.getClass().getName();
        if (name.endsWith(".PostsRecyclerView") || name.endsWith(".CommentsRecyclerView")) {
            if (!LISTS.containsKey(view)) LISTS.put(view, new Passing());
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) findLists(group.getChildAt(i));
        }
    }

    private static void scrolled(View decor) {
        if (!Haptics.allows(Haptics.SCROLL)) return;
        for (Map.Entry<View, Passing> entry : LISTS.entrySet()) {
            View list = entry.getKey();
            if (list.getRootView() != decor || !list.isShown()
                    || !(list instanceof ViewGroup)) {
                continue;
            }
            try {
                passed((ViewGroup) list, entry.getValue());
            } catch (Throwable ex) {
                Logger.printInfo(() -> "haptics: could not follow a scroll: " + ex);
            }
        }
    }

    /**
     * The row under the top of the list. When another one has taken its place, a post or a
     * comment has gone by: the way it went is read off where the old row is now.
     */
    private static void passed(ViewGroup list, Passing passing) {
        int line = list.getPaddingTop();
        View under = null;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child.getBottom() + child.getTranslationY() > line) {
                if (under == null || child.getTop() < under.getTop()) under = child;
            }
        }
        if (under == null) return;
        View was = passing.under.get();
        passing.under = new WeakReference<>(under);
        if (was == null || was == under) return;
        boolean down = was.getParent() != list || was.getTop() < under.getTop();
        // Down the list a soft low tick; back up it a firmer high one, so the two ways are told
        // apart without looking. Tuned on a Fold, where the high tick read the stronger of the
        // two at the same strength.
        play(list, down ? Shaped.LOW_TICK_ID : Shaped.TICK_ID, down ? 0.3f : 0.4f);
    }

    // ---- The video gestures: seeking sideways, and the volume up and down ----

    private static final Map<View, Long> SOUGHT_NOTCH = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Float> SOUGHT_PRECISION = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Integer> VOLUME_AT = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * A sideways drag seeking to this point, at this precision: how much of the video the same
     * sideways distance covers, 1 being normal, more being coarser, and less finer.
     *
     * <p>A notch every fortieth of the video, or every second where that is finer, at normal
     * precision, spaced by the precision so that the notches come at the same distance under the
     * finger whatever it is. What changes is their feel, as a gear does: coarse is a run of heavy
     * clicks, normal the ticks it always was, and finer and finest lighter and lighter. Forward,
     * the usual way, is the firmer of each pair. Moving into another precision is felt as a click
     * of its own, firmer going coarser.
     */
    public static void sought(@Nullable View player, long toMs, long durationMs, float precision) {
        if (player == null || !Haptics.allows(Haptics.SEEKING) || durationMs <= 0) return;
        Float wasPrecision = SOUGHT_PRECISION.put(player, precision);
        if (wasPrecision != null && wasPrecision != precision) {
            boolean coarser = precision > wasPrecision;
            play(player, coarser ? Shaped.THUD_ID : Shaped.CLICK_ID, coarser ? 0.7f : 0.5f);
            // The notches start afresh at the new spacing, rather than one firing at once.
            SOUGHT_NOTCH.remove(player);
        }
        long base = Math.max(1000, durationMs / 40);
        long notchMs = Math.max(100, Math.round(base * precision));
        long notch = toMs / notchMs;
        Long was = SOUGHT_NOTCH.put(player, notch);
        if (was == null || was == notch) return;
        boolean forward = notch > was;
        if (precision >= 2f) {
            play(player, Shaped.CLICK_ID, forward ? 0.7f : 0.55f);
        } else if (precision >= 1f) {
            // Tuned on a Fold, where the low tick reads the stronger of the two.
            play(player, forward ? Shaped.LOW_TICK_ID : Shaped.TICK_ID, forward ? 0.55f : 0.45f);
        } else if (precision >= 0.5f) {
            play(player, forward ? Shaped.LOW_TICK_ID : Shaped.TICK_ID, forward ? 0.4f : 0.32f);
        } else {
            play(player, Shaped.TICK_ID, forward ? 0.3f : 0.24f);
        }
    }

    /** The seek let go of, so the next starts afresh. */
    public static void seekEnded(@Nullable View player) {
        if (player != null) {
            SOUGHT_NOTCH.remove(player);
            SOUGHT_PRECISION.remove(player);
        }
    }

    /**
     * The volume moved by a drag, felt at each step it actually takes. Firmer than a scroll, since
     * the volume moves in steps rather than smoothly, and a little firmer going up.
     */
    public static void volumeAt(@Nullable View player, int startedAt, int step) {
        if (player == null || !Haptics.allows(Haptics.VOLUME)) return;
        Integer was = VOLUME_AT.put(player, step);
        if (was == null) was = startedAt;
        if (was == step) return;
        play(player, Shaped.CLICK_ID, step > was ? 0.6f : 0.5f);
    }

    /** The volume drag let go of. */
    public static void volumeEnded(@Nullable View player) {
        if (player != null) VOLUME_AT.remove(player);
    }

    // ---- Scrubbing through a video ----

    private static final Map<View, Integer> SCRUBBED_TO = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The video's position bar moved, by a finger or by playback. */
    public static void scrubbed(@Nullable View bar, int progress, boolean byFinger) {
        if (!byFinger || bar == null || !Haptics.allows(Haptics.SCRUBBING)) return;
        int max = bar instanceof android.widget.ProgressBar
                ? ((android.widget.ProgressBar) bar).getMax() : 0;
        if (max <= 0) return;
        // A detent every fortieth of the video, like the notches of a dial.
        int notch = progress * 40 / max;
        Integer was = SCRUBBED_TO.put(bar, notch);
        if (was == null || was == notch) return;
        play(bar, notch > was ? Shaped.LOW_TICK_ID : Shaped.TICK_ID, notch > was ? 0.5f : 0.4f);
    }
}
