package app.ayham.extension.music.features;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

/**
 * The covers in YT's art pager while the listener swipes between songs, drawn at our cover's size so
 * they follow the finger (Morphe 2.7.0's Apple Music player does the same: AppleMusicPlayerPatch
 * updateSwipe). YT's pager stays transparent; ArtBackdrop draws these in its place.
 */
final class SwipePages {
    /** Morphe's bounds: a page this far off (of the pager's width) is off screen; under a pixel is at rest. */
    private static final float OFF_SCREEN = 0.99f, AT_REST_PX = 1f;

    private static final class Page {
        final View view;
        final Bitmap cover;
        /** From the screen's centre, px on our screen-wide pages. */
        final float offset;

        Page(View view, Bitmap cover, float offset) {
            this.view = view;
            this.cover = cover;
            this.offset = offset;
        }
    }

    private static List<Page> pages = new ArrayList<>();
    /** The page the swipe began on. */
    private static Page home;
    private static final int[] loc = new int[2];
    private static final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final Rect src = new Rect();
    private static final RectF dst = new RectF();
    private static final Path round = new Path();

    private SwipePages() {
    }

    /** A square cover rests in the centre of the shown pager (Morphe's centeredPageShown). */
    private static boolean centred;

    /**
     * Reads the pager's pages for this frame. True while one of them is off its resting place.
     * keep: during a swipe the last pages stay when the pager has none to show (YT hides them once
     * its own art is back); else they would be the next swipe's first ones.
     */
    static boolean read(View pager, int screenW, boolean keep) {
        List<Page> seen = new ArrayList<>(2);
        boolean moved = false;
        centred = false;
        if (pager instanceof ViewGroup && pager.isShown() && pager.getWidth() > 0) {
            pager.getLocationInWindow(loc);
            moved = collect((ViewGroup) pager, loc[0] + pager.getWidth() / 2f, pager.getWidth(), screenW, 1f, seen);
        }
        if (!seen.isEmpty() || !keep) pages = seen;
        if (keep && home == null) begin(); // the swipe began before YT had its pages up
        return moved;
    }

    static boolean centred() {
        return centred;
    }

    private static boolean collect(ViewGroup g, float centre, int pagerW, int screenW, float alpha, List<Page> out) {
        boolean moved = false;
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v.getVisibility() != View.VISIBLE) continue;
            if (v instanceof ViewGroup) {
                moved |= collect((ViewGroup) v, centre, pagerW, screenW, alpha * v.getAlpha(), out);
                continue;
            }
            if (!(v instanceof ImageView) || v.getWidth() < pagerW / 2) continue;
            v.getLocationInWindow(loc);
            float off = loc[0] + v.getWidth() / 2f - centre;
            if (!onScreen(off, pagerW)) continue;
            Drawable d = ArtBackdrop.top(((ImageView) v).getDrawable());
            Bitmap b = d instanceof BitmapDrawable ? ((BitmapDrawable) d).getBitmap() : null;
            if (b == null || b.isRecycled()) continue;
            if (Math.abs(off) > AT_REST_PX) moved = true;
            else if (alpha * v.getAlpha() >= 0.5f && Math.abs(b.getWidth() - b.getHeight()) <= 0.03f * b.getHeight()) centred = true;
            out.add(new Page(v, b, off * screenW / pagerW));
        }
        return moved;
    }

    static boolean onScreen(float offset, int pagerW) {
        return Math.abs(offset) < pagerW * OFF_SCREEN;
    }

    /** A swipe begins: the page nearest the centre is the song it began on. */
    static void begin() {
        home = null;
        float best = Float.MAX_VALUE;
        for (Page p : pages) {
            if (Math.abs(p.offset) < best) {
                best = Math.abs(p.offset);
                home = p;
            }
        }
    }

    static void clear() {
        pages = new ArrayList<>();
        home = null;
    }

    static boolean any() {
        return !pages.isEmpty();
    }

    /** Where the song the swipe began on is now, or NaN once it is off the screen. */
    static float homeOffset() {
        Page p = homePage();
        return p == null ? Float.NaN : p.offset;
    }

    /** That page in this frame: its view (two songs of an album can share one cover bitmap), else its cover (YT made its view anew). */
    private static Page homePage() {
        if (home == null) return null;
        for (Page p : pages) if (p.view == home.view && p.cover == home.cover) return p;
        for (Page p : pages) if (p.cover == home.cover) return p;
        return null;
    }

    /**
     * Draws the pages: each a screen wide, its cover [side] px square at x, y in it, faded at the
     * bottom as far as the banner is up (e) and with the card's corners as far as it is not.
     * withoutHome: the first song's page is drawn by the caller (its clip's last frame).
     */
    static void draw(Canvas c, float screenW, float x, float y, float side, float corner, float e, boolean withoutHome) {
        int layer = c.saveLayer(0, y, screenW, y + side, null);
        Page first = withoutHome ? homePage() : null;
        for (Page p : pages) {
            if (p.cover.isRecycled() || p == first) continue;
            int save = c.save();
            c.clipRect(p.offset, y, p.offset + screenW, y + side);
            dst.set(p.offset + x, y, p.offset + x + side, y + side);
            if (corner >= 1f) {
                round.rewind();
                round.addRoundRect(dst, corner, corner, Path.Direction.CW);
                c.clipPath(round);
            }
            square(p.cover.getWidth(), p.cover.getHeight(), src);
            c.drawBitmap(p.cover, src, dst, paint);
            c.restoreToCount(save);
        }
        if (e > 0f) c.drawRect(0, y, screenW, y + side, FullArt.coverMask(y, side, e));
        c.restoreToCount(layer);
    }

    /** The centre square of a w x h cover. */
    static void square(int w, int h, Rect out) {
        int s = Math.min(w, h);
        out.set((w - s) / 2, (h - s) / 2, (w - s) / 2 + s, (h - s) / 2 + s);
    }
}
