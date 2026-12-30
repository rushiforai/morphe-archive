package app.southstar21.extension.shared.bar;

import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A tab's icon: a drawable, a view of the app's, or anything that can draw itself. One icon may show
 * in several bars at once (the live one and previews), so it keeps nothing about where it is drawn.
 */
public abstract class BarIcon {
    /** The views showing it, to draw again when it {@link #changed()}. */
    private final Set<View> shownIn = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * Draws the icon into a square of {@code size} px at 0, 0.
     *
     * @param ink the color to draw in; an icon in colors of its own (a picture) leaves it
     */
    public abstract void draw(Canvas canvas, int size, int ink, boolean selected);

    /** The icon looks different now (a picture has loaded): draw it again where it shows. */
    public final void changed() {
        for (View view : shownIn) if (view != null) view.postInvalidate();
    }

    /** Before each frame the bar draws: whether something it shows changed without a word. */
    boolean poll() {
        return false;
    }

    final void showIn(View view) {
        shownIn.add(view);
    }

    final void leave(View view) {
        shownIn.remove(view);
    }

    /** An icon in the bar's ink. {@code selected} is the open tab's version, or null for the same one. */
    public static BarIcon of(Drawable icon, Drawable selected) {
        return new Pictures(icon, selected, true);
    }

    /** The app's icons by resource id, in the bar's ink. {@code selectedId} is the open tab's version, or 0 for the same one. */
    public static BarIcon resource(Context context, int id, int selectedId) {
        Drawable icon = context.getDrawable(id);
        if (icon == null) throw new IllegalArgumentException("No drawable " + id);
        return of(icon, selectedId != 0 ? context.getDrawable(selectedId) : null);
    }

    /**
     * What one of the app's image views shows, whenever that changes: outlined or filled as the app switches
     * it, animated ones playing along, an account picture once it has loaded. The view may be covered or
     * transparent (alpha 0), but not invisible: Android asks for no frames for what such a view shows.
     *
     * @param ownColors a picture in its own colors, drawn as the view crops it; otherwise its shape in the bar's ink
     */
    public static BarIcon live(ImageView source, boolean ownColors) {
        return new Live(source, ownColors);
    }

    private static final class Live extends BarIcon {
        private final ImageView source;
        private final boolean ownColors;
        private final Paint tint = new Paint();
        private int tintInk;
        private Drawable seen;
        private int seenState;

        Live(ImageView source, boolean ownColors) {
            this.source = source;
            this.ownColors = ownColors;
        }

        @Override
        boolean poll() {
            Drawable d = source.getDrawable();
            int state = 0;
            if (d != null) {
                state = java.util.Arrays.hashCode(d.getState()) * 31 + d.getLevel();
                state = state * 31 + d.getAlpha();
                state = state * 31 + d.getBounds().hashCode();
                state = state * 31 + System.identityHashCode(d.getCurrent());
            }
            boolean moves = d instanceof Animatable && ((Animatable) d).isRunning();
            boolean changed = d != seen || state != seenState || moves || ownColors && source.isDirty();
            seen = d;
            seenState = state;
            return changed;
        }

        @Override
        public void draw(Canvas canvas, int size, int ink, boolean selected) {
            int save = canvas.save();
            if (ownColors && source.getWidth() > 0 && source.getHeight() > 0) {
                fit(canvas, size, source.getWidth(), source.getHeight());
                source.draw(canvas);
            } else {
                shape(canvas, size, ink);
            }
            canvas.restoreToCount(save);
        }

        private void shape(Canvas canvas, int size, int ink) {
            Drawable d = source.getDrawable();
            if (d == null) return;
            Rect bounds = d.getBounds();
            if (bounds.isEmpty()) {
                // Its view was never laid out.
                if (d.getIntrinsicWidth() <= 0 || d.getIntrinsicHeight() <= 0) return;
                d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
            }
            fit(canvas, size, bounds.width(), bounds.height());
            canvas.translate(-bounds.left, -bounds.top);
            if (!ownColors) {
                if (tint.getColorFilter() == null || tintInk != ink) {
                    tintInk = ink;
                    tint.setColorFilter(new PorterDuffColorFilter(ink, PorterDuff.Mode.SRC_IN));
                }
                // Over the whole of it: the app's own tint and bounds on the drawable stay as they are.
                canvas.saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, tint);
            }
            d.draw(canvas);
        }

