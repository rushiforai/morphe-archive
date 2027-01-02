/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.ViewParents;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.ResourceUtils;

/**
 * The page behind the navigation bar, recorded from the render nodes of the views behind it. The pages scroll and
 * change in it by themselves. It only has to be recorded again when {@link #isOutdated(View)} finds that something it
 * copied changed: which views are behind the glass, where they are, or a view that holds a video ({@link
 * LiquidGlassLiveViews#liveStateHash(View)}).
 */
@RequiresApi(Build.VERSION_CODES.S)
public final class LiquidGlassBackdrop implements LiquidGlassEngine.Backdrop {

    /**
     * The views of the app that hold the player, and that darken the page while the player slides over it.
     */
    private static final int WATCH_PLAYER = ResourceUtils.getIdIdentifier("watch_player");
    private static final int SCRIM = ResourceUtils.getIdIdentifier("scrim_view");

    /**
     * Room around the glass view, more than the glass and the lens over it reach.
     */
    private static final int MARGIN = Dim.dp(72);

    private final RenderNode node = new RenderNode("LiquidGlassBackdrop");
    private final List<View> views = new ArrayList<>();
    private final int[] targetLocation = new int[2];
    private final int[] parentLocation = new int[2];
    private WeakReference<View> playerRef = new WeakReference<>(null);
    private int recordedHash;
    private final boolean excludeScrim;
    private final boolean insidePage;
    private final LiquidGlassLiveViews liveViews = new LiquidGlassLiveViews();
    @Nullable
    private final LiquidGlassLiveViews.SurfaceDrawer surfaces;
    private boolean blurred;

    LiquidGlassBackdrop(LiquidGlassCapsule.Kind kind) {
        excludeScrim = kind == LiquidGlassCapsule.Kind.NAVIGATION;
        insidePage = false;
        surfaces = null;
    }

    public LiquidGlassBackdrop(boolean insidePage, @Nullable LiquidGlassLiveViews.SurfaceDrawer surfaces) {
        this.insidePage = insidePage;
        this.surfaces = surfaces;
        excludeScrim = false;
    }

    public void setBlurred(boolean blur) {
        if (blur == blurred) return;
        blurred = blur;
        updateEffect();
    }

    private void updateEffect() {
        node.setRenderEffect(blurred
                ? RenderEffect.createBlurEffect(Dim.dp20, Dim.dp20, Shader.TileMode.CLAMP) : null);
    }

    /**
     * Exclude the player behind both capsules. The sliding player darkens the page behind the miniplayer but not
     * the navigation bar, which would otherwise turn black.
     *
     * @return A hash of everything that is copied from them.
     */
    private int collectViews(View target) {
        views.clear();
        LiquidGlassLiveViews.collectViewsBehind(target, findPlayer(target), insidePage, views);
        if (excludeScrim && SCRIM != 0) {
            views.removeIf(view -> view.getId() == SCRIM);
        }

        target.getLocationInWindow(targetLocation);
        int hash = BaseThemeUtils.getAppBackgroundColor();
        hash = 31 * hash + target.getWidth();
        hash = 31 * hash + target.getHeight();
        for (View view : views) {
            boolean holder = getSourceOffset(target, view);
            hash = 31 * hash + System.identityHashCode(view);
            hash = 31 * hash + parentLocation[0];
            hash = 31 * hash + parentLocation[1];
            hash = 31 * hash + (holder
                    ? System.identityHashCode(view.getBackground()) : LiquidGlassLiveViews.liveStateHash(view));
        }
        return surfaces == null ? hash : 31 * hash + surfaces.stateHash();
    }

    @Nullable
    private View findPlayer(View target) {
        View player = playerRef.get();
        if ((player == null || !player.isAttachedToWindow()) && WATCH_PLAYER != 0) {
            player = target.getRootView().findViewById(WATCH_PLAYER);
            playerRef = new WeakReference<>(player);
        }
        return player;
    }

    /**
     * @return Whether this is a holder. Its background starts at its own origin. A live child render node
     *         includes its position, so for that we only translate to its parent.
     */
    private boolean getSourceOffset(View target, View view) {
        if (insidePage && ViewParents.isInside(target, view)) {
            view.getLocationInWindow(parentLocation);
            parentLocation[0] -= targetLocation[0];
            parentLocation[1] -= targetLocation[1];
            return true;
        }
        View parent = ViewParents.parentOf(view);
        if (parent == null) return false;
        parent.getLocationInWindow(parentLocation);
        parentLocation[0] -= parent.getScrollX() + targetLocation[0];
        parentLocation[1] -= parent.getScrollY() + targetLocation[1];
        return false;
    }

    private boolean refreshIfCurrent(int hash) {
        if (!node.hasDisplayList() || hash != recordedHash) return false;
        // Updating child nodes does not invalidate their parent view and start another draw loop.
        liveViews.refreshBackgrounds();
        return true;
    }

    public boolean isOutdated(View target) {
        final int hash = collectViews(target);
        views.clear();
        return !refreshIfCurrent(hash);
    }

    /**
     * Records the page again if it is outdated.
     */
    public void update(View target) {
        final int hash = collectViews(target);
        try {
            if (refreshIfCurrent(hash)) return;

            node.setPosition(-MARGIN, -MARGIN, target.getWidth() + MARGIN, target.getHeight() + MARGIN);
            RecordingCanvas canvas = node.beginRecording();
            try {
                canvas.translate(MARGIN, MARGIN);
                for (View view : views) {
                    boolean holder = getSourceOffset(target, view);
                    final int saveCount = canvas.save();
                    canvas.translate(parentLocation[0], parentLocation[1]);
                    if (holder) {
                        liveViews.drawBackground(canvas, view);
                    } else {
                        liveViews.draw(canvas, view, surfaces);
                    }
                    canvas.restoreToCount(saveCount);
                }
                // The page has no background of its own everywhere, and the glass is never see-through.
                // Drawn below the page after it, as the app clears its window where a surface below the window is
                // shown, such as the light of the ambient mode, and that would also clear a color drawn before.
                canvas.drawColor(BaseThemeUtils.getAppBackgroundColor(), BlendMode.DST_OVER);
            } finally {
                node.endRecording();
                liveViews.finishRecording();
            }
            if (blurred && Build.VERSION.SDK_INT == Build.VERSION_CODES.S) updateEffect();
            recordedHash = hash;
        } finally {
            views.clear();
        }
    }

    /**
     * @param canvas A canvas that starts where the target starts.
     */
    @Override
    public void draw(Canvas canvas) {
        canvas.drawRenderNode(node);
    }

    /**
     * Lets go of the views, such as when the target is no longer shown.
     */
    public void clear() {
        node.discardDisplayList();
        liveViews.clear();
    }
}
