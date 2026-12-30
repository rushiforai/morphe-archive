package app.template.extension;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import java.util.WeakHashMap;

/**
 * The pill-and-circle navigation bar, and finding where things are drawn inside Firefox's
 * Compose bars, which have no views of their own to ask.
 */
final class SearchWidget {
    private SearchWidget() {}

    private static float dp() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    /** Fills everything but the pill and the circle, so Firefox's buttons show through. */
    static void frame(Canvas canvas, Context context, RectF bar, float circle) {
        float dp = dp(), inset = 6 * dp;
        float size = bar.height() - 2 * inset;
        circle = Math.min(circle, bar.right - inset - size / 2);
        Path path = new Path();
        path.setFillType(Path.FillType.EVEN_ODD);
        path.addRoundRect(bar, bar.height() / 2, bar.height() / 2, Path.Direction.CW);
        path.addRoundRect(new RectF(bar.left + inset, bar.top + inset,
                circle - size / 2 - inset, bar.bottom - inset),
                size / 2, size / 2, Path.Direction.CW);
        path.addCircle(circle, bar.centerY(), size / 2, Path.Direction.CW);
        boolean night = Reflect.night(context);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Reflect.system(context, night ? "system_accent2_700" : "system_accent2_100",
                night ? 0xFF46464F : 0xFFDFE1F0));
        canvas.drawPath(path, paint);
    }

    static Drawable foreground(View bar) {
        return new Drawable() {
            private float circle;
            private int width;

            @Override
            public void draw(Canvas canvas) {
                Rect area = getBounds();
                if (width != area.width()) {
                    float found = lastButton(bar);
                    circle = found > 0 ? found : area.width() * 0.9f;
                    if (found > 0) width = area.width();
                }
                frame(canvas, bar.getContext(), new RectF(area), circle);
            }

            @Override
            public void setAlpha(int alpha) {}

            @Override
            public void setColorFilter(ColorFilter filter) {}

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    /** A picture of the bar's contents, or null if it cannot be drawn this way. */
    private static Bitmap picture(View bar) {
        if (!(bar instanceof ViewGroup) || bar.getWidth() <= 0 || bar.getHeight() <= 0) return null;
        try {
            Bitmap bitmap = Bitmap.createBitmap(bar.getWidth(), bar.getHeight(),
                    Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            ViewGroup group = (ViewGroup) bar;
            for (int i = 0; i < group.getChildCount(); i++) group.getChildAt(i).draw(canvas);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean differs(int a, int b) {
        return Math.abs(Color.alpha(a) - Color.alpha(b)) + Math.abs(Color.red(a) - Color.red(b))
                + Math.abs(Color.green(a) - Color.green(b))
                + Math.abs(Color.blue(a) - Color.blue(b)) > 8;
    }

    /** The middle of the rightmost button, or 0. */
    private static float lastButton(View bar) {
        Bitmap bitmap = picture(bar);
        if (bitmap == null) return 0;
        int w = bitmap.getWidth(), h = bitmap.getHeight();
        int back = bitmap.getPixel(2, h / 2);
        int left = -1, right = -1;
        for (int x = w - 3; x > w / 2; x--) {
            boolean ink = false;
            for (int y = h / 5; y < h * 4 / 5 && !ink; y += 2) {
                ink = differs(bitmap.getPixel(x, y), back);
            }
            if (ink) {
                if (right < 0) right = x;
                left = x;
            } else if (right >= 0 && left - x > 10 * dp()) {
                break;
            }
        }
        return right < 0 ? 0 : (left + right) / 2f;
    }

    private static final class Found {
        String key;
        RectF box;
    }

    private static final WeakHashMap<View, Found> BOXES = new WeakHashMap<>();

    /**
     * The rounded box that shows the address, inside the address bar. It is the only thing
     * that runs unbroken across a large part of the bar, whatever buttons sit beside it.
     */
    static RectF addressBox(View bar, int load) {
        String key = bar.getWidth() + "," + bar.getHeight() + ","
                + Reflect.night(bar.getContext()) + "," + load;
        Found found = BOXES.get(bar);
        if (found != null && found.key.equals(key)) return new RectF(found.box);
        float dp = dp();
        RectF box = null;
        Bitmap bitmap = picture(bar);
        if (bitmap != null) {
            int w = bitmap.getWidth(), h = bitmap.getHeight();
            int back = bitmap.getPixel(2, h / 2);
            for (int y = (int) (3 * dp); y < h - 3 * dp; y++) {
                int start = 0;
                for (int x = 0; x <= w; x++) {
                    if (x < w && differs(bitmap.getPixel(x, y), back)) continue;
                    int length = x - start;
                    // Lines across the whole bar are dividers, not the box.
                    if (length > w * 0.35f && length < w - 4 * dp) {
                        if (box == null) box = new RectF(start, y, x, y + 1);
                        else box.union(start, y, x, y + 1);
                    }
                    start = x + 1;
                }
            }
        }
        if (box == null || box.height() < 24 * dp) {
            box = new RectF(8 * dp, 6 * dp, bar.getWidth() - 8 * dp, bar.getHeight() - 6 * dp);
        }
        found = new Found();
        found.key = key;
        found.box = box;
        BOXES.put(bar, found);
        return new RectF(box);
    }
}
