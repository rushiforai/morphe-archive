package app.southstar21.extension.shared.liquidglass;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Draws the views under the glass into a recording, without drawing video SurfaceViews.
 * <p>
 * A SurfaceView's pixels live in a layer of their own, so in a recording of the view tree it is
 * a transparent hole anyway. But drawing its RenderNode into our recordings as well makes the
 * renderer see it at several positions per frame and move the surface twice every frame, two
 * more SurfaceFlinger transactions each time. Those moves come from the renderer's own threads,
 * two of them writing into the view's one transaction at once, which closed the app on some
 * phones. So a
 * subtree holding a visible SurfaceView is drawn by hand, group by group, leaving the
 * SurfaceView out. Every other subtree is drawn with {@link View#draw}, which reuses its
 * display lists.
 */
public final class Siblings {
    private static final String TAG = "LiquidGlass";

    private static final SurfaceFinder.Tree<View> VIEWS = new SurfaceFinder.Tree<View>() {
        @Override
        public boolean isSurface(View view) {
            return view instanceof SurfaceView;
        }

        @Override
        public int childCount(View view) {
            return view instanceof ViewGroup ? ((ViewGroup) view).getChildCount() : 0;
        }

        @Override
        public View childAt(View view, int index) {
            return ((ViewGroup) view).getChildAt(index);
        }

        @Override
        public View parent(View view) {
            return view.getParent() instanceof View ? (View) view.getParent() : null;
        }

        @Override
        public boolean isVisible(View view) {
            return view.getVisibility() == View.VISIBLE;
        }
    };

    /** A window's surfaces, and the listener that tells of its layouts. */
    private static final class Window implements ViewTreeObserver.OnGlobalLayoutListener {
        final SurfaceFinder<View> surfaces = new SurfaceFinder<>(VIEWS);
        private WeakReference<ViewTreeObserver> observer;

        @Override
        public void onGlobalLayout() {
            surfaces.laidOut();
        }

        /** Listens to {@code root}'s layouts: it gets another observer as it comes into a window or leaves it. */
        void listen(View root) {
            ViewTreeObserver now = root.getViewTreeObserver();
            if (observer != null && observer.get() == now && root.isAttachedToWindow()) return;
            now.removeOnGlobalLayoutListener(this);
            now.addOnGlobalLayoutListener(this);
            observer = new WeakReference<>(now);
            surfaces.laidOut();
        }
    }

    /** By the window's root view: a dialog's glass and the page's are drawn in the same frames. */
    private static final Map<View, Window> windows = new WeakHashMap<>();
    private static final Paint CLEAR = new Paint();
    private static boolean failureLogged;
    /** Optional hook invoked for each child recorded directly via the flattened path (loop detection). */
    public static volatile java.util.function.Consumer<View> onChildDrawn;

    static {
        CLEAR.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    }

    private Siblings() {}

    /**
     * Draws {@code child} (a child of the view being recorded) at its position, as
     * {@code translate(left + translationX, top + translationY)} and {@link View#draw} would.
     * The canvas is left as it was.
     */
    public static void draw(Canvas canvas, View child) {
        draw(canvas, child, false);
    }

    /**
     * As above. With {@code holes} each video's place is cleared, as the SurfaceView itself would
     * have: for a recording whose videos are filled in afterwards, or left open to show through.
     */
    public static void draw(Canvas canvas, View child, boolean holes) {
        int save = canvas.save();
        canvas.translate(child.getLeft() + child.getTranslationX(), child.getTop() + child.getTranslationY());
        try {
            if (child instanceof ViewGroup && holdsSurface(child)) {
                View root = child.getRootView();
                Set<View> holders = Collections.newSetFromMap(new IdentityHashMap<>());
                window(root).surfaces.holders(root, holders);
                drawContents(canvas, (ViewGroup) child, holes, holders);
                canvas.restoreToCount(save);
                return;
            }
        } catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                Log.w(TAG, "Drawing around a video surface failed, leaving its page out", e);
            }
            // Never drawn whole: the video's view would be in it.
            canvas.restoreToCount(save);
            return;
        }
        child.draw(canvas);
        canvas.restoreToCount(save);
    }

    /** What {@code group} draws itself, as {@link View#draw} does, but with its SurfaceViews left out. */
    private static void drawContents(Canvas canvas, ViewGroup group, boolean holes, Set<View> holders) {
        Drawable background = group.getBackground();
        if (background != null) background.draw(canvas);

        int save = canvas.save();
        int sx = group.getScrollX();
        int sy = group.getScrollY();
        canvas.translate(-sx, -sy);
        if (group.getClipChildren()) {
            boolean pad = group.getClipToPadding();
            canvas.clipRect(sx + (pad ? group.getPaddingLeft() : 0), sy + (pad ? group.getPaddingTop() : 0),
                    sx + group.getWidth() - (pad ? group.getPaddingRight() : 0),
                    sy + group.getHeight() - (pad ? group.getPaddingBottom() : 0));
        }
        // In index order: the drawing order hook is protected.
        for (int i = 0; i < group.getChildCount(); i++) {
            drawChild(canvas, group.getChildAt(i), holes, holders);
        }
        canvas.restoreToCount(save);

        Drawable foreground = group.getForeground();
        if (foreground != null) foreground.draw(canvas);
    }

    /** One child of a group being drawn by hand, in the group's content coordinates. */
    private static void drawChild(Canvas canvas, View child, boolean holes, Set<View> holders) {
        if (child.getVisibility() != View.VISIBLE || child instanceof SurfaceView && !holes) return;
        float alpha = child.getAlpha();
        if (alpha == 0f) return;
        int save = canvas.save();
        // The matrix holds the pivot, scale, rotation and translation already.
        canvas.translate(child.getLeft(), child.getTop());
        Matrix matrix = child.getMatrix();
        if (!matrix.isIdentity()) canvas.concat(matrix);
        Rect clipBounds = child.getClipBounds();
        if (clipBounds != null) canvas.clipRect(clipBounds);
        if (alpha < 1f) {
            canvas.saveLayerAlpha(0, 0, child.getWidth(), child.getHeight(), Math.round(alpha * 255));
        }
        if (child instanceof SurfaceView) {
            canvas.drawRect(0, 0, child.getWidth(), child.getHeight(), CLEAR);
        } else if (child instanceof ViewGroup && holders.contains(child)) {
            drawContents(canvas, (ViewGroup) child, holes, holders);
        } else {
            // Drawing a view leaves its own scroll to whoever draws it.
            java.util.function.Consumer<View> recorded = onChildDrawn;
            if (recorded != null) recorded.accept(child);
            canvas.translate(-child.getScrollX(), -child.getScrollY());
            child.draw(canvas);
        }
        canvas.restoreToCount(save);
    }

    /** Whether a visible SurfaceView is somewhere in {@code view}'s subtree. */
    public static boolean holdsSurface(View view) {
        View root = view.getRootView();
        return window(root).surfaces.holds(root, view);
    }

    /**
     * How often the visible SurfaceViews in {@code view}'s window changed. A recording holds the
     * page's views themselves, so a video that starts anywhere on it ends up in recordings made
     * before: they have to be made again when this changes, whatever they show.
     */
    public static int surfaceChanges(View view) {
        View root = view.getRootView();
        return window(root).surfaces.changes(root);
    }

    private static Window window(View root) {
        Window window = windows.get(root);
        if (window == null) windows.put(root, window = new Window());
        window.listen(root);
        return window;
    }
}
