/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4621
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RenderNode;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.ui.ViewParents;
import app.morphe.extension.shared.utils.Utils;

/**
 * Finds the views behind the glass, and draws them from their {@link RenderNode}s, so they stay up to date in the glass
 * by themselves.
 */
@RequiresApi(Build.VERSION_CODES.S)
public final class LiquidGlassLiveViews {
    /** Draw a copy, never the actual surface, which would move playback into the backdrop. */
    public interface SurfaceDrawer {
        void drawSurface(Canvas canvas, View view);
        int stateHash();
    }

    private static int recordingDepth;

    public static boolean isRecording() {
        return recordingDepth != 0;
    }

    private static final Rect CLIP_BOUNDS = new Rect();
    private static final float[] MATRIX_VALUES = new float[9];

    /**
     * A group that contains a video or the refresh circle cannot be drawn from its own display list.
     * Keep its background live independently so an in-place change need not rebuild the child tree.
     */
    private static final class Background {
        private final RenderNode layer = new RenderNode("GlassBackground");
        private WeakReference<View> holder = new WeakReference<>(null);
        private int color;
        private int boundsHash;

        void record(View view) {
            if (holder.get() != view) holder = new WeakReference<>(view);
            Drawable background = view.getBackground();
            if (background == null || view.getWidth() == 0 || view.getHeight() == 0) {
                layer.discardDisplayList();
                return;
            }

            boundsHash = background.getBounds().hashCode();
            if (background instanceof ColorDrawable fill) color = fill.getColor();
            layer.setPosition(0, 0, view.getWidth(), view.getHeight());
            RecordingCanvas canvas = layer.beginRecording();
            try {
                background.draw(canvas);
            } finally {
                layer.endRecording();
            }
        }

        void refresh() {
            View view = holder.get();
            if (view == null) return;
            Drawable background = view.getBackground();
            if (background == null || !layer.hasDisplayList()
                    || view.getWidth() != layer.getWidth() || view.getHeight() != layer.getHeight()
                    || boundsHash != background.getBounds().hashCode()
                    || (background instanceof ColorDrawable fill && fill.getColor() != color)
                    || (view.isAttachedToWindow() && view.isDirty())) {
                record(view);
            }
        }
    }

    // Each retained capture owns its nodes. Reuse them in drawing order on the next recording.
    private final List<Background> backgrounds = new ArrayList<>();
    private int used;

    void drawBackground(Canvas canvas, View view) {
        if (used == backgrounds.size()) backgrounds.add(new Background());
        Background background = backgrounds.get(used++);
        background.record(view);
        canvas.drawRenderNode(background.layer);
    }

    void finishRecording() {
        while (backgrounds.size() > used) {
            backgrounds.remove(backgrounds.size() - 1).layer.discardDisplayList();
        }
        used = 0;
    }

    public void refreshBackgrounds() {
        for (int i = 0; i < backgrounds.size(); i++) backgrounds.get(i).refresh();
    }

    public void clear() {
        used = 0;
        finishRecording();
    }

    private static boolean isSurfaceView(View view) {
        return view instanceof SurfaceView || view instanceof TextureView;
    }

