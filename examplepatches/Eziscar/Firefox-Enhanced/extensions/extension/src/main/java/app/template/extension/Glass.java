package app.template.extension;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.*;
import java.util.ArrayList;

/** Real blur: copies what is behind a bar, shrinks and blurs it, and draws it as the background. */
final class Glass extends Drawable {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int SCALE = 10;
    private final View bar;
    private final int tint;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private Bitmap shown, page;
    private boolean copying;

    private Glass(View bar, int surface) {
        this.bar = bar;
        tint = (surface & 0x00FFFFFF) | 0x70000000;
    }

    static void set(Activity activity, View bar, boolean on, int surface) {
        // Only dark themes: the see-through filter below keeps light icons.
        TypedValue text = new TypedValue();
        activity.getTheme().resolveAttribute(android.R.attr.textColorPrimary, text, true);
        int color = text.resourceId != 0 ? activity.getColor(text.resourceId) : text.data;
        on = on && Color.luminance(color) > 0.4f;
        if (!(bar instanceof ViewGroup)) return;
        boolean has = bar.getBackground() instanceof Glass;
        ViewGroup group = (ViewGroup) bar;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (on && child.getLayerType() != View.LAYER_TYPE_HARDWARE) {
                // Firefox paints its own solid background. Make dark pixels clear.
                Paint p = new Paint();
                p.setColorFilter(new ColorMatrixColorFilter(new float[] {
                        1, 0, 0, 0, 0,  0, 1, 0, 0, 0,  0, 0, 1, 0, 0,
                        0.9f, 1.77f, 0.33f, 0, -210}));
                child.setLayerType(View.LAYER_TYPE_HARDWARE, p);
            } else if (!on && has) {
                child.setLayerType(View.LAYER_TYPE_NONE, null);
            }
        }
        if (on && !has) {
            Glass glass = new Glass(bar, surface);
            bar.setBackground(glass);
            glass.tick();
        } else if (!on && has) {
            bar.setBackground(null);
        }
    }

    private void tick() {
        MAIN.postDelayed(() -> {
            if (bar.getBackground() != this) return;
            if (bar.isShown() && bar.hasWindowFocus() && bar.getWidth() > SCALE
                    && bar.getHeight() > SCALE) capture();
            tick();
        }, 90);
    }

    private void capture() {
        Bitmap next = Bitmap.createBitmap(bar.getWidth() / SCALE, bar.getHeight() / SCALE,
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(next);
        canvas.scale(1f / SCALE, 1f / SCALE);
        int[] at = new int[2];
        bar.getLocationInWindow(at);
        ArrayList<View> chain = new ArrayList<>();
        for (View v = bar; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            chain.add(0, v);
        }
        for (int i = 0; i + 1 < chain.size(); i++) {
            ViewGroup parent = (ViewGroup) chain.get(i);
            Drawable back = parent.getBackground();
            if (back != null) {
                int[] p = new int[2];
                parent.getLocationInWindow(p);
                canvas.save();
                canvas.translate(p[0] - at[0], p[1] - at[1]);
                back.draw(canvas);
                canvas.restore();
            }
            // Only views drawn before the bar's branch are behind it.
            for (int c = 0; c < parent.indexOfChild(chain.get(i + 1)); c++) {
                draw(canvas, parent.getChildAt(c), at);
            }
        }
        blur(next);
        if (shown == null || !next.sameAs(shown)) {
            shown = next;
            invalidateSelf();
        }
    }

    private void draw(Canvas canvas, View view, int[] at) {
        if (view.getVisibility() != View.VISIBLE || view.getWidth() == 0 || view.getHeight() == 0) return;
        int[] p = new int[2];
        view.getLocationInWindow(p);
        float x = p[0] - at[0], y = p[1] - at[1];
        if (view instanceof SurfaceView) {
            copy((SurfaceView) view);
            if (page == null) return;
            // If the page ends at the bar's edge, carry its nearest colors under the bar.
            float top = Math.min(y, 0), bottom = Math.max(y + view.getHeight(), bar.getHeight());
            canvas.drawBitmap(page, null, new RectF(x, top, x + view.getWidth(), bottom), paint);
        } else if (view instanceof ViewGroup) {
            Drawable back = view.getBackground();
            canvas.save();
            canvas.translate(x, y);
            if (back != null) back.draw(canvas);
            canvas.restore();
            ViewGroup group = (ViewGroup) view;
            if (view.getClass().getName().contains("ComposeView")) {
                drawSafely(canvas, view, x, y);
            } else {
                for (int i = 0; i < group.getChildCount(); i++) draw(canvas, group.getChildAt(i), at);
            }
        } else {
            drawSafely(canvas, view, x, y);
        }
    }

    private static void drawSafely(Canvas canvas, View view, float x, float y) {
        int saved = canvas.save();
        canvas.translate(x, y);
        try {
            view.draw(canvas);
        } catch (RuntimeException e) {
            // Some pictures can't be drawn this way. The tint still shows.
        }
        canvas.restoreToCount(saved);
    }

    private void copy(SurfaceView view) {
        if (copying || Build.VERSION.SDK_INT < 24 || !view.getHolder().getSurface().isValid()) return;
        Bitmap target = Bitmap.createBitmap(Math.max(1, view.getWidth() / SCALE),
                Math.max(1, view.getHeight() / SCALE), Bitmap.Config.ARGB_8888);
        copying = true;
        try {
            PixelCopy.request(view, target, result -> {
                copying = false;
                if (result == PixelCopy.SUCCESS) page = target;
            }, MAIN);
        } catch (IllegalArgumentException e) {
            copying = false;
        }
    }

    /** A box blur, three passes each way. The picture is tiny, so this is quick. */
    private static void blur(Bitmap bitmap) {
        int w = bitmap.getWidth(), h = bitmap.getHeight(), r = 2;
        int[] in = new int[w * h], out = new int[w * h];
        bitmap.getPixels(in, 0, w, 0, 0, w, h);
        for (int pass = 0; pass < 6; pass++) {
            boolean across = pass % 2 == 0;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int a = 0, red = 0, g = 0, b = 0;
                    for (int k = -r; k <= r; k++) {
                        int c = across ? in[y * w + Math.max(0, Math.min(w - 1, x + k))]
                                : in[Math.max(0, Math.min(h - 1, y + k)) * w + x];
                        a += c >>> 24;
                        red += (c >> 16) & 255;
                        g += (c >> 8) & 255;
                        b += c & 255;
                    }
                    int n = 2 * r + 1;
                    out[y * w + x] = Color.argb(a / n, red / n, g / n, b / n);
                }
            }
            int[] swap = in;
            in = out;
            out = swap;
        }
        bitmap.setPixels(in, 0, w, 0, 0, w, h);
    }

    @Override
    public void draw(Canvas canvas) {
        if (shown != null) canvas.drawBitmap(shown, null, getBounds(), paint);
        canvas.drawColor(tint);
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
