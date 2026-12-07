/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5946
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.shorts;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewOverlay;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

import app.morphe.extension.youtube.patches.general.GlassNavigationBar;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * Carries the glow of the Shorts ambient mode out of the page, to the status bar and to the navigation bars of the
 * window, which the page cannot draw on.
 * <p>
 * The glow is the one that {@link ShortsAmbientView} makes from its single copy of the video: a picture of the whole
 * window, in which the rows of the bars are darker and richer. This class only draws it, in three places:
 * <ul>
 * <li>The rows of the status bar, above the page, and the rows below the page, such as the navigation bar of the app
 * and the area behind the system navigation buttons. One drawable in the overlay of the window draws both, over
 * everything else, with the blend mode that keeps the lighter of the two colors. The black of a bar becomes the
 * glow, and the icons, the text and any bar that is lighter than the glow stay as they are.
 * <li>The glass navigation bar paints its own background black and draws its capsule over it, so the overlay leaves
 * its rows alone, down to the area of the system navigation buttons. The bar draws the glow itself in those rows,
 * between the black and the capsule: {@link #drawBar}. The rows from the start of that area are the window's, also
 * where the bar is laid out over them, and the overlay draws them.
 * <li>Nothing is drawn over the picture of the video.
 * </ul>
 * Nothing here changes the colors, the flags or the visibility of the window and of its bars.
 * <p>
 * Main thread only.
 */
public final class ShortsAmbientEdges {
    private static final long FADE_MS = 300;

    /** Finds the glass navigation bar of a window, if one is drawn there. Replaced in tests. */
    interface BarLookup {
        @Nullable
        View findBar(View window);
    }

    private static final BarLookup DEFAULT_BAR_LOOKUP = GlassNavigationBar::getBar;
    private static BarLookup barLookup = DEFAULT_BAR_LOOKUP;

    /** The overlays by window. A window is the decor view, which the overlay does not keep alive. */
    private static final WeakHashMap<View, Overlay> overlays = new WeakHashMap<>();

    private static final Paint barPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final Rect barDestination = new Rect();
    private static final int[] barLocation = new int[2];

    private ShortsAmbientEdges() {
    }

    // region Glow

    /**
     * The glow of one Shorts page: its picture, where the picture and the bars are in the window, and how much of it
     * shows. The page keeps it up to date and the places that draw it only read it.
     */
    static final class Glow {
        @Nullable
        Bitmap bitmap;
        private int[] pixels = new int[0];
        private boolean ready;

        int windowWidth;
        int windowHeight;
        /** Where the page is in the window. */
        int pageLeft;
        int pageTop;
        /** The picture of the video, without the bars that are part of it, in the window. */
        final Rect picture = new Rect();
        /** The rows of the window above this and from {@link #bottomBarStart} are the bars. */
        int topBarEnd;
        int bottomBarStart;
        /**
         * Where the area of the system navigation buttons starts, which is the navigation bars inset of the window.
         * The window owns the rows from here, also where the glass bar of the app is laid out over them.
         */
        int systemNavStart;

        /** How much of the glow shows, from 0 to 1, and where it is going. */
        float fade;
        float fadeTarget;
        long fadeTime;

        /** @return true if the place of the page, the picture or the bars changed. */
        boolean setLayout(int windowWidth, int windowHeight, int pageLeft, int pageTop, int left, int top, int right,
                          int bottom, int topBarEnd, int bottomBarStart, int systemNavStart) {
            boolean changed = this.windowWidth != windowWidth || this.windowHeight != windowHeight
                    || this.pageLeft != pageLeft || this.pageTop != pageTop || picture.left != left
                    || picture.top != top || picture.right != right || picture.bottom != bottom
                    || this.topBarEnd != topBarEnd || this.bottomBarStart != bottomBarStart
                    || this.systemNavStart != systemNavStart;
            this.windowWidth = windowWidth;
            this.windowHeight = windowHeight;
            this.pageLeft = pageLeft;
            this.pageTop = pageTop;
            picture.set(left, top, right, bottom);
            this.topBarEnd = topBarEnd;
            this.bottomBarStart = bottomBarStart;
            this.systemNavStart = systemNavStart;
            return changed;
        }

        /** The pixels to draw the picture of the glow into, once it is {@link #finishPicture()}. */
        int[] beginPicture(int width, int height) {
            if (bitmap == null || bitmap.getWidth() != width || bitmap.getHeight() != height) {
                bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                pixels = new int[width * height];
            }
            return pixels;
        }

        void finishPicture() {
            Bitmap glow = bitmap;
            if (glow == null) return;

            glow.setPixels(pixels, 0, glow.getWidth(), 0, 0, glow.getWidth(), glow.getHeight());
            ready = true;
        }

        /** @return true if there is something to draw. */
        boolean isShowing() {
            return fade > 0f && ready && bitmap != null;
        }

        int alpha() {
            return Math.round(fade * 255f);
        }

        /** @return true if the target changed. */
        boolean setFadeTarget(float wanted, long now) {
            if (wanted == fadeTarget) return false;

            fadeTarget = wanted;
            fadeTime = now;
            return true;
        }

        /** Starts showing the glow again from nothing. */
        void restartFade(long now) {
            fade = 0f;
            fadeTime = now;
        }

        /** @return true while the glow still fades. */
        boolean stepFade(long now) {
            if (fade == fadeTarget) return false;

            float step = (now - fadeTime) / (float) FADE_MS;
            fadeTime = now;
            fade = fadeTarget > fade ? Math.min(fadeTarget, fade + step) : Math.max(fadeTarget, fade - step);
            return fade != fadeTarget;
        }

        /** Forgets the picture and the colors, so none of them shows when the page comes back. */
        void clear() {
            ready = false;
            fade = 0f;
            fadeTarget = 0f;
        }

        /** Sets the destination of the picture of the glow, which is stretched over the window. */
        void windowBounds(Rect destination, int offsetX, int offsetY) {
            destination.set(-offsetX, -offsetY, windowWidth - offsetX, windowHeight - offsetY);
        }
    }

    // endregion

    // region Ownership

    /**
     * Makes the glow of a page the one that is drawn in the bars of its window.
     * The last page to claim a window wins, as a new page takes over from the one that is swiped away.
     */
    static void claim(View window, Glow glow) {
        Overlay overlay = overlays.get(window);
        if (overlay == null) {
            overlay = new Overlay(window);
            overlays.put(window, overlay);
        }

        overlay.claim(glow);
    }

    /** Takes the glow of a page out of its window at once. A claim of a page that took over later stays. */
    static void release(@Nullable View window, Glow glow) {
        Overlay overlay = window == null ? null : overlays.get(window);
        if (overlay == null) return;

        overlay.release(glow);
        if (overlay.isEmpty()) overlays.remove(window);
    }

    /** Draws the bars of a window again, after the glow of its page changed. */
    static void invalidate(@Nullable View window) {
        if (window == null) return;

        window.invalidate();
        View bar = barLookup.findBar(window);
        if (bar != null) bar.invalidate();
    }

    /**
     * Injection point of the system navigation bar color: it adds its own opaque drawable to the overlay of the
     * window, and the glow has to stay above it, or it would cover the glow.
     */
    public static void keepAboveSystemOverlays(View window) {
        Overlay overlay = overlays.get(window);
        if (overlay != null) overlay.moveToTop();
    }

    @Nullable
    private static Glow glowOf(View window) {
        Overlay overlay = overlays.get(window);
        return overlay == null ? null : overlay.current();
    }

    // endregion

    // region Glass navigation bar

    /**
     * Draws the glow of the Shorts page in the background of the glass navigation bar. It is called by the glass
     * after it painted the bar black and before it draws the capsule, so the capsule, its shadow and its buttons stay
     * over the glow.
     * <p>
     * Only the rows above the area of the system navigation buttons are drawn here. The glass bar may be laid out
     * over that area, but the window owns it, and the overlay draws the glow there, over what else the window draws.
     *
     * @param bar    The navigation bar, which the glass is the background of.
     * @param bounds The bounds of the glass, which are the bounds of the bar.
     */
    public static void drawBar(View bar, Canvas canvas, Rect bounds) {
        Glow glow = glowOf(bar.getRootView());
        if (glow == null || !glow.isShowing() || !ShortsPlayerState.getCurrent().isOpen()) return;

        bar.getLocationInWindow(barLocation);
        // The rows above the system area, as the bar sees them.
        int ownedBottom = Math.min(bounds.bottom, glow.systemNavStart - barLocation[1]);
        if (ownedBottom <= bounds.top) return;

        glow.windowBounds(barDestination, barLocation[0], barLocation[1]);
        barPaint.setAlpha(glow.alpha());

        int saved = canvas.save();
        canvas.clipRect(bounds.left, bounds.top, bounds.right, ownedBottom);
        canvas.clipOutRect(glow.picture.left - barLocation[0], glow.picture.top - barLocation[1],
                glow.picture.right - barLocation[0], glow.picture.bottom - barLocation[1]);
        canvas.drawBitmap(glow.bitmap, null, barDestination, barPaint);
        canvas.restoreToCount(saved);
    }

    // endregion

    /** The drawable in the overlay of a window that draws the glow in its bars. */
    private static final class Overlay extends Drawable {
        private final WeakReference<View> windowRef;
        private final ArrayList<Glow> claims = new ArrayList<>(2);
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Rect destination = new Rect();
        private final Rect barBounds = new Rect();
        private final int[] location = new int[2];
        private boolean added;

        Overlay(View window) {
            windowRef = new WeakReference<>(window);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.LIGHTEN));
        }

        @Nullable
        Glow current() {
            return claims.isEmpty() ? null : claims.get(claims.size() - 1);
        }

        boolean isEmpty() {
            return claims.isEmpty();
        }

        void claim(Glow glow) {
            claims.remove(glow);
            claims.add(glow);
            View window = windowRef.get();
            if (window == null) return;

            if (!added) {
                window.getOverlay().add(this);
                added = true;
            }
            window.invalidate();
        }

        void release(Glow glow) {
            claims.remove(glow);
            View window = windowRef.get();
            if (window == null) return;

            if (claims.isEmpty() && added) {
                window.getOverlay().remove(this);
                added = false;
            }
            window.invalidate();
        }

        void moveToTop() {
            View window = windowRef.get();
            if (window == null || !added) return;

            ViewOverlay overlay = window.getOverlay();
            overlay.remove(this);
            overlay.add(this);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Glow glow = current();
            View window = windowRef.get();
            if (glow == null || window == null || !glow.isShowing() || !ShortsPlayerState.getCurrent().isOpen()) {
                return;
            }

            glow.windowBounds(destination, 0, 0);
            paint.setAlpha(glow.alpha());

            if (glow.topBarEnd > 0) {
                drawBand(canvas, glow, 0, Math.min(glow.topBarEnd, glow.windowHeight), false, window);
            }
            if (glow.bottomBarStart < glow.windowHeight) {
                drawBand(canvas, glow, Math.max(0, glow.bottomBarStart), glow.windowHeight, true, window);
            }
        }

        /** Draws the glow in some rows of the window, but not over the picture, and not over the glass bar. */
        private void drawBand(Canvas canvas, Glow glow, int top, int bottom, boolean mayHoldGlassBar, View window) {
            int saved = canvas.save();
            canvas.clipRect(0, top, glow.windowWidth, bottom);
            canvas.clipOutRect(glow.picture);
            if (mayHoldGlassBar && findGlassBar(window, glow)) canvas.clipOutRect(barBounds);
            canvas.drawBitmap(glow.bitmap, null, destination, paint);
            canvas.restoreToCount(saved);
        }

        /**
         * The rows of the glass bar that are above the area of the system navigation buttons. The bar paints them black
         * and draws the glow in them, so it owns them. The rest of its rows are the window's, which the overlay draws.
         */
        private boolean findGlassBar(View window, Glow glow) {
            View bar = barLookup.findBar(window);
            if (bar == null) return false;

            bar.getLocationInWindow(location);
            barBounds.set(location[0], location[1], location[0] + bar.getWidth(),
                    Math.min(location[1] + bar.getHeight(), glow.systemNavStart));
            return !barBounds.isEmpty();
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** For tests: replaces how the glass navigation bar of a window is found, or restores it with null. */
    static void setBarLookup(@Nullable BarLookup lookup) {
        barLookup = lookup == null ? DEFAULT_BAR_LOOKUP : lookup;
    }
}
