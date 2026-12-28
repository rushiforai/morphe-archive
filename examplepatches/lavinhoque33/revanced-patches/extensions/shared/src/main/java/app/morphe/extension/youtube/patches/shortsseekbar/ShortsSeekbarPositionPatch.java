/*
 * Copyright 2026 Morphe.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.shortsseekbar;

import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.ui.Dim;

/**
 * Moves the seekbar of the Shorts player up, from where the app places it (0%) to near the top of the screen (100%),
 * and changes its side margins.
 * <p>
 * The app sets the position of the seekbar again during layout, swipes and animations,
 * so the position is set again before every draw.
 */
@SuppressWarnings("unused")
public final class ShortsSeekbarPositionPatch {

    private static final int reelTimeBarId = ResourceUtils.getIdIdentifier("reel_time_bar");
    private static final int timeBarReferenceId = ResourceUtils.getIdIdentifier("time_bar_reference_view");
    private static final int overlayContainerId = ResourceUtils.getIdIdentifier("reel_player_overlay_container");
    private static final int pageContainerId = ResourceUtils.getIdIdentifier("reel_player_page_container");

    private static final int statusBarHeightId =
            Resources.getSystem().getIdentifier("status_bar_height", "dimen", "android");

    /**
     * Space kept below the status bar when the seekbar is at the top.
     */
    private static final int TOP_SPACE_DP = 44;
    private static final int DEFAULT_STATUS_BAR_HEIGHT_DP = 28;
    private static final int SHORTS_CONTAINER_SEARCH_DEPTH = 8;
    private static final int CLIPPING_ANCESTOR_DEPTH = 6;

    // The wrapper owns the listener. Do not keep detached reels alive through its value in this map.
    private static final Map<ViewGroup, WeakReference<WrapperEnforcer>> wrappers = new WeakHashMap<>();
    private static final Map<ViewGroup, Clipping> clipping = new WeakHashMap<>();

    private ShortsSeekbarPositionPatch() {
    }

    /** Injection point. Also track default layouts so the first adjustment applies without reopening the reel. */
    public static void onInlineTimeBarWrapperLayout(ViewGroup wrapper) {
        WeakReference<WrapperEnforcer> existing = wrappers.get(wrapper);
        if (existing != null) {
            WrapperEnforcer listener = existing.get();
            if (listener != null) {
                listener.searchForReference = true;
                return;
            }
        }
        if (!isShortsWrapper(wrapper)) return;

        WrapperEnforcer listener = new WrapperEnforcer(wrapper);
        wrappers.put(wrapper, new WeakReference<>(listener));
        wrapper.addOnAttachStateChangeListener(listener);
        listener.refresh();
    }

    public static void refreshShortsSeekbar() {
        for (WeakReference<WrapperEnforcer> ref : wrappers.values()) {
            WrapperEnforcer listener = ref.get();
            if (listener != null) listener.refresh();
        }
    }

    private static boolean isShortsWrapper(ViewGroup wrapper) {
        if (reelTimeBarId != 0 && wrapper.getId() == reelTimeBarId) {
            return true;
        }
        ViewParent parent = wrapper.getParent();
        for (int i = 0; i < SHORTS_CONTAINER_SEARCH_DEPTH && parent instanceof View parentView; i++) {
            final int id = parentView.getId();
            if ((overlayContainerId != 0 && id == overlayContainerId)
                    || (pageContainerId != 0 && id == pageContainerId)) {
                return true;
            }
            parent = parentView.getParent();
        }
        return false;
    }

    // Adjacent reels can share ancestors while paging. Restore clipping only after the last one lets go.
    private static final class Clipping {
        final boolean children;
        final boolean padding;
        int users;

        Clipping(ViewGroup group) {
            children = group.getClipChildren();
            padding = group.getClipToPadding();
            group.setClipChildren(false);
            group.setClipToPadding(false);
        }
    }

    private static final class WrapperEnforcer implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener {
        private final ViewGroup wrapper;
        private final int[] location = new int[2];
        private final ViewGroup[] ancestors = new ViewGroup[CLIPPING_ANCESTOR_DEPTH + 1];
        private boolean listening;
        private View moved;
        private float originalY;
        private float appliedY;
        private View reference;
        private boolean searchForReference;
        private int originalLeft;
        private int originalRight;

        WrapperEnforcer(ViewGroup wrapper) {
            this.wrapper = wrapper;
        }

        void refresh() {
            if (!wrapper.isAttachedToWindow()) return;
            if (!ShortsSeekbarSettings.isSeekbarChanged()) {
                stop();
                return;
            }

            searchForReference = true;
            if (!listening) {
                listening = true;
                wrapper.getViewTreeObserver().addOnPreDrawListener(this);
            }
            wrapper.invalidate();
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            refresh();
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            stop();
        }