    private static boolean holdsSurfaceView(ViewGroup group) {
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            if (isSurfaceView(child) || (child instanceof ViewGroup childGroup && holdsSurfaceView(childGroup))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isDrawn(View child) {
        return !isSurfaceView(child) && child.getVisibility() == View.VISIBLE && child.getAlpha() > 0;
    }

    /**
     * Draws the background of a group on a canvas that is already moved by the scroll of the group, as in
     * View#updateDisplayListIfDirty, and clips the canvas for the children of the group.
     */
    private void drawBackgroundAndClip(Canvas canvas, ViewGroup group) {
        final int scrollX = group.getScrollX();
        final int scrollY = group.getScrollY();
        if (group.getBackground() != null) {
            // The background does not scroll, as in View#drawBackground.
            canvas.translate(scrollX, scrollY);
            drawBackground(canvas, group);
            canvas.translate(-scrollX, -scrollY);
        }
        if (group.getClipToPadding()) {
            canvas.clipRect(scrollX + group.getPaddingLeft(), scrollY + group.getPaddingTop(),
                    scrollX + group.getWidth() - group.getPaddingRight(),
                    scrollY + group.getHeight() - group.getPaddingBottom());
        }
    }

    /**
     * Moves the canvas from the parent of a view to the view, with its transformation, clip and alpha.
     *
     * @param clip If the parent clips its children.
     */
    private static void moveToChild(Canvas canvas, View child, boolean clip) {
        final int width = child.getWidth();
        final int height = child.getHeight();
        canvas.translate(child.getLeft(), child.getTop());
        canvas.concat(child.getMatrix());
        if (clip) canvas.clipRect(0, 0, width, height);
        if (child.getClipBounds(CLIP_BOUNDS)) canvas.clipRect(CLIP_BOUNDS);
        final float alpha = child.getAlpha();
        if (alpha < 1) canvas.saveLayerAlpha(0, 0, width, height, Math.round(255 * alpha));
    }

    /**
     * Draws a view with as little copied as possible, without the {@link SurfaceView}s and {@link TextureView}s in it.
     * A surface view moves its surface to where it is drawn, so a video drawn here too would be moved, and
     * Android 12 and 13 crash when the surface is moved from two places at once. Texture views share their
     * layer with every place they are drawn in.
     * <p>
     * A view that holds no such view is drawn from its own render node, so also its place, its size, its alpha and its
     * own drawing stay up to date by themselves. Only the groups that hold one are copied, see
     * {@link #liveStateHash(View)}.
     *
     * @param canvas A canvas that starts where the parent of the view starts, moved by the scroll of the parent.
     */
    public void draw(Canvas canvas, View view) {
        try {
            draw(canvas, view, null);
        } finally {
            finishRecording();
        }
    }

    void draw(Canvas canvas, View view, @Nullable SurfaceDrawer surfaces) {
        recordingDepth++;
        try {
            boolean clip = !(view.getParent() instanceof ViewGroup parent) || parent.getClipChildren();
            drawChild(canvas, view, clip, surfaces);
        } finally {
            recordingDepth--;
        }
    }

    private void drawChild(Canvas canvas, View view, boolean clip, @Nullable SurfaceDrawer surfaces) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0) return;
        if (isSurfaceView(view)) {
            if (surfaces != null) {
                final int save = canvas.save();
                moveToChild(canvas, view, clip);
                surfaces.drawSurface(canvas, view);
                canvas.restoreToCount(save);
            }
            return;
        }
        if (!(view instanceof ViewGroup group) || !holdsSurfaceView(group)) {
            RenderNodeDrawer.draw(canvas, view);
            return;
        }

        final int saveCount = canvas.save();
        moveToChild(canvas, group, clip);
        canvas.translate(-group.getScrollX(), -group.getScrollY());
        drawBackgroundAndClip(canvas, group);
        final boolean clipChildren = group.getClipChildren();
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            drawChild(canvas, group.getChildAt(i), clipChildren, surfaces);
        }
        canvas.restoreToCount(saveCount);
    }

    /**
     * Draws any view from its render node, as its parent does.
     */
    @SuppressLint("ViewConstructor")
    private static final class RenderNodeDrawer extends ViewGroup {
        @SuppressLint("StaticFieldLeak") // Holds the context of the app.
        private static final RenderNodeDrawer INSTANCE =
                new RenderNodeDrawer(Utils.getContext().getApplicationContext());

        private RenderNodeDrawer(Context context) {
            super(context);
            // A view outside the canvas is drawn too, as it can move without being drawn again.
            setClipChildren(false);
        }

        static void draw(Canvas canvas, View view) {
            INSTANCE.drawChild(canvas, view, view.getDrawingTime());
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            // Has no children.
        }
    }

    /**
     * A hash of what {@link #draw(Canvas, View)} copies of a view: the groups that hold a surface
     * view, with their place, transformation, alpha, background and scroll, and which children they draw.
     *
     * @return The hash, or 0 if nothing is copied.
     */
    public static int liveStateHash(View view) {
        if (!(view instanceof ViewGroup group)) return 0;

        boolean holdsSurfaceView = false;
        int hash = 1;
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            final boolean surface = isSurfaceView(child);
            final int childHash = surface ? 0 : liveStateHash(child);
            holdsSurfaceView |= surface || childHash != 0;
            if (isDrawn(child)) {
                hash = 31 * hash + System.identityHashCode(child);
                hash = 31 * hash + childHash;
            }
        }
        if (!holdsSurfaceView) return 0;

        group.getMatrix().getValues(MATRIX_VALUES);
        hash = 31 * hash + System.identityHashCode(group.getBackground());
        hash = 31 * hash + group.getScrollX();
        hash = 31 * hash + group.getScrollY();
        hash = 31 * hash + group.getLeft();
        hash = 31 * hash + group.getTop();
        hash = 31 * hash + group.getWidth();
        hash = 31 * hash + group.getHeight();
        hash = 31 * hash + Arrays.hashCode(MATRIX_VALUES);
        hash = 31 * hash + Float.floatToIntBits(group.getAlpha());
        return hash == 0 ? 1 : hash;
    }

    /**
     * Finds the views drawn before the target, which are behind it, in the order they are drawn.
     *
     * @param excluded A view that is left out, or null. Of a view that holds it, only what is drawn before it is added.
     */
    static void collectViewsBehind(View target, @Nullable View excluded, boolean insidePage, List<View> out) {
        View child = target;
        for (ViewParent parent = target.getParent(); parent instanceof ViewGroup group; parent = group.getParent()) {
            // The views before this group are drawn before the views already found.
            final int end = group.indexOfChild(child);
            if (insidePage && child == target) {
                // SwipeRefreshLayout adds its circle first but draws it after the feed.
                int index = 0;
                for (int position = 0, count = group.getChildCount(); position < count; position++) {
                    final int drawn = group.getChildDrawingOrder(position);
                    if (drawn == end) break;
                    index = addShownChildren(group, drawn, drawn + 1, excluded, out, index);
                }
            } else {
                addShownChildren(group, 0, end, excluded, out, 0);
            }
            if (insidePage && group.getBackground() != null) out.add(0, group);
            child = group;
        }
    }

    /**
     * @param end   The index of the first child that is not added.
     * @param index Where the children are added.
     * @return The index after the added children.
     */
    private static int addShownChildren(ViewGroup group, int start, int end, @Nullable View excluded,
                                        List<View> out, int index) {
        for (int i = start; i < end; i++) {
            View view = group.getChildAt(i);
            if (view.getVisibility() != View.VISIBLE || view.getWidth() <= 0 || view.getHeight() <= 0
                    || view.getAlpha() <= 0) {
                continue;
            }
            if (!ViewParents.isInside(excluded, view)) {
                out.add(index++, view);
            } else if (view != excluded && view instanceof ViewGroup holder) {
                index = addShownChildren(holder, 0, indexOfBranch(holder, excluded), excluded, out, index);
            }
        }
        return index;
    }

    /**
     * @return The index of the child that is or holds the view.
     */
    private static int indexOfBranch(ViewGroup group, View view) {
        View branch = view;
        while (branch.getParent() != group) {
            branch = (View) branch.getParent();
        }
        return group.indexOfChild(branch);
    }
}
