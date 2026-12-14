package app.aqua.extension.messenger.ui;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.aqua.extension.messenger.settings.MessengerPrefs;

/**
 * HushMessenger-style native bottom tab bar controller for Messenger:
 * <ul>
 *   <li>Unlocks Messenger's native floating pill tab bar ({@link #floatingTabBar(boolean)}).</li>
 *   <li>Enables native overlay & scroll-away auto-hide while scrolling Chats
 *       ({@link #tabBarOverlay(boolean)}, {@link #tabBarScrollAway(boolean)}).</li>
 *   <li>Renders a frosted see-through pill ({@link #pillColor(int)}, {@link #pillView(View)}):
 *       scales the pill fill/hairline/shadow alpha so chats show through, and on Android 12+
 *       attaches a hardware GPU {@link RenderNode} + {@link RenderEffect} blur clipped to the
 *       pill's own rounded {@link ViewOutlineProvider}.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class MessengerLiquidGlassNavBar {
    /** Blur radius in dp behind the frosted floating pill (wide enough to soften text, keeps color). */
    private static final float BLUR_RADIUS_DP = 20f;
    /** Alpha share kept over the GPU blur on Android 12+ (75%). */
    private static final int FROST_ALPHA_PERCENT = 75;
    /** Alpha share kept on Android <12 without GPU blur (70%). */
    private static final int STANDARD_ALPHA_PERCENT = 70;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<View> KNOWN_PILLS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> WATCHED_LISTENERS = Collections.newSetFromMap(new WeakHashMap<>());

    private MessengerLiquidGlassNavBar() { }

    public static boolean isFloatingEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.LIQUID_GLASS_NAV_BAR,
            MessengerPrefs.DEFAULT_LIQUID_GLASS_NAV_BAR
        );
    }

    public static boolean isSeeThroughEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.SEE_THROUGH_TAB_BAR,
            MessengerPrefs.DEFAULT_SEE_THROUGH_TAB_BAR
        );
    }

    public static boolean isScrollAwayEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.TAB_BAR_SCROLL_AWAY,
            MessengerPrefs.DEFAULT_TAB_BAR_SCROLL_AWAY
        );
    }

    /** Gate for Messenger's native floating pill tab bar in the tab fragment builder. */
    public static boolean floatingTabBar(boolean stock) {
        try {
            return isFloatingEnabled() || stock;
        } catch (Throwable ignored) {
            return stock;
        }
    }

    /** Gate for placing the bottom tab bar in an overlay so it can slide away on scroll. */
    public static boolean tabBarOverlay(boolean stock) {
        try {
            return isScrollAwayEnabled() || stock;
        } catch (Throwable ignored) {
            return stock;
        }
    }

    /** Gate for allowing the Chats page and tab frame to slide the tab bar away while scrolling. */
    public static boolean tabBarScrollAway(boolean stock) {
        try {
            return isScrollAwayEnabled() || stock;
        } catch (Throwable ignored) {
            return stock;
        }
    }

    /**
     * Adjusts one of the floating pill's paint colors (fill, stroke hairline, ambient/spot shadow)
     * to be translucent so the blurred chats behind it show through cleanly.
     */
    public static int pillColor(int color) {
        try {
            if (!isSeeThroughEnabled()) return color;
            int percent = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? FROST_ALPHA_PERCENT
                : STANDARD_ALPHA_PERCENT;
            return withAlpha(color, percent);
        } catch (Throwable ignored) {
            return color;
        }
    }

    /**
     * Called with the floating pill's container view right before its shadow color is set.
     * On Android 12+, attaches a GPU {@link Frost} backdrop drawable clipped to the pill's rounded
     * outline when see-through is enabled, and removes it when disabled.
     */
    public static void pillView(View view) {
        try {
            if (view == null) return;
            synchronized (KNOWN_PILLS) {
                KNOWN_PILLS.add(view);
            }
            applyFrost(view);
        } catch (Throwable ignored) {
        }
    }

    /** Called live from Aqua Settings when the Frosted pill toggle changes. */
    public static void refreshAll() {
        MAIN.post(() -> {
            View[] pills;
            synchronized (KNOWN_PILLS) {
                pills = KNOWN_PILLS.toArray(new View[0]);
            }
            for (View pill : pills) {
                if (pill == null) continue;
                try {
                    applyFrost(pill);
                    pill.invalidate();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void applyFrost(View view) {
        Drawable now = view.getBackground();
        if (!isSeeThroughEnabled() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (now instanceof Frost) {
                view.setBackground(null);
            }
            return;
        }
        if (now instanceof Frost) {
            view.invalidate();
            return;
        }
        // Messenger's floating pill is a ViewGroup whose child draws the GradientDrawable fill,
        // leaving the container's own background null. Only attach Frost when unused.
        if (now != null) return;
        view.setBackground(new Frost(view));
        watch(view);
    }

    private static int withAlpha(int color, int percent) {
        int alpha = Math.round((color >>> 24) * percent / 100f);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static void watch(View pill) {
        synchronized (WATCHED_LISTENERS) {
            if (!WATCHED_LISTENERS.add(pill)) return;
        }
        ViewTreeObserver.OnScrollChangedListener onScroll = () -> redraw(pill);
        ViewTreeObserver.OnGlobalLayoutListener onLayout = () -> redraw(pill);
        pill.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View attached) {
                ViewTreeObserver observer = attached.getViewTreeObserver();
                observer.addOnScrollChangedListener(onScroll);
                observer.addOnGlobalLayoutListener(onLayout);
            }

            @Override
            public void onViewDetachedFromWindow(View detached) {
                ViewTreeObserver observer = detached.getViewTreeObserver();
                observer.removeOnScrollChangedListener(onScroll);
                observer.removeOnGlobalLayoutListener(onLayout);
            }
        });
        if (pill.isAttachedToWindow()) {
            ViewTreeObserver observer = pill.getViewTreeObserver();
            observer.addOnScrollChangedListener(onScroll);
            observer.addOnGlobalLayoutListener(onLayout);
        }
    }

    private static void redraw(View pill) {
        if (pill.getBackground() instanceof Frost) {
            pill.invalidate();
        }
    }

    /**
     * Finds the view drawn directly behind {@code pill} at its center point: walks up from
     * {@code pill} checking earlier siblings, preferring a populated {@link ViewGroup} (the tab
     * page / chat list) over a bare backdrop view.
     */
    private static View behindOf(View pill) {
        int[] at = new int[2];
        pill.getLocationOnScreen(at);
        int x = at[0] + pill.getWidth() / 2;
        int y = at[1] + pill.getHeight() / 2;
        View child = pill;
        for (ViewParent parent = pill.getParent();
             parent instanceof ViewGroup;
             child = (View) parent, parent = parent.getParent()) {
            ViewGroup group = (ViewGroup) parent;
            View plain = null;
            for (int i = group.indexOfChild(child) - 1; i >= 0; i--) {
                View below = group.getChildAt(i);
                if (below == null || below.getVisibility() != View.VISIBLE || !holds(below, x, y)) {
                    continue;
                }
                if (below instanceof ViewGroup && ((ViewGroup) below).getChildCount() > 0) {
                    return below;
                }
                if (plain == null) plain = below;
            }
            if (plain != null) return plain;
        }
        return null;
    }

    private static boolean holds(View view, int x, int y) {
        if (view.getWidth() <= 0 || view.getHeight() <= 0) return false;
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return x >= at[0] && x < at[0] + view.getWidth()
            && y >= at[1] && y < at[1] + view.getHeight();
    }

    private static Integer baseColour(View source) {
        for (ViewParent at = source.getParent(); at instanceof View; at = at.getParent()) {
            Drawable bg = ((View) at).getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                if (Color.alpha(color) == 0xFF) return color;
            }
        }
        return null;
    }

    /**
     * GPU-blurred backdrop clipped to the pill's own {@link ViewOutlineProvider} rounded rect.
     */
    @TargetApi(Build.VERSION_CODES.S)
    private static final class Frost extends Drawable {
        private final WeakReference<View> pillRef;
        private WeakReference<View> behindRef = new WeakReference<>(null);
        private Backdrop backdrop;
        private final Outline outline = new Outline();
        private final Rect box = new Rect();
        private final Path shape = new Path();

        Frost(View pill) {
            this.pillRef = new WeakReference<>(pill);
        }

        private View resolveBehind() {
            View view = pillRef.get();
            if (view == null) return null;
            View source = behindOf(view);
            if (source != null && source == behindRef.get() && backdrop != null) return source;
            behindRef = new WeakReference<>(source);
            if (source == null) {
                backdrop = null;
            } else {
                float radiusPx = view.getResources().getDisplayMetrics().density * BLUR_RADIUS_DP;
                backdrop = new Backdrop(source, view, radiusPx);
            }
            return source;
        }

        @Override
        public void draw(Canvas canvas) {
            View view = pillRef.get();
            ViewOutlineProvider provider = view == null ? null : view.getOutlineProvider();
            if (provider == null || resolveBehind() == null || backdrop == null) return;
            try {
                outline.setEmpty();
                provider.getOutline(view, outline);
                if (!outline.getRect(box) || box.isEmpty()) return;
                float radius = Math.max(0f, outline.getRadius());
                shape.reset();
                shape.addRoundRect(box.left, box.top, box.right, box.bottom, radius, radius, Path.Direction.CW);
                int saved = canvas.save();
                try {
                    canvas.clipPath(shape);
                    backdrop.setBounds(getBounds());
                    backdrop.draw(canvas);
                } finally {
                    canvas.restoreToCount(saved);
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter filter) { }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Records the content view behind the pill into a hardware {@link RenderNode} with a
     * {@link RenderEffect} Gaussian blur and composites it on the GPU.
     */
    @TargetApi(Build.VERSION_CODES.S)
    private static final class Backdrop extends Drawable {
        private final WeakReference<View> sourceRef;
        private final WeakReference<View> holderRef;
        private final RenderNode node = new RenderNode("aqua-tab-frost");
        private final float radius;
        private final Paint basePaint = new Paint();
        private boolean drawing;

        Backdrop(View source, View holder, float radius) {
            this.sourceRef = new WeakReference<>(source);
            this.holderRef = new WeakReference<>(holder);
            this.radius = radius;
        }

        @Override
        public void draw(Canvas canvas) {
            if (drawing) return;
            View source = sourceRef.get();
            View holder = holderRef.get();
            Rect at = getBounds();
            if (source == null || holder == null || at.isEmpty()) return;

            Integer base = baseColour(source);
            if (base != null) {
                basePaint.setColor(base);
                canvas.drawRect(at, basePaint);
            }
            if (!(canvas instanceof RecordingCanvas) || source.getWidth() <= 0 || source.getHeight() <= 0) {
                return;
            }
            drawing = true;
            try {
                node.setPosition(0, 0, at.width(), at.height());
                RecordingCanvas into = node.beginRecording();
                try {
                    int[] mine = new int[2];
                    int[] theirs = new int[2];
                    holder.getLocationOnScreen(mine);
                    source.getLocationOnScreen(theirs);
                    into.translate(theirs[0] - mine[0] - at.left, theirs[1] - mine[1] - at.top);
                    source.draw(into);
                } finally {
                    node.endRecording();
                }
                node.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
                canvas.save();
                canvas.translate(at.left, at.top);
                ((RecordingCanvas) canvas).drawRenderNode(node);
                canvas.restore();
            } catch (Throwable ignored) {
            } finally {
                drawing = false;
            }
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter filter) { }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
