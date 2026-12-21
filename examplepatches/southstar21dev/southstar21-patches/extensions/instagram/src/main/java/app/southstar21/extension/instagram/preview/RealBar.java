package app.southstar21.extension.instagram.preview;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.instagram.IgIds;
import app.southstar21.extension.instagram.menu.SettingsMenu;

/**
 * The user's own tab bar as it was on screen when the menu opened: a picture of its pill, from
 * the one the menu keeps of Instagram, cut at each tab so a tab can be drawn narrower or left out.
 * Real icons, profile picture and glass, nothing drawn in their place.
 */
public final class RealBar {
    /** One tab: its slice of the picture, and what Instagram says it is. */
    public static final class Tab {
        public final float left, right;
        public final String label;

        Tab(float left, float right, String label) {
            this.left = left;
            this.right = right;
            this.label = label;
        }
    }

    /** The tabs alone, drawn by their own views: icons and picture, no glass, nothing behind, no selection. */
    public final Bitmap picture;
    /** The pill's own color, taken from its ends where no tab is. */
    public final int fill;
    /** The user's profile picture as the bar shows it, square; null if it couldn't be found. */
    public final Bitmap avatar;
    public final List<Tab> tabs;
    /** The pill's ends before the first tab and after the last, and its corner, in picture pixels. */
    public final float capLeft, capRight, radius;

