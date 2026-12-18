package dev.mozkey.bridge;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Gboard's own long-press popup colours for the theme in use: {panel, highlight, label,
 * highlighted label}. Gboard's theme engine colours its popup views by their CSS-like
 * android:tag selectors (".popup", ".popup-highlight", ".label.for-popup-item") whatever the
 * theme family (dynamic colour, colour, gradient, photo), so this inflates Gboard's own popup
 * layouts off screen, draws them and reads the colours back. The layouts' names are obfuscated:
 * they are found once by scanning the layouts for their popup view class and selectors.
 */
final class PopupColors {
    private PopupColors() {}

    private static final String ANDROID = "http://schemas.android.com/apk/res/android";
    private static final int[] NORMAL = {android.R.attr.state_enabled};
    private static final int[] PRESSED = {android.R.attr.state_pressed, android.R.attr.state_enabled};

    private static volatile int panelLayout, itemLayout;  // 0: not found (yet)
    private static volatile boolean scanned;
    private static boolean scanning;
    private static volatile int cachedSig;
    private static volatile int[] cached;
    private static volatile boolean haveRead;
    private static volatile View host;
    private static volatile boolean pending;

    /** Finds the layouts in the background, so that the first popup need not wait. Main thread. */
    static void prepare(View gboard) {
        if (gboard == null) return;
        host = gboard;
        if (scanned || scanning) return;
        scanning = true;
        Resources res = gboard.getContext().getResources();
        SegmentStrip.runOffMain(() -> {
            try {
                scan(res);
            } catch (Throwable t) {
                MozkeyBridge.trace("popup colors: scan failed " + t);
            }
            scanned = true;
            gboard.post(() -> {
                scanning = false;
                SegmentStrip.colors(gboard.getContext());  // reads this theme's colours
            });
        });
    }

    /** The colours for the theme [pal] comes from, or null (not found yet, or not readable). Main thread. */
    static int[] get(View gboard, int[] pal) {
        if (gboard == null) return null;
        if (!scanned) {
            prepare(gboard);
            return null;
        }
        int sig = pal[0] * 31 + pal[1];
        if (haveRead && sig == cachedSig) return cached;
        int[] c = null;
        try {
            c = read(gboard.getContext());
        } catch (Throwable t) {
            MozkeyBridge.trace("popup colors: read failed " + t);
        }
        cached = c;
        cachedSig = sig;
        haveRead = true;
        MozkeyBridge.trace("popup colors: " + (c == null ? "none"
            : hex(c[0]) + " " + hex(c[1]) + " " + hex(c[2]) + " " + hex(c[3])));
        return c;
    }

    /**
     * The colours for the theme of keyboard background [bg] and key [chip], when read; else
     * null, and they get read on the main thread (any thread).
     */
    static int[] cachedFor(int bg, int chip) {
        int sig = bg * 31 + chip;
        if (haveRead && sig == cachedSig) return cached;
        View h = host;
        if (scanned && h != null && !pending) {
            pending = true;
            h.post(() -> {
                pending = false;
                get(h, new int[] {bg, chip, 0, 0, 0, 0});
                // the strip and the band take the new accent at their next draw
            });
        }
        return null;
    }

    private static void scan(Resources res) {
        int type = -1;
        for (int t = 1; t < 0x40 && type < 0; t++) {
            try {
                if ("layout".equals(res.getResourceTypeName(0x7f000000 | (t << 16)))) type = t;
            } catch (Throwable ignored) {
            }
        }
        if (type < 0) return;
        int misses = 0;
        for (int e = 0; e < 0x4000 && misses < 64 && (panelLayout == 0 || itemLayout == 0); e++) {
            int id = 0x7f000000 | (type << 16) | e;
            XmlResourceParser p;
            try {
                p = res.getLayout(id);
                misses = 0;
            } catch (Throwable nf) {
                misses++;
                continue;
            }
            try {
                boolean silk = false, item = false, text = false;
                int n = 0;
                for (int ev = p.next(); ev != XmlResourceParser.END_DOCUMENT && n < 20; ev = p.next()) {
                    if (ev != XmlResourceParser.START_TAG) continue;
                    String name = p.getName();
                    String tag = p.getAttributeValue(ANDROID, "tag");
                    if (n == 0 && name.endsWith("SilkRectangularPopupView")) silk = true;
                    if (n == 0 && ".popup-item.for-keytop-popup".equals(tag)) item = true;
                    if (name.endsWith("TextView")) text = true;
                    n++;
                }
                if (silk && panelLayout == 0) panelLayout = id;
                if (item && text && itemLayout == 0) itemLayout = id;
            } catch (Throwable ignored) {
            } finally {
                p.close();
            }
        }
        MozkeyBridge.trace("popup colors: layouts 0x" + Integer.toHexString(panelLayout)
            + " 0x" + Integer.toHexString(itemLayout));
    }

    private static int[] read(Context ctx) {
        if (panelLayout == 0) return null;
        LayoutInflater inf = LayoutInflater.from(ctx);
        float d = ctx.getResources().getDisplayMetrics().density;
        View panel = inf.inflate(panelLayout, new FrameLayout(ctx), false);
        size(panel, d);
        View box = find(panel, ".popup");
        View hi = find(panel, ".popup-highlight");
        if (box == null || hi == null) return null;
        int highlight = centre(hi);
        hi.setVisibility(View.INVISIBLE);
        int bg = centre(box);
        if (Color.alpha(bg) < 250 || Color.alpha(highlight) < 250) return null;
        int label = 0, labelOn = 0;
        if (itemLayout != 0) {
            View item = inf.inflate(itemLayout, new FrameLayout(ctx), false);
            View t = find(item, ".label.for-popup-item");
            if (t instanceof TextView) {
                ColorStateList c = ((TextView) t).getTextColors();
                label = c.getColorForState(NORMAL, c.getDefaultColor());
                labelOn = c.getColorForState(PRESSED, label);
            }
        }
        // no label colours: the ones that read on the panel and on the highlight
        if (label == 0) label = SegmentStrip.luminanceOf(bg) > 0.5 ? 0xFF1F1F1F : 0xFFF1F1F2;
        if (labelOn == 0 || labelOn == label && contrast(label, highlight) < 3)
            labelOn = SegmentStrip.luminanceOf(highlight) > 0.5 ? 0xFF1F1F1F : 0xFFFFFFFF;
        return new int[] {bg, highlight, label, labelOn};
    }

    private static double contrast(int a, int b) {
        double la = SegmentStrip.luminanceOf(a), lb = SegmentStrip.luminanceOf(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }

    private static void size(View v, float d) {
        v.measure(View.MeasureSpec.makeMeasureSpec(Math.round(160 * d), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(Math.round(96 * d), View.MeasureSpec.EXACTLY));
        v.layout(0, 0, v.getMeasuredWidth(), v.getMeasuredHeight());
    }

    private static View find(View v, String tag) {
        if (tag.equals(v.getTag())) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View f = find(g.getChildAt(i), tag);
                if (f != null) return f;
            }
        }
        return null;
    }

    /** The colour [v] draws at its middle. */
    private static int centre(View v) {
        int w = v.getWidth(), h = v.getHeight();
        if (w <= 0 || h <= 0) return 0;
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        try {
            v.draw(new Canvas(b));
            return b.getPixel(w / 2, h / 2);
        } finally {
            b.recycle();
        }
    }

    private static String hex(int c) {
        return String.format(Locale.ROOT, "#%08X", c);
    }

    private static final class Color {
        static int alpha(int c) {
            return c >>> 24;
        }
    }
}