        private static void fit(Canvas canvas, int size, int w, int h) {
            float k = size / (float) Math.max(w, h);
            canvas.translate((size - w * k) / 2f, (size - h * k) / 2f);
            canvas.scale(k, k);
        }
    }

    /** A picture in its own colors, e.g. an avatar. Round corners are the drawable's own affair. */
    public static BarIcon picture(Drawable picture) {
        return new Pictures(picture, null, false);
    }

    /**
     * A view of the app's, drawn as the app has it now, scaled to fit. For what can't be had as a
     * drawable. The view must stay laid out (it may be transparent or covered); call
     * {@link #changed()} when it changes.
     */
    public static BarIcon view(View source) {
        return new BarIcon() {
            @Override
            public void draw(Canvas canvas, int size, int ink, boolean selected) {
                int w = source.getWidth(), h = source.getHeight();
                if (w <= 0 || h <= 0) return;
                float k = size / (float) Math.max(w, h);
                canvas.save();
                canvas.translate((size - w * k) / 2f, (size - h * k) / 2f);
                canvas.scale(k, k);
                source.draw(canvas);
                canvas.restore();
            }
        };
    }

    private static final class Pictures extends BarIcon {
        private static final Handler MAIN = new Handler(Looper.getMainLooper());
        private final Drawable icon, selectedIcon;
        private final boolean tinted;
        private PorterDuffColorFilter filter;
        private int filterInk;

        Pictures(Drawable icon, Drawable selected, boolean tinted) {
            this.icon = own(icon);
            this.selectedIcon = selected != null ? own(selected) : this.icon;
            this.tinted = tinted;
            // A picture that loads or moves on its own asks for a new frame through its callback.
            Drawable.Callback again = new Drawable.Callback() {
                @Override
                public void invalidateDrawable(Drawable who) {
                    // Placing it for a frame says so too: that frame is already being drawn.
                    if (!drawing) changed();
                }

                @Override
                public void scheduleDrawable(Drawable who, Runnable what, long when) {
                    MAIN.postAtTime(what, who, when);
                }

                @Override
                public void unscheduleDrawable(Drawable who, Runnable what) {
                    MAIN.removeCallbacks(what, who);
                }
            };
            keptCallback = again;
            this.icon.setCallback(again);
            this.selectedIcon.setCallback(again);
        }

        /** Drawables hold their callback weakly. */
        @SuppressWarnings("FieldCanBeLocal")
        private final Drawable.Callback keptCallback;
        private boolean drawing;

        /** A copy: the app's own instance keeps its bounds, tint and callback. */
        private static Drawable own(Drawable d) {
            Drawable.ConstantState state = d.getConstantState();
            return (state != null ? state.newDrawable() : d).mutate();
        }

        @Override
        public void draw(Canvas canvas, int size, int ink, boolean selected) {
            Drawable d = selected ? selectedIcon : icon;
            drawing = true;
            try {
                int w = d.getIntrinsicWidth(), h = d.getIntrinsicHeight();
                // As tall or as wide as the square, never stretched.
                float k = w > 0 && h > 0 ? size / (float) Math.max(w, h) : 0f;
                int dw = k > 0f ? Math.round(w * k) : size, dh = k > 0f ? Math.round(h * k) : size;
                int left = (size - dw) / 2, top = (size - dh) / 2;
                d.setBounds(left, top, left + dw, top + dh);
                if (tinted) {
                    if (filter == null || filterInk != ink) {
                        filterInk = ink;
                        filter = new PorterDuffColorFilter(ink, PorterDuff.Mode.SRC_IN);
                    }
                    d.setColorFilter(filter);
                }
                d.draw(canvas);
            } finally {
                drawing = false;
            }
        }
    }
}