    private final Rect src = new Rect();
    private final RectF dst = new RectF();
    private final Path clip = new Path();
    private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);

    private RealBar(Bitmap picture, int fill, Bitmap avatar, List<Tab> tabs, float capLeft, float capRight, float radius) {
        this.picture = picture;
        this.fill = fill;
        this.avatar = avatar;
        this.tabs = tabs;
        this.capLeft = capLeft;
        this.capRight = capRight;
        this.radius = radius;
    }

    /** The bar of {@code activity}, or null if it wasn't on screen when the menu opened. */
    public static RealBar capture(Activity activity) {
        try {
            int id = IgIds.find(activity, "tab_bar");
            View v = id == 0 ? null : activity.findViewById(id);
            if (!(v instanceof ViewGroup) || !v.isShown() || v.getWidth() == 0 || v.getHeight() == 0) return null;
            ViewGroup group = (ViewGroup) v;
            // The pill, from the outline the glass or solid bar gives it; else the whole bar.
            RectF pill = new RectF(0, 0, v.getWidth(), v.getHeight());
            float corner = 0f;
            ViewOutlineProvider provider = v.getOutlineProvider();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && provider != null && provider != ViewOutlineProvider.BACKGROUND) {
                Outline outline = new Outline();
                provider.getOutline(v, outline);
                Rect r = new Rect();
                if (outline.getRect(r) && !r.isEmpty()) {
                    pill.set(r);
                    corner = outline.getRadius();
                }
            }
            int[] at = new int[2];
            v.getLocationInWindow(at);
            Bitmap shot = SettingsMenu.copyOfApp(new Rect(Math.round(at[0] + pill.left), Math.round(at[1] + pill.top),
                    Math.round(at[0] + pill.right), Math.round(at[1] + pill.bottom)));
            if (shot == null) return null;
            List<Tab> tabs = new ArrayList<>();
            float firstLeft = Float.NaN, lastRight = Float.NaN;
            for (int i = 0; i < group.getChildCount(); i++) {
                View tab = group.getChildAt(i);
                if (tab.getVisibility() != View.VISIBLE || tab.getWidth() == 0) continue;
                float l = Math.max(pill.left, tab.getLeft() + tab.getTranslationX()) - pill.left;
                float r = Math.min(pill.right, tab.getRight() + tab.getTranslationX()) - pill.left;
                if (r <= l) continue;
                CharSequence d = tab.getContentDescription();
                tabs.add(new Tab(l, r, d == null ? "" : d.toString()));
                if (Float.isNaN(firstLeft)) firstLeft = l;
                lastRight = r;
            }
            if (tabs.isEmpty()) {
                shot.recycle();
                return null;
            }
            // The pill's color, from its ends; then the tabs drawn on their own over clear.
            int fill = average(shot, Math.round(firstLeft), Math.round(pill.width() - lastRight));
            Bitmap icons = Bitmap.createBitmap(shot.getWidth(), shot.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(icons);
            for (int i = 0; i < group.getChildCount(); i++) {
                View tab = group.getChildAt(i);
                if (tab.getVisibility() != View.VISIBLE || tab.getWidth() == 0) continue;
                float dx = tab.getLeft() + tab.getTranslationX() - pill.left, dy = tab.getTop() + tab.getTranslationY() - pill.top;
                int save = canvas.save();
                try {
                    canvas.translate(dx, dy);
                    canvas.clipRect(0, 0, tab.getWidth(), tab.getHeight());
                    tab.draw(canvas);
                } catch (Throwable t) {
                    // A picture this canvas can't draw (a hardware bitmap): its spot from the screen instead.
                    canvas.restoreToCount(save);
                    save = canvas.save();
                    Rect from = new Rect(Math.round(dx), Math.round(dy), Math.round(dx + tab.getWidth()), Math.round(dy + tab.getHeight()));
                    if (from.intersect(0, 0, shot.getWidth(), shot.getHeight())) canvas.drawBitmap(shot, from, from, null);
                }
                canvas.restoreToCount(save);
            }
            Bitmap avatar = avatar(group, icons, at, pill, activity.getResources().getDisplayMetrics().density);
            shot.recycle();
            return new RealBar(icons, fill, avatar, tabs, firstLeft, pill.width() - lastRight, corner);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * The profile picture: in the profile tab (the last one if none says so), its largest square
     * view, cut a little inside so a ring around it is left out.
     */
    private static Bitmap avatar(ViewGroup bar, Bitmap icons, int[] barAt, RectF pill, float density) {
        try {
            View profile = null;
            for (int i = 0; i < bar.getChildCount(); i++) {
                View tab = bar.getChildAt(i);
                if (tab.getVisibility() != View.VISIBLE) continue;
                CharSequence d = tab.getContentDescription();
                if (d != null && d.toString().toLowerCase(java.util.Locale.ROOT).contains("profile")) profile = tab;
                if (profile == null && i == bar.getChildCount() - 1) profile = tab;
            }
            if (profile == null) return null;
            View best = null;
            List<View> todo = new ArrayList<>();
            todo.add(profile);
            while (!todo.isEmpty()) {
                View v = todo.remove(todo.size() - 1);
                if (v.getVisibility() != View.VISIBLE) continue;
                int w = v.getWidth(), h = v.getHeight();
                if (v != profile && Math.abs(w - h) <= Math.max(2, w / 12) && w >= 16 * density
                        && w <= profile.getHeight() && (best == null || w > best.getWidth())) best = v;
                if (v instanceof ViewGroup) {
                    ViewGroup g = (ViewGroup) v;
                    for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
                }
            }
            if (best == null) return null;
            int[] at = new int[2];
            best.getLocationInWindow(at);
            float left = at[0] - barAt[0] - pill.left, top = at[1] - barAt[1] - pill.top;
            float inset = best.getWidth() * 0.14f, side = best.getWidth() - 2 * inset;
            int l = Math.round(left + inset), t = Math.round(top + inset), n = Math.round(side);
            if (l < 0 || t < 0 || n < 4 || l + n > icons.getWidth() || t + n > icons.getHeight()) return null;
            return Bitmap.createBitmap(icons, l, t, n, n);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * The pill's color: the average of its left end or its right end, whichever isn't under the
     * selection (the selection is lighter on a dark bar, darker on a light one).
     */
    private static int average(Bitmap shot, int left, int right) {
        int h = shot.getHeight(), w = shot.getWidth();
        int a = average(shot, h / 3, Math.max(h / 3 + 1, left), h);
        int b = average(shot, w - Math.max(h / 3 + 1, right), w - h / 3, h);
        boolean darkBar = luma(a) + luma(b) < 2 * 128;
        return darkBar ? (luma(a) <= luma(b) ? a : b) : (luma(a) >= luma(b) ? a : b);
    }

    private static int average(Bitmap shot, int from, int to, int h) {
        long r = 0, g = 0, b = 0, n = 0;
        for (int y = h / 4; y < h * 3 / 4; y += 2) {
            for (int x = Math.max(0, from); x < Math.min(shot.getWidth(), to); x += 2) {
                int c = shot.getPixel(x, y);
                r += (c >> 16) & 0xFF;
                g += (c >> 8) & 0xFF;
                b += c & 0xFF;
                n++;
            }
        }
        if (n == 0) return 0xFF1C1C1E;
        return 0xFF000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }

    private static int luma(int c) {
        return (((c >> 16) & 0xFF) * 3 + ((c >> 8) & 0xFF) * 6 + (c & 0xFF)) / 10;
    }

    /**
     * Draws the bar centered on ({@code cx}, {@code cy}), in a canvas counted in dp, at most
     * {@code maxW} dp wide, scaled by {@code scale}; tab {@code i} at {@code shown[i]} of its width
     * (null: all whole). A soft shadow under it.
     */
    public void draw(Canvas c, float cx, float cy, float maxW, float density, float scale, float[] shown, boolean dark) {
        if (picture.isRecycled()) return;
        float px = picture.getWidth(), ph = picture.getHeight();
        float fit = Math.min(1f / density, maxW / px) * scale;
        float total = capLeft + capRight;
        for (int i = 0; i < tabs.size(); i++) total += (tabs.get(i).right - tabs.get(i).left) * share(shown, i);
        float bw = total * fit, bh = ph * fit;
        float left = cx - bw / 2f, top = cy - bh / 2f;
        float r = Math.min(radius * fit, bh / 2f);
        dst.set(left, top, left + bw, top + bh);
        // The pill: its own color, a touch lighter at the top, a thin light rim, a soft shadow.
        shade.setShader(null);
        shade.setStyle(Paint.Style.FILL);
        shade.setColor(fill);
        shade.setShadowLayer(22f, 0f, 10f, dark ? 0x99000000 : 0x33000000);
        c.drawRoundRect(dst, r, r, shade);
        shade.clearShadowLayer();
        shade.setShader(new android.graphics.LinearGradient(0, top, 0, top + bh, 0x1FFFFFFF, 0x00FFFFFF,
                android.graphics.Shader.TileMode.CLAMP));
        c.drawRoundRect(dst, r, r, shade);
        shade.setShader(null);
        shade.setStyle(Paint.Style.STROKE);
        shade.setStrokeWidth(0.8f);
        shade.setColor(dark ? 0x38FFFFFF : 0x1A000000);
        c.drawRoundRect(dst, r, r, shade);
        shade.setStyle(Paint.Style.FILL);
        c.save();
        clip.reset();
        clip.addRoundRect(dst, r, r, Path.Direction.CW);
        c.clipPath(clip);
        float x = left;
        x = piece(c, 0f, capLeft, capLeft, x, top, fit, 1f);
        for (int i = 0; i < tabs.size(); i++) {
            Tab t = tabs.get(i);
            float f = share(shown, i);
            x = piece(c, t.left, t.right, (t.right - t.left) * f, x, top, fit, f);
        }
        piece(c, px - capRight, px, capRight, x, top, fit, 1f);
        c.restore();
    }

    private static float share(float[] shown, int i) {
        return shown == null || i >= shown.length ? 1f : Math.max(0f, Math.min(1f, shown[i]));
    }

    /** The picture's columns {@code from} to {@code to} into {@code width} pixels, cropped evenly from both sides. */
    private float piece(Canvas c, float from, float to, float width, float x, float top, float fit, float alpha) {
        if (width <= 0.5f || alpha <= 0.01f) return x + width * fit;
        float cut = ((to - from) - width) / 2f;
        src.set(Math.round(from + cut), 0, Math.round(to - cut), picture.getHeight());
        dst.set(x, top, x + width * fit, top + picture.getHeight() * fit);
        image.setAlpha(Math.round(255 * alpha));
        c.drawBitmap(picture, src, dst, image);
        return x + width * fit;
    }
}
