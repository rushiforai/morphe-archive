package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Glow on Reels: when a reel doesn't fill the screen (4:5, 1:1, 16:9 leave bars above and below),
 * the bars are lit in the reel's colors. The colors come from the 16 points of the cover Instagram
 * already decoded, or else of the player's first frame, once per reel; with "Follows the video"
 * {@link GlowVideo} updates them once a second while it plays.
 *
 * The light is the background of the reel's page, behind the player (never a SurfaceView is drawn
 * into), so it is drawn when the page is. Its texture is made for where the video was and drawn
 * stretched to where the video is now, so a zoom or a shrink moves the light with the video; it is
 * made again only for new colors, or once the video has stayed put at a new place for a moment.
 * Zooms and shrinks are scale changes that don't redraw the page: after a layout, the place of the
 * video is checked a few times a second until it stops moving, and the page drawn again when it
 * moved. A reel the zoom of Liquid Glass fills the screen with, or one that fills it itself, shows
 * no bars, and nothing is built for it.
 *
 * Litho may mount the video layout before its page is in the pager. The light waits for the page
 * then: on the video layout itself it lay over the reel as a card of its own colors. A post of
 * photos gets none: it shows its photos outside the video layout, whose video is only a small box
 * in the middle, never shown.
 *
 * A reel's page is reused for other reels: when it comes back on screen, or Litho mounts its video
 * layout again, colors from a cover it no longer shows are dropped and read again.
 */
public final class ReelGlow {
    private ReelGlow() {
    }

    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Glow on Reels");
    private static final int MAX_FAILURES = 5;
    /** The bars' light fades out over this part of the bar's height (more for a larger spread). */
    private static final float REACH_BASE = 0.5f;
    private static final float REACH_SPAN = 0.5f;
    /** Alpha next to the video: base + span * strength (0 to 1), and what is left of it at the far edge. */
    private static final float PEAK_BASE = 0.45f;
    private static final float PEAK_SPAN = 0.5f;
    private static final float TAIL = 0.45f;
    /** Luminance the light may reach: the caption and the header are white text over it, kept at 4.5:1. */
    private static final float CAP = 0.18f;
    /** Bars thinner than this show no light. */
    private static final float MIN_BAR_DP = 3;
    private static final long FIRST_FRAME_MS = 700;
    private static final int FIRST_FRAME_TRIES = 3;
    /** How often the video's place is checked while it moves, and for how many checks at most. */
    private static final long SETTLE_MS = 120;
    private static final int SETTLE_CHECKS = 30;
    /** The texture is made again once the video has kept its new place this long. */
    private static final long REBUILD_MS = 200;
    /** Places closer than this (px) count as the same. */
    private static final float SAME_PX = 1.5f;

    private static boolean ready;
    private static boolean enabled;
    private static boolean follow;
    private static boolean failed;
    private static int failures;
    private static float strength;
    private static float spread;
    private static int idLayout, idContainer, idPager, idPhotos;

    private static final WeakHashMap<View, Reel> REELS = new WeakHashMap<>();
    private static final int[] SAMPLE = new int[PostGlow.GRID * PostGlow.GRID];

    /** Whether the glow on Reels is on. Read once. */
    static boolean enabled() {
        if (!ready) init();
        return enabled && !failed;
    }

    /** Whether the reel's glow follows the video. */
    static boolean follows() {
        if (!ready) init();
        return enabled && follow && !failed;
    }

