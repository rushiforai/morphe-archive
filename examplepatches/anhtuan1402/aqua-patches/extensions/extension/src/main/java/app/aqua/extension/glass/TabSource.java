package app.aqua.extension.glass;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ScrollView;

import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * An app's own tab bar as {@link GlassBar} sees it: where it sits, which tab is selected,
 * a snapshot of each tab's icon, and how to open a tab.
 */
public abstract class TabSource {
    /** Finds the app's tab bar in a window; null while none is present. */
    public interface Finder {
        TabSource find(FrameLayout decor);
    }

    abstract View anchor();
    abstract View hidden();
    abstract int count();
    abstract int selected();
    abstract Bitmap snapshot(int i);
    abstract void click(int i, boolean longPress);
    abstract String name(int i);

    boolean attached() {
        return anchor().isAttachedToWindow() && hidden().isAttachedToWindow();
    }

    /** Called every frame while the glass bar stands in for the app's bar. */
    void keepOutOfWay(float density) { }

    /** Undoes {@link #keepOutOfWay(float)}. */
    void putBack() { putBackLists(); }

    /** Whether the page should extend under the system navigation bar too. */
    boolean underNavBar() { return false; }

    @SuppressWarnings("deprecation")
    public static int navHeight(View v) {
        WindowInsets in = v.getRootWindowInsets();
        if (in == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            return in.getInsets(WindowInsets.Type.navigationBars()).bottom;
        }
        return in.getSystemWindowInsetBottom();
    }

    private final WeakHashMap<View, int[]> padded = new WeakHashMap<>();

    void padLists(View v, int extra) {
        if (v == null || v.getVisibility() == View.GONE || extra <= 0) return;
        if (isVerticalList(v)) {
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

    /**
     * Whether {@code v} is a vertically scrolling list/scroll container. Walks the superclass
     * chain because apps obfuscate the RecyclerView subclass (Facebook's feed is {@code X.031j},
     * id {@code android:id/list}).
     */
    public static boolean isVerticalList(View v) {
        if (v == null) return false;
        if (v instanceof AbsListView || v instanceof ScrollView) return true;
        boolean list = false;
        for (Class<?> c = v.getClass(); c != null && c != View.class && c != ViewGroup.class; c = c.getSuperclass()) {
            String n = c.getName();
            if (n.contains("HorizontalScrollView") || n.contains("ViewPager") || n.contains("SlidingPanel")) {
                return false;
            }
            if (n.contains("RecyclerView") || n.contains("NestedScrollView") || n.contains("ListView")) {
                list = true;
            }
        }
        return list || (v instanceof ViewGroup && v.getId() == android.R.id.list);
    }

    void putBackLists() {
        try {
            for (Map.Entry<View, int[]> e : padded.entrySet()) {
                View v = e.getKey();
                if (v == null) continue;
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), e.getValue()[0]);
                ((ViewGroup) v).setClipToPadding(e.getValue()[1] == 1);
            }
        } catch (Throwable ignored) {
        }
        padded.clear();
    }

    static Bitmap crop(Bitmap full) {
        int w = full.getWidth(), h = full.getHeight();
        int l = w, t = h, r = -1, b = -1;
        int[] px = new int[w * h];
        full.getPixels(px, 0, w, 0, 0, w, h);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (Color.alpha(px[y * w + x]) > 24) {
                    if (x < l) l = x;
                    if (x > r) r = x;
                    if (y < t) t = y;
                    if (y > b) b = y;
                }
            }
        }
        if (r < l || b < t) return full;
        return Bitmap.createBitmap(full, l, t, r - l + 1, b - t + 1);
    }

    static Bitmap drawContent(View tab) {
        Bitmap full = Bitmap.createBitmap(
            Math.max(1, tab.getWidth()),
            Math.max(1, tab.getHeight()),
            Bitmap.Config.ARGB_8888
        );
        Canvas c = new Canvas(full);
        if (tab instanceof ViewGroup && ((ViewGroup) tab).getChildCount() > 0) {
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

    /** Lifts an icon + optional red badge off a solid-filled tab bar snapshot. */
    static Bitmap keyOut(Bitmap src) {
        int w = src.getWidth(), h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        int[] fill = new int[w * h];
        int n = 0;
        for (int i = 0; i < px.length; i += 3) {
            if (Color.alpha(px[i]) >= 96) fill[n++] = value(px[i]);
        }
        if (n == 0) return crop(src);
        Arrays.sort(fill, 0, n);
        int bg = fill[n / 2];
        boolean dark = bg < 128;
        int far = dark ? 0 : 255;
        for (int p : px) {
            if (Color.alpha(p) < 96) continue;
            int v = value(p);
            if (dark ? v > far : v < far) far = v;
        }
        float span = Math.max(40f, Math.abs(far - bg) - 16f);
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            if (Color.alpha(p) < 96) {
                px[i] = 0;
                continue;
            }
            int v = value(p);
            float a = ((dark ? v - bg : bg - v) - 16f) / span;
            if (Color.red(p) > 170 && Color.red(p) - Color.green(p) > 90) a = 1f;
            a = Math.max(0f, Math.min(1f, a));
            px[i] = Color.argb(Math.round(a * 255), Color.red(p), Color.green(p), Color.blue(p));
        }
        return crop(Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888));
    }

    private static int value(int p) {
        return Math.max(Color.red(p), Math.max(Color.green(p), Color.blue(p)));
    }
}