        private void stop() {
            if (!listening) return;

            listening = false;
            wrapper.getViewTreeObserver().removeOnPreDrawListener(this);
            restorePosition();
            restoreMargins();
        }

        @Override
        public boolean onPreDraw() {
            if (ShortsSeekbarSettings.yOffsetPercent > 0) {
                moveBar();
            } else {
                restorePosition();
            }

            if (ShortsSeekbarSettings.sideMarginDp > 0) {
                adjustMargins();
            } else {
                restoreMargins();
            }
            return true;
        }

        private void moveBar() {
            int height = wrapper.getRootView().getHeight();
            if (height <= 0) return;

            // Full-height wrappers dispatch touches to the child. Moving both would double the offset.
            View target = wrapper.getHeight() > height / 2 ? wrapper.getChildAt(0) : wrapper;
            if (target != moved) restorePosition();
            if (target == null || target.getHeight() <= 0) return;

            if (moved == null) {
                moved = target;
                originalY = target.getTranslationY();
                allowOverflow();
            } else if (target.getTranslationY() != appliedY) {
                originalY = target.getTranslationY();
            }

            // Window coordinates also work in split screen. Use the actual laid-out position, including
            // any space reserved by the navigation bar, not a second estimate of the navigation inset.
            target.getLocationInWindow(location);
            int naturalTop = location[1] - Math.round(target.getTranslationY()) + Math.round(originalY);
            int safeTop = getStatusBarHeight(wrapper.getResources()) + Dim.dp(TOP_SPACE_DP);
            appliedY = originalY - SeekbarGeometry.lift(naturalTop, safeTop, ShortsSeekbarSettings.yOffsetPercent);
            if (target.getTranslationY() != appliedY) target.setTranslationY(appliedY);
        }

        private void allowOverflow() {
            ViewGroup group = wrapper;
            for (int i = 0; i < ancestors.length; i++) {
                ancestors[i] = group;
                clipping.computeIfAbsent(group, Clipping::new).users++;
                if (!(group.getParent() instanceof ViewGroup parent)) break;
                group = parent;
            }
        }

        private void restorePosition() {
            if (moved == null) return;
            if (moved.getTranslationY() == appliedY) moved.setTranslationY(originalY);
            moved = null;

            for (int i = 0; i < ancestors.length && ancestors[i] != null; i++) {
                ViewGroup group = ancestors[i];
                ancestors[i] = null;
                Clipping saved = clipping.get(group);
                if (--saved.users == 0) {
                    clipping.remove(group);
                    group.setClipChildren(saved.children);
                    group.setClipToPadding(saved.padding);
                }
            }
        }

        @Nullable
        private View findReference() {
            // Search locally before reaching the window: adjacent Shorts use the same reference id.
            View container = wrapper;
            while (true) {
                View anchor = container.findViewById(timeBarReferenceId);
                if (anchor != null || container.getId() == pageContainerId) return anchor;
                if (!(container.getParent() instanceof View parent)) return null;
                container = parent;
            }
        }

        private void adjustMargins() {
            if (reference != null && !reference.isAttachedToWindow()) {
                restoreMargins();
                searchForReference = true;
            }

            if (reference == null) {
                // A reel without a time bar anchor should not rescan its entire hierarchy every frame.
                if (!searchForReference) return;
                searchForReference = false;
                View anchor = findReference();
                if (anchor == null || !(anchor.getLayoutParams() instanceof ViewGroup.MarginLayoutParams params)) {
                    return;
                }
                reference = anchor;
                originalLeft = params.leftMargin;
                originalRight = params.rightMargin;
            }

            int margin = Dim.dp(ShortsSeekbarSettings.sideMarginDp);
            setMargins(margin, margin);
        }

        private void restoreMargins() {
            if (reference == null) return;
            setMargins(originalLeft, originalRight);
            reference = null;
        }

        private void setMargins(int left, int right) {
            if (!(reference.getLayoutParams() instanceof ViewGroup.MarginLayoutParams params)) return;
            if (params.leftMargin == left && params.rightMargin == right) return;

            params.leftMargin = left;
            params.rightMargin = right;
            reference.setLayoutParams(params);
        }
    }

    private static int getStatusBarHeight(Resources resources) {
        return statusBarHeightId > 0
                ? resources.getDimensionPixelSize(statusBarHeightId)
                : Dim.dp(DEFAULT_STATUS_BAR_HEIGHT_DP);
    }
}
