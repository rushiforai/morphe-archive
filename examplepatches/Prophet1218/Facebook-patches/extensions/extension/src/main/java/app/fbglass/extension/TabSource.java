package app.fbglass.extension;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/**
 * An app's own tab bar, as the glass bar sees it: where it is, which tab is selected, a picture of
 * each tab's icon, and how to open a tab. Each app has its own way of finding one ([Finder]).
 */
abstract class TabSource {
    /** Finds the app's tab bar in a window; null while there is none. */
    interface Finder {
        TabSource find(FrameLayout decor);
    }

    /** The view the tabs sit in: its place says where the bar is and whether it is shown. */
    abstract View anchor();

    /** The view made invisible while the glass bar stands in for it. */
    abstract View hidden();

    abstract int count();

    /** The selected tab, or -1 when the bar doesn't say. */
    abstract int selected();

    /** A picture of tab [i]'s icon, background left out, cropped to what is drawn. */
    abstract Bitmap snapshot(int i);

    /** Opens tab [i] the way a tap (or a long press) on it does. */
    abstract void click(int i, boolean longPress);

    /** A name for tab [i] that stays the same between starts (for the stored icons). */
    abstract String name(int i);

    boolean attached() {
        return anchor().isAttachedToWindow() && hidden().isAttachedToWindow();
    }

    /**
     * Called every frame while the glass bar stands in for the app's bar (after it was made
     * invisible): a bar that takes up its own row can give that room to the page here.
     */
    void keepOutOfWay(float density) { }

    /** Undoes [keepOutOfWay]. */
    void putBack() { putBackLists(); }

    /** Whether the page may run down under the system's navigation bar too (the app paints that strip itself). */
    boolean underNavBar() { return false; }

    /** The window's navigation bar height, for the room lists keep below their last row. */
    static int navHeight(View v) {
        android.view.WindowInsets in = v.getRootWindowInsets();
        if (in == null) return 0;
        if (android.os.Build.VERSION.SDK_INT >= 30) return in.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
        return in.getSystemWindowInsetBottom();
    }

    // ------------------------------------------------------------------ lists scrolling under the glass bar

    /** The lists given room to scroll their last rows up above the glass bar, with their padding before. */
    private final java.util.WeakHashMap<View, int[]> padded = new java.util.WeakHashMap<>();

    /** Gives every list in [v] not seen yet [extra] room below its last row, drawn through (no clipping). */
    void padLists(View v, int extra) {
        if (v.getVisibility() == View.GONE) return;
        if (v.getClass().getName().contains("RecyclerView") || v instanceof android.widget.AbsListView
            || v instanceof android.widget.ScrollView) {
            if (!padded.containsKey(v)) {
                padded.put(v, new int[]{v.getPaddingBottom(), ((ViewGroup) v).getClipToPadding() ? 1 : 0});
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), v.getPaddingBottom() + extra);
                ((ViewGroup) v).setClipToPadding(false);
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) padLists(g.getChildAt(i), extra);
        }
    }

    void putBackLists() {
        try {
            for (java.util.Map.Entry<View, int[]> e : padded.entrySet()) {
                View v = e.getKey();
                if (v == null) continue;
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), e.getValue()[0]);
                ((ViewGroup) v).setClipToPadding(e.getValue()[1] == 1);
            }
        } catch (Throwable ignored) {
        }
        padded.clear();
    }

    // ------------------------------------------------------------------ shared helpers

    /** [full] cropped to its pixels that are drawn. */
    static Bitmap crop(Bitmap full) {
        int w = full.getWidth(), h = full.getHeight();
        int l = w, t = h, r = -1, b = -1;
        int[] px = new int[w * h];
        full.getPixels(px, 0, w, 0, 0, w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (Color.alpha(px[y * w + x]) > 24) {
                if (x < l) l = x;
                if (x > r) r = x;
                if (y < t) t = y;
                if (y > b) b = y;
            }
        }
        if (r < l || b < t) return full;
        return Bitmap.createBitmap(full, l, t, r - l + 1, b - t + 1);
    }

    /** What [tab] draws, without its own background (a press ripple or a highlight), cropped. */
    static Bitmap drawContent(View tab) {
        Bitmap full = Bitmap.createBitmap(Math.max(1, tab.getWidth()), Math.max(1, tab.getHeight()), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(full);
        if (tab instanceof ViewGroup && ((ViewGroup) tab).getChildCount() > 0) {
            // drawn without touching the tab, so nothing is laid out again
            ViewGroup g = (ViewGroup) tab;
            for (int i = 0; i < g.getChildCount(); i++) {
                View ch = g.getChildAt(i);
                if (ch.getVisibility() != View.VISIBLE || ch.getWidth() == 0) continue;
                int save = c.save();
                c.translate(ch.getLeft() - g.getScrollX(), ch.getTop() - g.getScrollY());
                c.concat(ch.getMatrix());
                ch.draw(c);
                c.restoreToCount(save);
            }
        } else {
            Drawable bg = tab.getBackground();
            if (bg != null) {
                tab.setBackground(null);
                try {
                    tab.draw(c);
                } finally {
                    tab.setBackground(bg);
                }
            } else {
                tab.draw(c);
            }
        }
        return crop(full);
    }

    /**
     * An icon lifted off a solid background: a pixel keeps its colour and becomes as opaque as it
     * stands out from the background (brighter on a dark bar, darker on a light one), so the bar's
     * fill and the selected tab's highlight drop out and the icon and a red badge stay.
     */
    static Bitmap keyOut(Bitmap src) {
        int w = src.getWidth(), h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        // the background: the median brightness of the bar's fill. Only solid enough pixels count:
        // past a floating bar's rounded ends (or through a see-through bar) the picture is clear.
        int[] fill = new int[w * h];
        int n = 0;
        for (int i = 0; i < px.length; i += 3) if (Color.alpha(px[i]) >= 96) fill[n++] = value(px[i]);
        if (n == 0) return crop(src);
        java.util.Arrays.sort(fill, 0, n);
        // most of a tab is fill, the icon is the small rest: the fill is the most common brightness
        int bg = fill[n / 2];
        boolean dark = bg < 128;
        // the brightest (dark bar) or darkest (light bar) pixels are the icon
        int far = dark ? 0 : 255;
        for (int p : px) {
            if (Color.alpha(p) < 96) continue;
            int v = value(p);
            if (dark ? v > far : v < far) far = v;
        }
        float span = Math.max(40f, Math.abs(far - bg) - 16f);
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            if (Color.alpha(p) < 96) { px[i] = 0; continue; }
            int v = value(p);
            float a = ((dark ? v - bg : bg - v) - 16f) / span;
            if (Color.red(p) > 170 && Color.red(p) - Color.green(p) > 90) a = 1f;  // a badge
            a = Math.max(0f, Math.min(1f, a));
            px[i] = Color.argb(Math.round(a * 255), Color.red(p), Color.green(p), Color.blue(p));
        }
        return crop(Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888));
    }

    private static int value(int p) {
        return Math.max(Color.red(p), Math.max(Color.green(p), Color.blue(p)));
    }

    /** Whether [v] sits inside a scrolling list (a list's row is never a tab bar). */
    static boolean inList(View v) {
        for (Object p = v.getParent(); p instanceof View; p = ((View) p).getParent()) {
            String n = p.getClass().getName();
            if (n.contains("RecyclerView") || n.endsWith("ListView") || n.endsWith("ScrollView")) return true;
        }
        return false;
    }
}
