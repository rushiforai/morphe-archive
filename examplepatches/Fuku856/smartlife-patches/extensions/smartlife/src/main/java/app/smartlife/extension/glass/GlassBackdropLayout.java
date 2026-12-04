package app.smartlife.extension.glass;

import android.content.Context;
import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewParent;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Replaces the {@code @android:id/tabcontent} FrameLayout of the home tab layout
 * (appshell_activity_multi_page_ex.xml). The patch swaps the element name, so this class is
 * inflated by the app itself.
 *
 * When liquid glass is on (Android 13+, hardware accelerated), the children are recorded into
 * a RenderNode that the glass bar samples as its backdrop, the same way BlurView's BlurTarget
 * does. When it is off, this is a plain FrameLayout.
 */
@SuppressWarnings("unused")
public final class GlassBackdropLayout extends FrameLayout {
    private final boolean enabled;
    private final Recorder recorder;
    /** Set once by LiquidGlass.install, so a later re-attach does not install it again. */
    GlassController controller;

    public GlassBackdropLayout(Context context) {
        this(context, null);
    }

    public GlassBackdropLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GlassBackdropLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        enabled = LiquidGlass.enabled();
        recorder = enabled && Build.VERSION.SDK_INT >= 33 && LiquidGlass.refraction()
                ? new Recorder() : null;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (enabled) LiquidGlass.install(this);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (recorder != null && canvas.isHardwareAccelerated()) {
            recorder.draw(this, canvas);
        } else {
            super.dispatchDraw(canvas);
        }
    }

    void drawChildren(Canvas canvas) {
        super.dispatchDraw(canvas);
    }

    /**
     * What the glass samples: the backgrounds of the ancestors behind this layout (the page
     * gradient and the window background are drawn there, not by the tabs), then the recorded
     * children. Null when recording is off (below Android 13, or disabled).
     */
    RenderNode backdropNode() {
        return recorder == null ? null : recorder.backdrop;
    }

    /**
     * Re-records the ancestor backgrounds behind the glass when they changed (a theme switch, a
     * background image that loads later), even if the tab content itself is not redrawn.
     * Called on every pre-draw; it only records when something changed.
     */
    void refreshBackdrop() {
        if (recorder != null && isAttachedToWindow()) recorder.refreshBackgrounds(this);
    }

    /** Kept in its own class so the RenderNode API is only resolved on Android 13+. */
    @TargetApi(33)
    private static final class Recorder {
        final RenderNode node = new RenderNode("SmartLife glass backdrop source");
        final RenderNode backdrop = new RenderNode("SmartLife glass backdrop with backgrounds");
        private final ArrayList<View> ancestors = new ArrayList<>();
        private final int[] layoutLocation = new int[2];
        private final int[] ancestorLocation = new int[2];
        /** What the recorded backgrounds looked like; the backdrop is re-recorded on a change. */
        private int backgroundsSignature;
        private int backdropWidth = -1;
        private int backdropHeight = -1;

        void draw(GlassBackdropLayout layout, Canvas canvas) {
            int width = layout.getWidth();
            int height = layout.getHeight();
            node.setPosition(0, 0, width, height);
            RecordingCanvas recording = node.beginRecording(width, height);
            try {
                layout.drawChildren(recording);
            } finally {
                node.endRecording();
            }
            canvas.drawRenderNode(node);
            // The backdrop refers to the children node, so it only has to be recorded again
            // when its size or the backgrounds behind it change.
            refreshBackgrounds(layout);
        }

        void refreshBackgrounds(GlassBackdropLayout layout) {
            if (!node.hasDisplayList()) return;
            int width = layout.getWidth();
            int height = layout.getHeight();
            collectAncestors(layout);
            int signature = backgroundsSignature(layout);
            if (width == backdropWidth && height == backdropHeight && signature == backgroundsSignature
                    && backdrop.hasDisplayList()) {
                return;
            }
            backdropWidth = width;
            backdropHeight = height;
            backgroundsSignature = signature;
            backdrop.setPosition(0, 0, width, height);
            RecordingCanvas behind = backdrop.beginRecording(width, height);
            try {
                drawAncestorBackgrounds(layout, behind);
                behind.drawRenderNode(node);
            } finally {
                backdrop.endRecording();
            }
        }

        /** The layout and its ancestors, innermost first. */
        private void collectAncestors(View layout) {
            ancestors.clear();
            ancestors.add(layout);  // Its own background is drawn outside dispatchDraw too.
            for (ViewParent parent = layout.getParent(); parent instanceof View; parent = parent.getParent()) {
                ancestors.add((View) parent);
            }
        }

        /**
         * A hash of everything that decides how the ancestor backgrounds are drawn: which
         * drawable, its bounds, alpha, level and state, the color of a plain color, and where the
         * ancestor sits relative to the layout.
         */
        private int backgroundsSignature(View layout) {
            layout.getLocationInWindow(layoutLocation);
            int hash = 17;
            for (int i = ancestors.size() - 1; i >= 0; i--) {
                View ancestor = ancestors.get(i);
                Drawable background = ancestor.getBackground();
                if (background == null || ancestor.getVisibility() != VISIBLE) continue;
                ancestor.getLocationInWindow(ancestorLocation);
                hash = 31 * hash + System.identityHashCode(background);
                hash = 31 * hash + background.getBounds().hashCode();
                hash = 31 * hash + background.getAlpha();
                hash = 31 * hash + background.getLevel();
                hash = 31 * hash + Arrays.hashCode(background.getState());
                if (background instanceof ColorDrawable) {
                    hash = 31 * hash + ((ColorDrawable) background).getColor();
                }
                hash = 31 * hash + (ancestorLocation[0] - layoutLocation[0]);
                hash = 31 * hash + (ancestorLocation[1] - layoutLocation[1]);
            }
            return hash;
        }

        /** Draws the backgrounds of the layout and its ancestors, outermost first, in place. */
        private void drawAncestorBackgrounds(View layout, Canvas canvas) {
            layout.getLocationInWindow(layoutLocation);
            for (int i = ancestors.size() - 1; i >= 0; i--) {
                View ancestor = ancestors.get(i);
                Drawable background = ancestor.getBackground();
                if (background == null || ancestor.getVisibility() != VISIBLE) continue;
                ancestor.getLocationInWindow(ancestorLocation);
                int save = canvas.save();
                canvas.translate(ancestorLocation[0] - layoutLocation[0], ancestorLocation[1] - layoutLocation[1]);
                background.draw(canvas);
                canvas.restoreToCount(save);
            }
        }
    }
}