    private static void init() {
        ready = true;
        try {
            // The glow's strength and spread are read here, so the glow itself has to be on.
            if (!LookEngine.supported() || !LookPatch.SETTINGS.isActive() || !LookSettings.reelGlow()) {
                return;
            }
            enabled = true;
            follow = LookSettings.GLOW.get() == LookSettings.GLOW_VIDEO;
            strength = LookSettings.GLOW_STRENGTH.get() / 100f;
            spread = LookSettings.GLOW_SPREAD.get() / 100f;
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void fail(Throwable t) {
        Health.report(FEATURE, t);
        failed = true;
        enabled = false;
    }

    private static void skip(Throwable t) {
        failures++;
        if (failures >= MAX_FAILURES) fail(t);
        else if (failures == 1) Log.w(TAG, "Reel glow skipped a reel: " + t);
    }

    private static void resolve(View v) {
        Context c = v.getContext();
        idLayout = v.getResources().getIdentifier("clips_viewer_video_layout", "id", c.getPackageName());
        idContainer = v.getResources().getIdentifier("clips_video_container", "id", c.getPackageName());
        idPager = v.getResources().getIdentifier("clips_viewer_view_pager", "id", c.getPackageName());
        idPhotos = v.getResources().getIdentifier("clips_carousel_viewpager", "id", c.getPackageName());
        // No ids: nothing here is a reel.
        if (idLayout == 0 || idContainer == 0 || idPager == 0) fail(new IllegalStateException("no reel ids"));
    }

    /** Hook (from PostShapes.onMount): Litho mounted [child] with [id]. A reel's video layout gets its light. */
    static void onMount(View child, int id) {
        if (!ready) init();
        if (!enabled || failed) return;
        try {
            if (idLayout == 0) resolve(child);
            if (id != idLayout || !(child instanceof ViewGroup)) return;
            Reel reel = REELS.get(child);
            // Mounted again: it may show another reel now.
            if (reel != null) reel.rebind();
            reelOf((ViewGroup) child);
        } catch (Throwable t) {
            skip(t);
        }
    }

    /** Hook (from PostGlow.onImage): a picture was set. The cover of a reel gives it its colors. */
    static void onImage(ImageView view) {
        if (!ready) init();
        if (!enabled || failed) return;
        try {
            if (idLayout == 0) resolve(view);
            if (idLayout == 0) return;
            ViewParent p = view.getParent();
            for (int level = 0; level < 3 && p instanceof View; level++, p = p.getParent()) {
                if (((View) p).getId() != idLayout || !(p instanceof ViewGroup)) continue;
                Bitmap bitmap = PostGlow.bitmapOf(view);
                if (bitmap == null || bitmap.isRecycled()) return;
                Reel reel = reelOf((ViewGroup) p);
                if (reel.colors != null && reel.cover != null && reel.cover.get() == bitmap
                        && reel.coverGeneration == bitmap.getGenerationId()) {
                    return;
                }
                if (!PostGlow.sample(bitmap, SAMPLE)) return;
                reel.cover = new WeakReference<>(bitmap);
                reel.coverView = new WeakReference<>(view);
                reel.coverGeneration = bitmap.getGenerationId();
                reel.setColors(SAMPLE);
                return;
            }
        } catch (Throwable t) {
            skip(t);
        }
    }

    /** The playing reels' players, for {@link GlowVideo}. */
    static ArrayList<TextureView> videoViews() {
        ArrayList<TextureView> out = new ArrayList<>(2);
        for (View layout : REELS.keySet()) {
            if (!layout.isAttachedToWindow()) continue;
            TextureView tv = playerOf((ViewGroup) layout);
            if (tv != null) out.add(tv);
        }
        return out;
    }

    static boolean colorsOf(TextureView tv, int[] out) {
        Reel reel = reelOfPlayer(tv);
        if (reel == null || reel.colors == null) return false;
        System.arraycopy(reel.colors, 0, out, 0, out.length);
        return true;
    }

    static void setColors(TextureView tv, int[] colors) {
        Reel reel = reelOfPlayer(tv);
        if (reel == null || failed) return;
        try {
            reel.setColors(colors);
        } catch (Throwable t) {
            skip(t);
        }
    }

    private static Reel reelOfPlayer(TextureView tv) {
        ViewParent p = tv.getParent();
        for (int level = 0; level < 4 && p instanceof View; level++, p = p.getParent()) {
            if (((View) p).getId() == idLayout) return REELS.get(p);
        }
        return null;
    }

    private static TextureView playerOf(ViewGroup layout) {
        for (int i = 0; i < layout.getChildCount(); i++) {
            View c = layout.getChildAt(i);
            if (c.getId() != idContainer || !(c instanceof ViewGroup)) continue;
            ViewGroup container = (ViewGroup) c;
            for (int j = 0; j < container.getChildCount(); j++) {
                if (container.getChildAt(j) instanceof TextureView) return (TextureView) container.getChildAt(j);
            }
        }
        return null;
    }

    /** The reel's state, with its light installed as the layout's background. */
    private static Reel reelOf(ViewGroup layout) {
        Reel reel = REELS.get(layout);
        if (reel == null) {
            reel = new Reel(layout);
            REELS.put(layout, reel);
            reel.firstFrame();
        }
        reel.install();
        GlowVideo.kick();
        return reel;
    }

    /**
     * The page of the reels pager that holds [layout]. A reel narrower than the screen is shrunk by a
     * view above its video layout, so the bars lie outside the layout and the page has to draw them.
     * Null while the layout isn't in a pager (yet).
     */
    private static ViewGroup pageOf(ViewGroup layout) {
        View v = layout;
        for (int level = 0; level < 12; level++) {
            ViewParent p = v.getParent();
            if (!(p instanceof View)) return null;
            ViewParent pp = p.getParent();
            if (pp instanceof View && ((View) pp).getId() == idPager && v instanceof ViewGroup) return (ViewGroup) v;
            v = (View) p;
        }
        return null;
    }

    /** Whether [page] shows a post of photos instead of a video. */
    private static boolean showsPhotos(View page) {
        View photos = idPhotos == 0 ? null : page.findViewById(idPhotos);
        return photos != null && photos.isShown() && photos.getHeight() > 0;
    }

    private static View containerOf(ViewGroup layout) {
        View container = null;
        for (int i = 0; i < layout.getChildCount(); i++) {
            if (layout.getChildAt(i).getId() == idContainer) container = layout.getChildAt(i);
        }
        return container;
    }

    private static boolean same(RectF a, RectF b) {
        return Math.abs(a.left - b.left) < SAME_PX && Math.abs(a.top - b.top) < SAME_PX
                && Math.abs(a.right - b.right) < SAME_PX && Math.abs(a.bottom - b.bottom) < SAME_PX;
    }

    private static final class Reel {
        final WeakReference<ViewGroup> layout;
        /** The page the light is on, found once the layout is in one (see {@link #install}). */
        WeakReference<ViewGroup> page = new WeakReference<>(null);
        final Light light = new Light(this);
        int[] colors;
        int version;
        WeakReference<Bitmap> cover;
        WeakReference<ImageView> coverView = new WeakReference<>(null);
        int coverGeneration;
        Drawable installed;
        /** The page's own background, under the light. */
        Drawable under;
        int tries;
        WeakReference<View> watched = new WeakReference<>(null);
        /** Where the video was when the page last drew its light. */
        final RectF drawn = new RectF();
        final RectF now = new RectF();
        boolean settlePosted;
        int settleChecks;
        int stable;
        ViewTreeObserver observer;

        /** A layout of the video starts the checks of its place. */
        final View.OnLayoutChangeListener watch = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                settle();
            }
        };

        /** Any layout in the window, such as a sheet coming up: the video may get shrunk. */
        final ViewTreeObserver.OnGlobalLayoutListener windowLayout = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                settle();
            }
        };

        final Runnable check = new Runnable() {
            @Override
            public void run() {
                settlePosted = false;
                ViewGroup l = layout.get();
                ViewGroup p = page.get();
                if (l == null || p == null || colors == null || failed || !p.isAttachedToWindow()) return;
                try {
                    View container = containerOf(l);
                    if (container == null || showsPhotos(p) || !videoRect(container, p, now)) return;
                    if (same(now, drawn)) {
                        stable++;
                    } else {
                        stable = 0;
                        // The draw sets it too; without one (no bars) the checks still come to rest.
                        drawn.set(now);
                        p.invalidate();
                    }
                    if (stable < 2 && ++settleChecks < SETTLE_CHECKS) {
                        settlePosted = true;
                        p.postDelayed(this, SETTLE_MS);
                    }
                } catch (Throwable t) {
                    skip(t);
                }
            }
        };

        final Runnable frame = new Runnable() {
            @Override
            public void run() {
                ViewGroup v = layout.get();
                if (v == null || colors != null || failed || !v.isAttachedToWindow()) return;
                try {
                    TextureView tv = playerOf(v);
                    if (tv != null && tv.isShown() && GlowVideo.read(tv, SAMPLE)) {
                        setColors(SAMPLE);
                    } else if (++tries < FIRST_FRAME_TRIES) {
                        v.postDelayed(this, FIRST_FRAME_MS);
                    }
                } catch (Throwable t) {
                    skip(t);
                }
            }
        };

        Reel(ViewGroup layout) {
            this.layout = new WeakReference<>(layout);
            layout.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    try {
                        observe(v);
                        install();
                        rebind();
                        settle();
                    } catch (Throwable t) {
                        skip(t);
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    try {
                        unobserve();
                        v.removeCallbacks(frame);
                        uninstall();
                    } catch (Throwable t) {
                        skip(t);
                    }
                }
            });
            if (layout.isAttachedToWindow()) observe(layout);
        }

        private void observe(View v) {
            unobserve();
            observer = v.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(windowLayout);
        }

        private void unobserve() {
            if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(windowLayout);
            observer = null;
        }

        /** Starts checking where the video is until it stays put (a few times a second, a few seconds at most). */
        void settle() {
            settleChecks = 0;
            stable = 0;
            if (settlePosted || colors == null) return;
            ViewGroup p = page.get();
            if (p == null) return;
            settlePosted = true;
            p.postDelayed(check, SETTLE_MS);
        }

        /**
         * The layout may show another reel now. Colors from a cover its picture view still shows
         * are kept; any others are dropped and read again.
         */
        void rebind() {
            ImageView view = coverView.get();
            Bitmap b = cover == null ? null : cover.get();
            if (colors != null && view != null && b != null && !b.isRecycled() && PostGlow.bitmapOf(view) == b
                    && b.getGenerationId() == coverGeneration) {
                return;
            }
            boolean had = colors != null;
            colors = null;
            cover = null;
            coverView = new WeakReference<>(null);
            tries = 0;
            if (had) {
                version++;
                ViewGroup p = page.get();
                if (p != null) p.invalidate();
            }
            firstFrame();
        }

        void setColors(int[] c) {
            if (colors == null) colors = new int[c.length];
            System.arraycopy(c, 0, colors, 0, c.length);
            version++;
            ViewGroup l = page.get();
            if (l != null) l.invalidate();
        }

        /**
         * The light goes behind whatever background the page has, and is put back if Litho takes it
         * off. Litho can move the layout to another page: the light moves along.
         */
        void install() {
            ViewGroup l = layout.get();
            ViewGroup p = l == null ? null : pageOf(l);
            if (p != page.get()) {
                uninstall();
                page = new WeakReference<>(p);
            }
            if (p == null) return;
            Drawable current = p.getBackground();
            if (current != null && current == installed) return;
            under = current;
            if (current == null) installed = light;
            else installed = new LayerDrawable(new Drawable[]{light, current});
            p.setBackground(installed);
        }

        /** Takes the light off its page, which gets its own background back. */
        private void uninstall() {
            ViewGroup p = page.get();
            settlePosted = false;
            if (p != null) {
                p.removeCallbacks(check);
                p.removeCallbacks(light.rebuild);
                if (installed != null && p.getBackground() == installed) p.setBackground(under);
            }
            installed = null;
            under = null;
            page = new WeakReference<>(null);
        }

        /** Without a cover, the first decoded frame of the player gives the colors. */
        void firstFrame() {
            ViewGroup l = layout.get();
            if (l == null) return;
            l.removeCallbacks(frame);
            l.postDelayed(frame, FIRST_FRAME_MS);
        }
    }

    /**
     * The bars' light, drawn as the page's background. The texture covers the page as it was when
     * made, kept relative to the video's place then; drawn, it is stretched to the video's place
     * now, and its edges carry on past where it ends.
     */
    private static final class Light extends Drawable {
        final Reel reel;
        final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        final RectF rect = new RectF();
        /** The video's place and the page's size the texture was made for. */
        final RectF built = new RectF();
        int builtW, builtH;
        final Matrix matrix = new Matrix();
        Bitmap texture;
        BitmapShader shader;
        int key;
        int keyVersion = -1;
        boolean builtNight;
        boolean stale;
        final Runnable rebuild = new Runnable() {
            @Override
            public void run() {
                stale = true;
                ViewGroup p = reel.page.get();
                if (p != null) p.invalidate();
            }
        };

        Light(Reel reel) {
            this.reel = reel;
        }

        @Override
        public void draw(Canvas canvas) {
            ViewGroup layout = reel.layout.get();
            ViewGroup page = reel.page.get();
            if (layout == null || page == null || reel.colors == null || failed) return;
            try {
                View container = containerOf(layout);
                int w = page.getWidth(), h = page.getHeight();
                if (container != null && reel.watched.get() != container) {
                    // A new size or place of the video starts the checks of where it is.
                    View old = reel.watched.get();
                    if (old != null) old.removeOnLayoutChangeListener(reel.watch);
                    reel.watched = new WeakReference<>(container);
                    container.addOnLayoutChangeListener(reel.watch);
                }
                if (container == null || container.getVisibility() != View.VISIBLE || w <= 0 || h <= 0
                        || container.getWidth() <= 0 || container.getHeight() <= 0 || showsPhotos(page)
                        || !videoRect(container, page, rect)) {
                    return;
                }
                reel.drawn.set(rect);
                float density = page.getResources().getDisplayMetrics().density;
                float min = MIN_BAR_DP * density;
                float top = rect.top, bottom = h - rect.bottom, left = rect.left, right = w - rect.right;
                if (top < min && bottom < min && left < min && right < min) return;
                boolean night = night(page.getContext());
                int k = Math.round(rect.left) * 31 + Math.round(rect.top) * 17 + Math.round(rect.right) * 13
                        + Math.round(rect.bottom) * 7 + w * 3 + h;
                boolean moved = key != k;
                if (texture == null || keyVersion != reel.version || builtNight != night || (stale && moved)) {
                    float bar = Math.max(Math.max(top, bottom), Math.max(left, right));
                    float reach = bar * (REACH_BASE + REACH_SPAN * spread);
                    Bitmap made = GlowHalo.make(reel.colors, rect.left, rect.top, rect.right, rect.bottom, w, h,
                            6 * density, Math.max(reach, min), PEAK_BASE + PEAK_SPAN * strength, TAIL, CAP, texture);
                    if (made != texture || shader == null) {
                        texture = made;
                        shader = new BitmapShader(made, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                        paint.setShader(shader);
                    }
                    built.set(rect);
                    builtW = w;
                    builtH = h;
                    key = k;
                    keyVersion = reel.version;
                    builtNight = night;
                    page.removeCallbacks(rebuild);
                } else if (moved) {
                    // Moved: stretched for now, made again once it stays put.
                    page.removeCallbacks(rebuild);
                    page.postDelayed(rebuild, REBUILD_MS);
                }
                stale = false;
                // The texture's page, placed as the video moved since: scaled with it, kept on it.
                float sx = rect.width() / Math.max(1f, built.width());
                float sy = rect.height() / Math.max(1f, built.height());
                matrix.setScale(builtW * sx / texture.getWidth(), builtH * sy / texture.getHeight());
                matrix.postTranslate(rect.left - built.left * sx, rect.top - built.top * sy);
                shader.setLocalMatrix(matrix);
                canvas.drawRect(0, 0, w, h, paint);
            } catch (Throwable t) {
                skip(t);
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Where [container] is in [page] now, with the zoom or shrink Instagram and Liquid Glass put on it
     * and on the views between. False if [container] isn't in [page].
     */
    private static boolean videoRect(View container, View page, RectF out) {
        out.set(0, 0, container.getWidth(), container.getHeight());
        View v = container;
        while (v != page) {
            v.getMatrix().mapRect(out);
            out.offset(v.getLeft(), v.getTop());
            ViewParent p = v.getParent();
            if (!(p instanceof View)) return false;
            out.offset(-((View) p).getScrollX(), -((View) p).getScrollY());
            v = (View) p;
        }
        return true;
    }

    private static boolean night(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }
}
