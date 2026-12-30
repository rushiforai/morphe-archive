/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Ported & fixed for Melo from crimera/piko#2432 by vippium.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.feed.rounded;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.AbsListView;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;

public final class RoundedCorners {
    static final int COVER_DEPTH = 8;
    static final float RADIUS_DP = 16f;

    private static final RoundedFrames kept = new RoundedFrames();
    private static final Map<View, Boolean> listened = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Integer> coveredChildren = Collections.synchronizedMap(new WeakHashMap<>());
    private static final View.OnLayoutChangeListener LAID_OUT =
            (frame, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                if ((right - left) == (oldRight - oldLeft)
                        && (bottom - top) == (oldBottom - oldTop)) {
                    Integer count = coveredChildren.get(frame);
                    int curCount = frame instanceof ViewGroup ? ((ViewGroup) frame).getChildCount() : 0;
                    if (count != null && count == curCount) return;
                }
                laidOut(frame);
            };

    private RoundedCorners() {
    }

    static boolean wanted() {
        return Boolean.TRUE.equals(SharedPref.getBooleanPref(Settings.ROUNDED_POST_CORNERS));
    }

    static float radiusDp() {
        return RoundedFrames.radiusDp(Settings.ROUNDED_POST_CORNER_RADIUS);
    }

    public static void refreshRadius() {
        try {
            if (!wanted()) return;
            kept.updateAll(radiusDp());
        } catch (Throwable ignored) {
        }
    }

    public static void made(Object holder) {
        try {
            boolean storyActive = StoryCorners.wanted() || !StoryCorners.isEmpty();
            boolean reelActive = ReelCorners.wanted() || !ReelCorners.isEmpty();
            boolean peekActive = CarouselPeek.wanted() || !CarouselPeek.isEmpty();
            boolean postWanted = wanted();
            if (!postWanted && !storyActive && !reelActive && !peekActive && kept.isEmpty()) return;

            Object frame = RoundedTargets.frame(holder);
            if (!(frame instanceof View)) return;
            View view = (View) frame;

            if (storyActive || reelActive || peekActive) {
                if (storyActive) StoryCorners.register();
                if (reelActive) ReelCorners.register();
                if (peekActive) CarouselPeek.register();
                RoundedViewWatcher.ensureRegistered();
                Activity owner = RoundedViewWatcher.ownerOf(view);
                if (owner != null) {
                    if (storyActive) StoryCorners.watch(owner);
                    if (reelActive) ReelCorners.watch(owner);
                    if (peekActive) CarouselPeek.watch(owner);
                }
            }
            if (CarouselPeek.wanted()) CarouselPeek.tryAttach(view);

            if (!postWanted) {
                if (!kept.isEmpty()) kept.putBack();
                return;
            }
            if (listened.put(view, Boolean.TRUE) == null) view.addOnLayoutChangeListener(LAID_OUT);
            kept.round(view, radiusDp() * view.getResources().getDisplayMetrics().density);
            laidOut(view);
        } catch (Throwable ignored) {
        }
    }

    static void laidOut(View frame) {
        try {
            if (!wanted()) {
                coveredChildren.remove(frame);
                if (!kept.isEmpty()) kept.putBack();
                return;
            }
            View cover = cover(frame);
            if (cover != null) {
                kept.round(cover, radiusDp() * cover.getResources().getDisplayMetrics().density);
                coveredChildren.put(frame, frame instanceof ViewGroup ? ((ViewGroup) frame).getChildCount() : 0);
            }
        } catch (Throwable ignored) {
        }
    }

    static View cover(View frame) {
        int width = frame.getWidth();
        int height = frame.getHeight();
        if (width <= 0 || height <= 0) return null;
        View found = null;
        View at = frame;
        for (int depth = 0; depth < COVER_DEPTH; depth++) {
            ViewParent parent = at.getParent();
            if (!(parent instanceof ViewGroup) || parent instanceof AbsListView) break;
            ViewGroup group = (ViewGroup) parent;
            if (group.getClass().getName().endsWith("RecyclerView")) break;
            if (at.getLeft() != 0 || at.getTop() != 0 || group.getWidth() != width || group.getHeight() != height) break;
            if (group.getChildCount() > 1) found = group;
            at = group;
        }
        return found;
    }
}
